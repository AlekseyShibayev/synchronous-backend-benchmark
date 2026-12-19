package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.api.MessagesApi;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.api.model.MessageRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.api.model.MessageResponse;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MessageController implements MessagesApi {

    private final MessageService messageService;

    @Override
    public ResponseEntity<MessageResponse> receiveMessage(MessageRequest messageRequest) {
        Message saved = messageService.process(messageRequest.getExternalId(), messageRequest.getText());
        MessageResponse response = new MessageResponse()
                .externalId(saved.getExternalId())
                .text(saved.getText())
                .processedAt(DateTimeFormatter.ISO_INSTANT.format(saved.getProcessedAt()));
        return ResponseEntity.ok(response);
    }
}
