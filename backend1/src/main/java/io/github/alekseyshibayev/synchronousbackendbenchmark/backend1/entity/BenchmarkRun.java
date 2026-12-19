package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.entity;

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
@Table(name = "benchmark_run")
@Getter
@Setter
@Accessors(chain = true)
public class BenchmarkRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "protocol", nullable = false)
    private String protocol;

    @Column(name = "request_count", nullable = false)
    private int requestCount;

    @Column(name = "item_count", nullable = false)
    private int itemCount;

    @Column(name = "duration_ms", nullable = false)
    private long durationMs;

    @Column(name = "payload_bytes", nullable = false)
    private long payloadBytes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
