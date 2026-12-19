package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record BenchmarkRow(String time, int requestCount, int itemCount, String durationMs, long payloadBytes) {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static BenchmarkRow from(BenchmarkRun run, ZoneId zoneId) {
        return new BenchmarkRow(
                TIME_FORMATTER.format(run.getCreatedAt().atZone(zoneId)),
                run.getRequestCount(),
                run.getItemCount(),
                String.format(Locale.ROOT, "%.3f", run.getDurationMs()),
                run.getPayloadBytes());
    }
}
