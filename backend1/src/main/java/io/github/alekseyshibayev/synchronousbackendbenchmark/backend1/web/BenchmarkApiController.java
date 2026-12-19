package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.web;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.api.BenchmarksApi;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.api.model.BenchmarkProtocol;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.api.model.BenchmarkRunRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.api.model.BenchmarkRunResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRun;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkService;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.Protocol;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class BenchmarkApiController implements BenchmarksApi {

    private final BenchmarkService benchmarkService;

    @Override
    public ResponseEntity<BenchmarkRunResponse> runBenchmark(BenchmarkRunRequest benchmarkRunRequest) {
        Protocol protocol = Protocol.valueOf(benchmarkRunRequest.getProtocol().name());
        BenchmarkRun run = benchmarkService.run(protocol, benchmarkRunRequest.getCount(), benchmarkRunRequest.getItemCount());
        BenchmarkRunResponse response = new BenchmarkRunResponse()
                .id(run.getId())
                .protocol(BenchmarkProtocol.fromValue(run.getProtocol().name()))
                .requestCount(run.getRequestCount())
                .itemCount(run.getItemCount())
                .durationMs(run.getDurationMs())
                .payloadBytes(run.getPayloadBytes())
                .createdAt(DateTimeFormatter.ISO_INSTANT.format(run.getCreatedAt()));
        return ResponseEntity.ok(response);
    }
}
