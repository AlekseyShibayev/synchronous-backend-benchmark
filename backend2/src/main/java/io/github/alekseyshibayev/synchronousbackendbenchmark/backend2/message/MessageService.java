package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.entity.Message;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.model.MessageRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.model.MessageResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.repository.MessageRepository;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageContract;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class MessageService {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final MessageRepository repository;

    public MessageResponse process(MessageRequest request) {
        List<MessageItem> items = request.items() == null ? null : request.items().stream()
                .map(item -> item == null ? null : new MessageItem(item.key(), item.value()))
                .toList();
        Message saved = process(request.externalId(), request.text(), items);
        return new MessageResponse()
                .externalId(saved.getExternalId())
                .text(saved.getText())
                .processedAt(DateTimeFormatter.ISO_INSTANT.format(saved.getProcessedAt()));
    }

    public Message process(String externalId, String text, List<MessageItem> items) {
        validate(externalId, text, items);
        String itemsJson = JSON_MAPPER.writeValueAsString(items);
        return repository.save(new Message()
                .setExternalId(externalId)
                .setText(text)
                .setItemsJson(itemsJson)
                .setProcessedAt(Instant.now()));
    }

    private static void validate(String externalId, String text, List<MessageItem> items) {
        if (externalId == null || externalId.isBlank()
                || externalId.length() > MessageContract.EXTERNAL_ID_MAX_LENGTH) {
            throw new IllegalArgumentException("Поле externalId обязательно, не должно быть пустым и длиннее 100 символов");
        }
        if (text == null || text.isBlank() || text.length() > MessageContract.TEXT_MAX_LENGTH) {
            throw new IllegalArgumentException("Поле text обязательно, не должно быть пустым и длиннее 1000 символов");
        }
        if (items == null || items.isEmpty() || items.size() > MessageContract.MAX_ITEM_COUNT) {
            throw new IllegalArgumentException("Поле items обязательно: от 1 до 1000 элементов");
        }
        for (MessageItem item : items) {
            if (item == null || item.key() == null || item.key().isBlank() || item.key().length() > 100
                    || item.value() == null || item.value().isBlank() || item.value().length() > 500) {
                throw new IllegalArgumentException("Элементы items должны содержать непустые key (до 100) и value (до 500)");
            }
        }
    }
}
