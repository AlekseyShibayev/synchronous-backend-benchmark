package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.GrpcMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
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
    void sendsSequentialRestBatchAndSavesRunWithPayloadBytes() {
        when(restMessageClient.send(anyString(), anyString())).thenReturn(120);
        when(repository.save(any(BenchmarkRun.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<String> ids = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> texts = ArgumentCaptor.forClass(String.class);

        BenchmarkRun run = service.run(Protocol.REST, 3);

        verify(restMessageClient, times(3)).send(ids.capture(), texts.capture());
        verifyNoInteractions(grpcMessageClient);
        List<String> sentIds = ids.getAllValues();
        assertThat(sentIds).hasSize(3).doesNotHaveDuplicates();
        String batchPrefix = sentIds.get(0).substring(0, sentIds.get(0).length() - 2);
        assertThat(sentIds).containsExactly(batchPrefix + "-1", batchPrefix + "-2", batchPrefix + "-3");
        assertThat(texts.getAllValues()).allSatisfy(text -> assertThat(text).startsWith("message-"));
        assertThat(run.getProtocol()).isEqualTo(Protocol.REST);
        assertThat(run.getRequestCount()).isEqualTo(3);
        assertThat(run.getDurationMs()).isPositive();
        assertThat(run.getPayloadBytes()).isEqualTo(360);
        assertThat(run.getCreatedAt()).isNotNull();

        ArgumentCaptor<BenchmarkRun> saved = ArgumentCaptor.forClass(BenchmarkRun.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue()).isSameAs(run);
    }

    @Test
    void sendsSequentialGrpcBatchAndSavesRunWithPayloadBytes() {
        when(grpcMessageClient.send(anyString(), anyString())).thenReturn(80);
        when(repository.save(any(BenchmarkRun.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<String> ids = ArgumentCaptor.forClass(String.class);

        BenchmarkRun run = service.run(Protocol.GRPC, 2);

        verify(grpcMessageClient, times(2)).send(ids.capture(), anyString());
        verifyNoInteractions(restMessageClient);
        InOrder order = Mockito.inOrder(grpcMessageClient);
        List<String> sentIds = ids.getAllValues();
        order.verify(grpcMessageClient).send(eq(sentIds.get(0)), anyString());
        order.verify(grpcMessageClient).send(eq(sentIds.get(1)), anyString());
        assertThat(sentIds.get(0)).endsWith("-1");
        assertThat(sentIds.get(1)).endsWith("-2");
        assertThat(run.getProtocol()).isEqualTo(Protocol.GRPC);
        assertThat(run.getRequestCount()).isEqualTo(2);
        assertThat(run.getDurationMs()).isPositive();
        assertThat(run.getPayloadBytes()).isEqualTo(160);
        verify(repository).save(run);
    }

    @Test
    void rejectsZeroCount() {
        assertThatThrownBy(() -> service.run(Protocol.REST, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("от 1 до 10000");
        verifyNoInteractions(restMessageClient, grpcMessageClient, repository);
    }

    @Test
    void rejectsCountAboveMaximum() {
        assertThatThrownBy(() -> service.run(Protocol.GRPC, 10_001))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("от 1 до 10000");
        verifyNoInteractions(restMessageClient, grpcMessageClient, repository);
    }

    @Test
    void stopsBatchWithoutSavingWhenBackend2Fails() {
        doThrow(new IllegalStateException("connection refused"))
                .when(grpcMessageClient).send(anyString(), anyString());

        assertThatThrownBy(() -> service.run(Protocol.GRPC, 3))
                .isInstanceOf(BenchmarkExecutionException.class)
                .hasMessageContaining("gRPC")
                .hasMessageContaining("connection refused");

        verify(grpcMessageClient, times(1)).send(anyString(), anyString());
        verify(restMessageClient, never()).send(anyString(), anyString());
        verify(repository, never()).save(any());
    }
}
