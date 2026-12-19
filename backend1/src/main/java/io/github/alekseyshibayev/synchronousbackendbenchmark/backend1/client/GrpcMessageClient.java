package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageItem;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageServiceGrpc;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import io.grpc.ManagedChannel;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GrpcMessageClient {

    private static final Duration MAX_CALL_TIMEOUT = Duration.ofSeconds(10);

    private final GrpcChannelFactory channelFactory;

    public int send(MessagePayload payload, Duration timeout) {
        Duration effectiveTimeout = timeout.compareTo(MAX_CALL_TIMEOUT) < 0 ? timeout : MAX_CALL_TIMEOUT;
        if (effectiveTimeout.isZero() || effectiveTimeout.isNegative()) {
            effectiveTimeout = Duration.ofMillis(1);
        }
        EchoRequest request = toRequest(payload);
        ManagedChannel channel = channelFactory.createChannel("backend2");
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
