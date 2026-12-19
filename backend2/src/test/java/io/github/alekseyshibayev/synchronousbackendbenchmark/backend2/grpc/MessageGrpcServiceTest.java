package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.grpc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.entity.Message;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message.MessageService;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.repository.MessageRepository;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoResponse;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class MessageGrpcServiceTest {

    private final MessageRepository repository = mock(MessageRepository.class);
    private final MessageGrpcService grpcService = new MessageGrpcService(new MessageService(repository));

    @Test
    void echoesAndPersistsValidMessage() {
        when(repository.save(any(Message.class)))
                .thenReturn(new Message()
                        .setExternalId("run-1")
                        .setText("hello")
                        .setItemsJson("[]")
                        .setProcessedAt(Instant.parse("2026-12-19T10:15:30Z")));
        CapturingObserver observer = new CapturingObserver();

        grpcService.echo(validRequest("run-1", "hello").build(), observer);

        assertThat(observer.completed).isTrue();
        assertThat(observer.error).isNull();
        assertThat(observer.response.getExternalId()).isEqualTo("run-1");
        assertThat(observer.response.getText()).isEqualTo("hello");
        assertThat(observer.response.getProcessedAt()).isEqualTo("2026-12-19T10:15:30Z");
        verify(repository).save(any(Message.class));
    }

    @Test
    void rejectsInvalidMessages() {
        CapturingObserver blankText = new CapturingObserver();
        grpcService.echo(validRequest("run-1", " ").build(), blankText);
        assertInvalidArgument(blankText);

        CapturingObserver emptyItems = new CapturingObserver();
        grpcService.echo(EchoRequest.newBuilder().setExternalId("run-1").setText("hello").build(), emptyItems);
        assertInvalidArgument(emptyItems);

        CapturingObserver blankItem = new CapturingObserver();
        grpcService.echo(validRequest("run-1", "hello")
                .clearItems()
                .addItems(io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageItem.newBuilder()
                        .setKey(" ")
                        .setValue("value-1"))
                .build(), blankItem);
        assertInvalidArgument(blankItem);

        verifyNoInteractions(repository);
    }

    @Test
    void mapsStorageFailureToInternalError() {
        when(repository.save(any(Message.class))).thenThrow(new IllegalStateException("db down"));
        CapturingObserver observer = new CapturingObserver();

        grpcService.echo(validRequest("run-1", "hello").build(), observer);

        assertThat(observer.response).isNull();
        assertThat(Status.fromThrowable(observer.error).getCode()).isEqualTo(Status.Code.INTERNAL);
    }

    private static void assertInvalidArgument(CapturingObserver observer) {
        assertThat(observer.response).isNull();
        assertThat(observer.error).isInstanceOf(StatusRuntimeException.class);
        assertThat(Status.fromThrowable(observer.error).getCode()).isEqualTo(Status.Code.INVALID_ARGUMENT);
    }

    private static EchoRequest.Builder validRequest(String externalId, String text) {
        return EchoRequest.newBuilder()
                .setExternalId(externalId)
                .setText(text)
                .addItems(io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageItem.newBuilder()
                        .setKey("item-1")
                        .setValue("value-1"));
    }

    private static final class CapturingObserver implements StreamObserver<EchoResponse> {

        private EchoResponse response;
        private Throwable error;
        private boolean completed;

        @Override
        public void onNext(EchoResponse value) {
            this.response = value;
        }

        @Override
        public void onError(Throwable t) {
            this.error = t;
        }

        @Override
        public void onCompleted() {
            this.completed = true;
        }
    }
}
