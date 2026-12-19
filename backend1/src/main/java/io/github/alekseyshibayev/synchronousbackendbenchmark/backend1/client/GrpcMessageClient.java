package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageItem;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageServiceGrpc;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GrpcMessageClient {

    private static final Duration MAX_CALL_TIMEOUT = Duration.ofSeconds(10);

    @Value("${app.backend2.grpc.host:localhost}")
    private String host;

    @Value("${app.backend2.grpc.port:9090}")
    private int port;

    public int send(MessagePayload payload, Duration timeout) {
        Duration effectiveTimeout = timeout.compareTo(MAX_CALL_TIMEOUT) < 0 ? timeout : MAX_CALL_TIMEOUT;
        if (effectiveTimeout.isZero() || effectiveTimeout.isNegative()) {
            effectiveTimeout = Duration.ofMillis(1);
        }
        EchoRequest request = toRequest(payload);
        ManagedChannel channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        try {
            MessageServiceGrpc.newBlockingStub(channel)
                    .withDeadlineAfter(Math.max(1, effectiveTimeout.toMillis()), TimeUnit.MILLISECONDS)
                    .echo(request);
            return request.getSerializedSize();
        } finally {
            channel.shutdownNow();
        }
    }

    public static EchoRequest toRequest(MessagePayload payload) {
        EchoRequest.Builder builder = EchoRequest.newBuilder()
                .setExternalId(payload.externalId())
                .setText(payload.text());
        for (var item : payload.items()) {
            builder.addItems(MessageItem.newBuilder()
                    .setKey(item.key())
                    .setValue(item.value())
                    .build());
        }
        return builder.build();
    }
}
