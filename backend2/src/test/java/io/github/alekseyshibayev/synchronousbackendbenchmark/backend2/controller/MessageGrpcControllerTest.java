package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.model.Message;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.service.MessageService;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class MessageGrpcControllerTest {

    private final MessageService messageService = mock(MessageService.class);
    private final MessageGrpcController grpcController = new MessageGrpcController(messageService);

    @Test
    void echoesAndPersistsValidMessage() {
        Instant processedAt = Instant.parse("2026-12-19T10:15:30Z");
        List<MessageItem> items = List.of(new MessageItem("item-1", "value-1"));
        when(messageService.process("run-1", "hello", items))
                .thenReturn(new Message("run-1", "hello", "[]", processedAt));
        CapturingObserver observer = new CapturingObserver();

        grpcController.echo(validRequest("run-1", "hello").build(), observer);

        assertThat(observer.completed).isTrue();
        assertThat(observer.error).isNull();
        assertThat(observer.response.getExternalId()).isEqualTo("run-1");
        assertThat(observer.response.getText()).isEqualTo("hello");
        assertThat(observer.response.getProcessedAt()).isEqualTo("2026-12-19T10:15:30Z");
        verify(messageService).process("run-1", "hello", items);
    }

    @Test
    void rejectsBlankText() {
        CapturingObserver observer = new CapturingObserver();

        grpcController.echo(validRequest("run-1", " ").build(), observer);

        assertInvalidArgument(observer);
    }

    @Test
    void rejectsEmptyItems() {
        CapturingObserver observer = new CapturingObserver();

        grpcController.echo(EchoRequest.newBuilder().setExternalId("run-1").setText("hello").build(), observer);

        assertInvalidArgument(observer);
    }

    @Test
    void rejectsBlankItemField() {
        CapturingObserver observer = new CapturingObserver();

        grpcController.echo(validRequest("run-1", "hello")
                .clearItems()
                .addItems(io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageItem.newBuilder()
                        .setKey(" ")
                        .setValue("value-1"))
                .build(), observer);

        assertInvalidArgument(observer);
    }

    @Test
    void mapsStorageFailureToInternalError() {
        when(messageService.process(eq("run-1"), eq("hello"), anyList()))
                .thenThrow(new IllegalStateException("db down"));
        CapturingObserver observer = new CapturingObserver();

        grpcController.echo(validRequest("run-1", "hello").build(), observer);

        assertThat(observer.response).isNull();
        assertThat(Status.fromThrowable(observer.error).getCode()).isEqualTo(Status.Code.INTERNAL);
    }

    private void assertInvalidArgument(CapturingObserver observer) {
        assertThat(observer.response).isNull();
        assertThat(observer.error).isInstanceOf(StatusRuntimeException.class);
        assertThat(Status.fromThrowable(observer.error).getCode()).isEqualTo(Status.Code.INVALID_ARGUMENT);
        verify(messageService, never()).process(anyString(), anyString(), anyList());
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
