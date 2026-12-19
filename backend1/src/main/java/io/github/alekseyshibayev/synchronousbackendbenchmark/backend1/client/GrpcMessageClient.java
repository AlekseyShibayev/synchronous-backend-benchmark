package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageServiceGrpc;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GrpcMessageClient {

    private static final long DEADLINE_SECONDS = 10;

    private final MessageServiceGrpc.MessageServiceBlockingStub stub;

    public int send(String externalId, String text) {
        EchoRequest request = EchoRequest.newBuilder()
                .setExternalId(externalId)
                .setText(text)
                .build();
        EchoResponse response = stub.withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS).echo(request);
        if (!externalId.equals(response.getExternalId()) || !text.equals(response.getText())) {
            throw new IllegalStateException("backend2 вернул неожиданный echo-ответ");
        }
        return request.getSerializedSize();
    }
}
