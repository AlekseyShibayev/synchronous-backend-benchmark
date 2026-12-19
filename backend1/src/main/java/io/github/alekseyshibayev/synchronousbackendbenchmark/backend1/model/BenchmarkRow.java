package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.entity.BenchmarkRun;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record BenchmarkRow(String createdAt, int requestCount, int itemCount, long durationMs, long payloadBytes,
                           String payloadKb) {

    public static BenchmarkRow from(BenchmarkRun run) {
        long payloadBytes = run.getPayloadBytes();
        return new BenchmarkRow(
                DateTimeFormatter.ISO_INSTANT.format(run.getCreatedAt()),
                run.getRequestCount(),
                run.getItemCount(),
                run.getDurationMs(),
                payloadBytes,
                String.format(Locale.ROOT, "%.1f", payloadBytes / 1024.0));
    }
}
