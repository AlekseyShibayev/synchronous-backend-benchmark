package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {
}
