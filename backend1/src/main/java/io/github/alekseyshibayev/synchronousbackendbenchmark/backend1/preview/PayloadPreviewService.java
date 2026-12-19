package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.preview;

import com.google.protobuf.TextFormat;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.GrpcMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.message.MessagePayloadFactory;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageServiceGrpc;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageContract;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PayloadPreviewService {

    public PayloadPreview preview(Integer requestedItemCount) {
        int itemCount = requestedItemCount == null ? MessageContract.DEFAULT_ITEM_COUNT : requestedItemCount;
        MessagePayloadFactory.validateItemCount(itemCount);
        String batchId = UUID.randomUUID().toString();
        MessagePayload payload = MessagePayloadFactory.create(batchId, 1, itemCount);

        String restJson = RestMessageClient.toPrettyJson(payload);
        int restBytes = RestMessageClient.serialize(payload).length;

        EchoRequest grpcRequest = GrpcMessageClient.toRequest(payload);
        String grpcText = TextFormat.printer().printToString(grpcRequest);
        int grpcBytes = grpcRequest.getSerializedSize();
        String grpcMethod = MessageServiceGrpc.getEchoMethod().getFullMethodName();

        return new PayloadPreview(payload.externalId(), payload.text(), itemCount,
                restJson, restBytes, grpcText, grpcBytes, grpcMethod);
    }

    public record PayloadPreview(
            String externalId,
            String text,
            int itemCount,
            String restJson,
            int restBytes,
            String grpcText,
            int grpcBytes,
            String grpcMethod) {
    }
}
