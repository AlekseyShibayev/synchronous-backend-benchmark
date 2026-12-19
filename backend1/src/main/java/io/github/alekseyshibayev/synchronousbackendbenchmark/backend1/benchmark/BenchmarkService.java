package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.GrpcMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.MessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.message.MessagePayloadFactory;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BenchmarkService {

    public static final int MIN_COUNT = 1;
    public static final int MAX_COUNT = 10_000;

    private final RestMessageClient restMessageClient;
    private final GrpcMessageClient grpcMessageClient;
    private final BenchmarkRunRepository repository;

    public BenchmarkRun run(Protocol protocol, int count, int itemCount) {
        validateCount(count);
        MessagePayloadFactory.validateItemCount(itemCount);
        MessageClient client = protocol == Protocol.REST ? restMessageClient : grpcMessageClient;
        String batchId = UUID.randomUUID().toString();
        long totalPayloadBytes = 0;
        long totalNanos = 0;
        for (int i = 1; i <= count; i++) {
            MessagePayload payload = MessagePayloadFactory.create(batchId, i, itemCount);
            long callStartNanos = System.nanoTime();
            try {
                totalPayloadBytes += client.send(payload);
            } catch (RuntimeException e) {
                throw new BenchmarkExecutionException(
                        "Ошибка вызова backend2 по " + protocol.getDisplayName() + ": " + rootMessage(e), e);
            }
            totalNanos += System.nanoTime() - callStartNanos;
        }
        double durationMs = totalNanos / 1_000_000.0;
        return repository.save(new BenchmarkRun(protocol, count, itemCount, durationMs, totalPayloadBytes, Instant.now()));
    }

    private static void validateCount(int count) {
        if (count < MIN_COUNT || count > MAX_COUNT) {
            throw new IllegalArgumentException("Количество сообщений должно быть от "
                    + MIN_COUNT + " до " + MAX_COUNT);
        }
    }

    private static String rootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        String message = current.getMessage();
        return message == null || message.isBlank() ? current.getClass().getSimpleName() : message;
    }
}
