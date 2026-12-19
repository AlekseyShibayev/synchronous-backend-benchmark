package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.service;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.model.Message;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.repository.MessageRepository;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class MessageService {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final MessageRepository repository;

    public Message process(String externalId, String text, List<MessageItem> items) {
        String itemsJson = JSON_MAPPER.writeValueAsString(items);
        return repository.save(new Message(externalId, text, itemsJson, Instant.now()));
    }
}
