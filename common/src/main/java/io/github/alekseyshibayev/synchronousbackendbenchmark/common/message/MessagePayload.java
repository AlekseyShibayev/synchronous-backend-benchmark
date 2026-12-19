package io.github.alekseyshibayev.synchronousbackendbenchmark.common.message;

import java.util.List;

public record MessagePayload(String externalId, String text, List<MessageItem> items) {

    public MessagePayload {
        items = items == null ? List.of() : List.copyOf(items);
    }
}
