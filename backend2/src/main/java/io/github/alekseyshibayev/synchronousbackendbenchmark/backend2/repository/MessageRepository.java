package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.repository;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {
}
