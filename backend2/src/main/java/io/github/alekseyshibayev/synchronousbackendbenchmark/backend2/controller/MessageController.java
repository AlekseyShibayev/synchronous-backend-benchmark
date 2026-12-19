package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.controller;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.model.Message;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.model.MessageRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.model.MessageResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.service.MessageService;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MessageController implements MessagesApi {

    private final MessageService messageService;

    @Override
    public ResponseEntity<MessageResponse> receiveMessage(MessageRequest messageRequest) {
        List<MessageItem> items = messageRequest.items().stream()
                .map(item -> new MessageItem(item.key(), item.value()))
                .toList();
        Message saved = messageService.process(messageRequest.externalId(), messageRequest.text(), items);
        MessageResponse response = new MessageResponse()
                .externalId(saved.getExternalId())
                .text(saved.getText())
                .processedAt(DateTimeFormatter.ISO_INSTANT.format(saved.getProcessedAt()));
        return ResponseEntity.ok(response);
    }
}
