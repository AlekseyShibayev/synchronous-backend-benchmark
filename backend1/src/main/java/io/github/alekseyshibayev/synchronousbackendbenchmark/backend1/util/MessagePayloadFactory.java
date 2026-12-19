package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.util;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageContract;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.util.List;
import java.util.stream.IntStream;
import lombok.experimental.UtilityClass;

@UtilityClass
public class MessagePayloadFactory {

    public static MessagePayload create(String batchId, int messageIndex, int itemCount) {
        String externalId = batchId + "-" + messageIndex;
        String text = MessageContract.TEXT_PREFIX + externalId;
        List<MessageItem> items = List.of(IntStream.rangeClosed(1, itemCount)
                .mapToObj(itemIndex -> new MessageItem(
                        MessageContract.ITEM_KEY_PREFIX + itemIndex,
                        MessageContract.ITEM_VALUE_PREFIX + batchId + "-" + messageIndex + "-" + itemIndex))
                .toArray(MessageItem[]::new));
        return new MessagePayload(externalId, text, items);
    }
}
