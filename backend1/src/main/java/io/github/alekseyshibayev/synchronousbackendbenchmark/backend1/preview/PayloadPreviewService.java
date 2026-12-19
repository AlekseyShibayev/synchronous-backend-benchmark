package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.preview;

import com.google.protobuf.TextFormat;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageServiceGrpc;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageContract;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PayloadPreviewService {

    public PayloadPreview preview() {
        String batchId = UUID.randomUUID().toString();
        String externalId = batchId + "-1";
        String text = MessageContract.TEXT_PREFIX + batchId + "-1";
        MessagePayload payload = new MessagePayload(externalId, text);

        String restJson = RestMessageClient.toPrettyJson(payload);
        int restBytes = RestMessageClient.serialize(payload).length;

        EchoRequest grpcRequest = EchoRequest.newBuilder()
                .setExternalId(externalId)
                .setText(text)
                .build();
        String grpcText = TextFormat.printer().printToString(grpcRequest);
        int grpcBytes = grpcRequest.getSerializedSize();
        String grpcMethod = MessageServiceGrpc.getEchoMethod().getFullMethodName();

        return new PayloadPreview(externalId, text, restJson, restBytes, grpcText, grpcBytes, grpcMethod);
    }

    public record PayloadPreview(
            String externalId,
            String text,
            String restJson,
            int restBytes,
            String grpcText,
            int grpcBytes,
            String grpcMethod) {
    }
}
