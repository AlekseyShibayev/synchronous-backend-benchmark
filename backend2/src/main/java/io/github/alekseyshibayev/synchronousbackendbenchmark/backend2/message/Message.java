package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageContract;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "message")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, length = MessageContract.EXTERNAL_ID_MAX_LENGTH)
    private String externalId;

    @Column(name = "text", nullable = false, length = MessageContract.TEXT_MAX_LENGTH)
    private String text;

    @Column(name = "items_json", nullable = false, columnDefinition = "text")
    private String itemsJson;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;

    public Message(String externalId, String text, String itemsJson, Instant processedAt) {
        this.externalId = externalId;
        this.text = text;
        this.itemsJson = itemsJson;
        this.processedAt = processedAt;
    }
}
