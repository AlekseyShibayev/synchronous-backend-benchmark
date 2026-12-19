package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.grpc;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message.Message;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message.MessageService;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageServiceGrpc;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageGrpcService extends MessageServiceGrpc.MessageServiceImplBase {

    private final MessageService messageService;

    @Override
    public void echo(EchoRequest request, StreamObserver<EchoResponse> responseObserver) {
        if (request.getExternalId().isBlank() || request.getText().isBlank() || !hasValidItems(request)) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("external_id, text и элементы items не должны быть пустыми")
                    .asRuntimeException());
            return;
        }
        try {
            List<MessageItem> items = request.getItemsList().stream()
                    .map(item -> new MessageItem(item.getKey(), item.getValue()))
                    .toList();
            Message saved = messageService.process(request.getExternalId(), request.getText(), items);
            EchoResponse response = EchoResponse.newBuilder()
                    .setExternalId(saved.getExternalId())
                    .setText(saved.getText())
                    .setProcessedAt(DateTimeFormatter.ISO_INSTANT.format(saved.getProcessedAt()))
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Не удалось обработать сообщение")
                    .withCause(e)
                    .asRuntimeException());
        }
    }

    private static boolean hasValidItems(EchoRequest request) {
        if (request.getItemsCount() == 0) {
            return false;
        }
        return request.getItemsList().stream()
                .allMatch(item -> !item.getKey().isBlank() && !item.getValue().isBlank());
    }
}
