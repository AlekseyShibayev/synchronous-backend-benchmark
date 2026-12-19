package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Table(name = "message")
@Getter
@Setter
@Accessors(chain = true)
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false)
    private String externalId;

    @Column(name = "text", nullable = false)
    private String text;

    @Column(name = "items_json", nullable = false)
    private String itemsJson;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;
}
