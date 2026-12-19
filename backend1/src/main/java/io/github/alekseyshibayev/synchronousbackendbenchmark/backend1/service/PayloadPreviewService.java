package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service;

import com.google.protobuf.TextFormat;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.GrpcMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.PayloadPreviewResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.util.MessagePayloadFactory;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.EchoRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.grpc.MessageServiceGrpc;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageContract;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PayloadPreviewService {

    public PayloadPreviewResponse preview(Integer requestedItemCount) {
        if (requestedItemCount != null && (requestedItemCount < 1 || requestedItemCount > 1000)) {
            throw new IllegalArgumentException("Количество элементов в сообщении должно быть от 1 до 1000");
        }
        int itemCount = requestedItemCount == null ? MessageContract.DEFAULT_ITEM_COUNT : requestedItemCount;
        MessagePayload payload = MessagePayloadFactory.create(UUID.randomUUID().toString(), 1, itemCount);
        EchoRequest grpcRequest = GrpcMessageClient.toRequest(payload);
        return new PayloadPreviewResponse()
                .externalId(payload.externalId())
                .text(payload.text())
                .itemCount(itemCount)
                .restJson(RestMessageClient.toPrettyJson(payload))
                .restBytes(RestMessageClient.serialize(payload).length)
                .grpcText(TextFormat.printer().printToString(grpcRequest))
                .grpcBytes(grpcRequest.getSerializedSize())
                .grpcMethod(MessageServiceGrpc.getEchoMethod().getFullMethodName());
    }
}
