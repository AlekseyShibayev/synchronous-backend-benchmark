package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.controller;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.HistoryPageResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service.BenchmarkPageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class HistoryApiController implements HistoryApi {

    private final BenchmarkPageService benchmarkPageService;

    @Override
    public ResponseEntity<HistoryPageResponse> getHistory(String protocol, String cursorCreatedAt,
                                                           Long cursorId, Integer size) {
        return ResponseEntity.ok(benchmarkPageService.getHistory(protocol, cursorCreatedAt, cursorId, size));
    }
}
