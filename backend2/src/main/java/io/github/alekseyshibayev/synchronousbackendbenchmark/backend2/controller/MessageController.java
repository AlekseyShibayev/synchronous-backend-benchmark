package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.controller;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message.MessageService;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.model.MessageRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.model.MessageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MessageController implements MessagesApi {

    private final MessageService messageService;

    @Override
    public ResponseEntity<MessageResponse> receiveMessage(MessageRequest messageRequest) {
        return ResponseEntity.ok(messageService.process(messageRequest));
    }
}
