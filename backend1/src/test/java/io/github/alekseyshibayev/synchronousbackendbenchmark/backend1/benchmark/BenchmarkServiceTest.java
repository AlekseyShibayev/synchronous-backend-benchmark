package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.GrpcMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BenchmarkServiceTest {

    @Mock
    private RestMessageClient restMessageClient;

    @Mock
    private GrpcMessageClient grpcMessageClient;

    @Mock
    private BenchmarkRunRepository repository;

    private BenchmarkService service;

    @BeforeEach
    void setUp() {
        service = new BenchmarkService(restMessageClient, grpcMessageClient, repository);
    }

    @Test
    void sendsSequentialRestBatchWithGeneratedItemsAndSavesRunWithPayloadBytes() {
        when(restMessageClient.send(any(MessagePayload.class))).thenReturn(120);
        when(repository.save(any(BenchmarkRun.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<MessagePayload> payloads = ArgumentCaptor.forClass(MessagePayload.class);

        BenchmarkRun run = service.run(Protocol.REST, 3, 4);

        verify(restMessageClient, times(3)).send(payloads.capture());
        verifyNoInteractions(grpcMessageClient);
        List<MessagePayload> sent = payloads.getAllValues();
        List<String> sentIds = sent.stream().map(MessagePayload::externalId).toList();
        assertThat(sentIds).hasSize(3).doesNotHaveDuplicates();
        String batchPrefix = sentIds.get(0).substring(0, sentIds.get(0).length() - 2);
        assertThat(sentIds).containsExactly(batchPrefix + "-1", batchPrefix + "-2", batchPrefix + "-3");
        assertThat(sent).allSatisfy(payload -> {
            assertThat(payload.text()).startsWith("message-");
            assertThat(payload.items()).hasSize(4);
            assertThat(payload.items()).extracting(MessageItem::key)
                    .containsExactly("item-1", "item-2", "item-3", "item-4");
            assertThat(payload.items()).allSatisfy(item ->
                    assertThat(item.value()).startsWith("value-" + batchPrefix + "-"));
        });
        assertThat(run.getProtocol()).isEqualTo(Protocol.REST);
        assertThat(run.getRequestCount()).isEqualTo(3);
        assertThat(run.getItemCount()).isEqualTo(4);
        assertThat(run.getDurationMs()).isPositive();
        assertThat(run.getPayloadBytes()).isEqualTo(360);
        assertThat(run.getCreatedAt()).isNotNull();

        ArgumentCaptor<BenchmarkRun> saved = ArgumentCaptor.forClass(BenchmarkRun.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue()).isSameAs(run);
    }

    @Test
    void sendsSequentialGrpcBatchWithGeneratedItemsAndSavesRunWithPayloadBytes() {
        when(grpcMessageClient.send(any(MessagePayload.class))).thenReturn(80);
        when(repository.save(any(BenchmarkRun.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<MessagePayload> payloads = ArgumentCaptor.forClass(MessagePayload.class);

        BenchmarkRun run = service.run(Protocol.GRPC, 2, 5);

        verify(grpcMessageClient, times(2)).send(payloads.capture());
        verifyNoInteractions(restMessageClient);
        InOrder order = Mockito.inOrder(grpcMessageClient);
        List<MessagePayload> sent = payloads.getAllValues();
        order.verify(grpcMessageClient).send(sent.get(0));
        order.verify(grpcMessageClient).send(sent.get(1));
        assertThat(sent.get(0).externalId()).endsWith("-1");
        assertThat(sent.get(1).externalId()).endsWith("-2");
        assertThat(sent).allSatisfy(payload -> assertThat(payload.items()).hasSize(5));
        assertThat(run.getProtocol()).isEqualTo(Protocol.GRPC);
        assertThat(run.getRequestCount()).isEqualTo(2);
        assertThat(run.getItemCount()).isEqualTo(5);
        assertThat(run.getDurationMs()).isPositive();
        assertThat(run.getPayloadBytes()).isEqualTo(160);
        verify(repository).save(run);
    }

    @Test
    void rejectsZeroCount() {
        assertThatThrownBy(() -> service.run(Protocol.REST, 0, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("от 1 до 10000");
        verifyNoInteractions(restMessageClient, grpcMessageClient, repository);
    }

    @Test
    void rejectsCountAboveMaximum() {
        assertThatThrownBy(() -> service.run(Protocol.GRPC, 10_001, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("от 1 до 10000");
        verifyNoInteractions(restMessageClient, grpcMessageClient, repository);
    }

    @Test
    void rejectsZeroItemCount() {
        assertThatThrownBy(() -> service.run(Protocol.REST, 1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("от 1 до 1000");
        verifyNoInteractions(restMessageClient, grpcMessageClient, repository);
    }

    @Test
    void rejectsItemCountAboveMaximum() {
        assertThatThrownBy(() -> service.run(Protocol.GRPC, 1, 1_001))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("от 1 до 1000");
        verifyNoInteractions(restMessageClient, grpcMessageClient, repository);
    }

    @Test
    void stopsBatchWithoutSavingWhenBackend2Fails() {
        doThrow(new IllegalStateException("connection refused"))
                .when(grpcMessageClient).send(any(MessagePayload.class));

        assertThatThrownBy(() -> service.run(Protocol.GRPC, 3, 2))
                .isInstanceOf(BenchmarkExecutionException.class)
                .hasMessageContaining("gRPC")
                .hasMessageContaining("connection refused");

        verify(grpcMessageClient, times(1)).send(any(MessagePayload.class));
        verify(restMessageClient, never()).send(any(MessagePayload.class));
        verify(repository, never()).save(any());
    }
}
