package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.message;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageContract;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.util.List;
import java.util.stream.IntStream;
import lombok.experimental.UtilityClass;

@UtilityClass
public class MessagePayloadFactory {

    public static MessagePayload create(String batchId, int messageIndex, int itemCount) {
        validateItemCount(itemCount);
        String externalId = batchId + "-" + messageIndex;
        String text = MessageContract.TEXT_PREFIX + externalId;
        List<MessageItem> items = IntStream.rangeClosed(1, itemCount)
                .mapToObj(itemIndex -> new MessageItem(
                        MessageContract.ITEM_KEY_PREFIX + itemIndex,
                        MessageContract.ITEM_VALUE_PREFIX + batchId + "-" + messageIndex + "-" + itemIndex))
                .toList();
        return new MessagePayload(externalId, text, items);
    }

    public static void validateItemCount(int itemCount) {
        if (itemCount < MessageContract.MIN_ITEM_COUNT || itemCount > MessageContract.MAX_ITEM_COUNT) {
            throw new IllegalArgumentException("Количество элементов в сообщении должно быть от "
                    + MessageContract.MIN_ITEM_COUNT + " до " + MessageContract.MAX_ITEM_COUNT);
        }
    }
}
