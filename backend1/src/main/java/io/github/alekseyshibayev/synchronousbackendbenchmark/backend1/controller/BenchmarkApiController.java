package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.controller;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.BenchmarkRunRequest;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.BenchmarkRunResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service.BenchmarkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class BenchmarkApiController implements BenchmarksApi {

    private final BenchmarkService benchmarkService;

    @Override
    public ResponseEntity<BenchmarkRunResponse> runBenchmark(BenchmarkRunRequest request) {
        return ResponseEntity.ok(benchmarkService.run(request));
    }
}
