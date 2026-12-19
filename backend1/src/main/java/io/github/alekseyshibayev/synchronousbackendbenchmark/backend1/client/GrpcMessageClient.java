package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageItem;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageServiceGrpc;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GrpcMessageClient {

    private static final long DEADLINE_SECONDS = 10;

    private final MessageServiceGrpc.MessageServiceBlockingStub stub;

    public int send(MessagePayload payload) {
        EchoRequest request = toRequest(payload);
        EchoResponse response = stub.withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS).echo(request);
        if (!payload.externalId().equals(response.getExternalId()) || !payload.text().equals(response.getText())) {
            throw new IllegalStateException("backend2 вернул неожиданный echo-ответ");
        }
        return request.getSerializedSize();
    }

    public static EchoRequest toRequest(MessagePayload payload) {
        EchoRequest.Builder builder = EchoRequest.newBuilder()
                .setExternalId(payload.externalId())
                .setText(payload.text());
        for (io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem item : payload.items()) {
            builder.addItems(MessageItem.newBuilder()
                    .setKey(item.key())
                    .setValue(item.value())
                    .build());
        }
        return builder.build();
    }
}
