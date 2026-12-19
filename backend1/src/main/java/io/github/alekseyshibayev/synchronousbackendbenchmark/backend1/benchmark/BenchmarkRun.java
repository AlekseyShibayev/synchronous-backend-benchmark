package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "benchmark_run")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BenchmarkRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "protocol", nullable = false, length = 16)
    private Protocol protocol;

    @Column(name = "request_count", nullable = false)
    private int requestCount;

    @Column(name = "item_count", nullable = false, columnDefinition = "integer default 100")
    private int itemCount;

    @Column(name = "duration_ms", nullable = false)
    private double durationMs;

    @Column(name = "payload_bytes", nullable = false)
    private long payloadBytes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public BenchmarkRun(Protocol protocol, int requestCount, int itemCount, double durationMs, long payloadBytes,
                        Instant createdAt) {
        this.protocol = protocol;
        this.requestCount = requestCount;
        this.itemCount = itemCount;
        this.durationMs = durationMs;
        this.payloadBytes = payloadBytes;
        this.createdAt = createdAt;
    }
}
