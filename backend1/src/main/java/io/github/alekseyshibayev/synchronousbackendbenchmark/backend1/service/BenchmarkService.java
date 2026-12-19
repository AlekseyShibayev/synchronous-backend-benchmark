package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.GrpcMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.entity.BenchmarkRun;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.enums.Protocol;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.BenchmarkRunRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.BenchmarkRunResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.repository.BenchmarkRunRepository;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.util.MessagePayloadFactory;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BenchmarkService {

    private final RestMessageClient restMessageClient;
    private final GrpcMessageClient grpcMessageClient;
    private final BenchmarkRunRepository repository;

    @Value("${app.benchmark.batch-timeout:PT1M}")
    private Duration batchTimeout;

    public BenchmarkRunResponse run(BenchmarkRunRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Укажите протокол REST или GRPC");
        }
        Protocol protocol = Protocol.fromValue(request.protocol());
        if (request.count() == null || request.count() < 1 || request.count() > 1_000) {
            throw new IllegalArgumentException("Количество сообщений должно быть от 1 до 1000");
        }
        if (request.itemCount() == null || request.itemCount() < 1 || request.itemCount() > 1000) {
            throw new IllegalArgumentException("Количество элементов в сообщении должно быть от 1 до 1000");
        }
        BiFunction<MessagePayload, Duration, Integer> client = protocol == Protocol.REST
                ? restMessageClient::send : grpcMessageClient::send;
        String batchId = UUID.randomUUID().toString();
        List<MessagePayload> payloads = IntStream.rangeClosed(1, request.count())
                .mapToObj(i -> MessagePayloadFactory.create(batchId, i, request.itemCount()))
                .toList();
        long totalBytes = 0;
        long start = System.nanoTime();
        long deadline = start + batchTimeout.toNanos();
        for (MessagePayload payload : payloads) {
            long remainingNanos = deadline - System.nanoTime();
            if (remainingNanos <= 0) {
                throw new IllegalStateException("Превышен дедлайн выполнения пачки: " + batchTimeout);
            }
            totalBytes += client.apply(payload, Duration.ofNanos(remainingNanos));
        }
        long durationMs = Math.max(1L, (System.nanoTime() - start) / 1_000_000L);
        BenchmarkRun run = repository.save(new BenchmarkRun()
                .setProtocol(protocol.name())
                .setRequestCount(request.count())
                .setItemCount(request.itemCount())
                .setDurationMs(durationMs)
                .setPayloadBytes(totalBytes)
                .setCreatedAt(Instant.now()));
        return new BenchmarkRunResponse()
                .id(run.getId())
                .protocol(run.getProtocol())
                .requestCount(run.getRequestCount())
                .itemCount(run.getItemCount())
                .durationMs(run.getDurationMs())
                .payloadBytes(run.getPayloadBytes())
                .createdAt(DateTimeFormatter.ISO_INSTANT.format(run.getCreatedAt()));
    }

}
