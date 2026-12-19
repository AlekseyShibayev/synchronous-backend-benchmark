package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark;

import java.util.Locale;

public record BenchmarkRow(String type, int requestCount, String durationMs, long payloadBytes) {

    public static BenchmarkRow from(BenchmarkRun run) {
        return new BenchmarkRow(
                run.getProtocol().getDisplayName(),
                run.getRequestCount(),
                String.format(Locale.ROOT, "%.3f", run.getDurationMs()),
                run.getPayloadBytes());
    }
}
