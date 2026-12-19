package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository repository;

    public Message process(String externalId, String text) {
        return repository.save(new Message(externalId, text, Instant.now()));
    }
}
