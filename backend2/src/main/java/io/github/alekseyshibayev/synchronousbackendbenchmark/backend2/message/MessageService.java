package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository repository;

    @Transactional
    public Message process(String externalId, String text) {
        return repository.save(new Message(externalId, text, Instant.now()));
    }
}
