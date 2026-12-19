package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.web;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRow;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRun;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRunRepository;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.Protocol;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class BenchmarkPageController {

    private static final Locale RU = Locale.forLanguageTag("ru-RU");

    private final BenchmarkRunRepository repository;

    @GetMapping("/")
    public String index(Model model) {
        List<BenchmarkRun> runs = repository.findAllByOrderByCreatedAtDescIdDesc();
        List<BenchmarkRow> history = runs.stream()
                .map(BenchmarkRow::from)
                .toList();
        BenchmarkRun latestRest = latest(runs, Protocol.REST);
        BenchmarkRun latestGrpc = latest(runs, Protocol.GRPC);
        model.addAttribute("history", history);
        model.addAttribute("latestRest", latestRest == null ? null : BenchmarkRow.from(latestRest));
        model.addAttribute("latestGrpc", latestGrpc == null ? null : BenchmarkRow.from(latestGrpc));
        model.addAttribute("comparisonText", comparisonText(latestRest, latestGrpc));
        return "index";
    }

    private static BenchmarkRun latest(List<BenchmarkRun> runs, Protocol protocol) {
        return runs.stream()
                .filter(run -> run.getProtocol() == protocol)
                .findFirst()
                .orElse(null);
    }

    private static String comparisonText(BenchmarkRun rest, BenchmarkRun grpc) {
        if (rest == null || grpc == null || rest.getRequestCount() != grpc.getRequestCount()) {
            return null;
        }
        List<String> parts = new ArrayList<>();
        if (rest.getDurationMs() > 0 && grpc.getDurationMs() > 0
                && rest.getDurationMs() != grpc.getDurationMs()) {
            boolean grpcFaster = grpc.getDurationMs() < rest.getDurationMs();
            double ratio = grpcFaster
                    ? rest.getDurationMs() / grpc.getDurationMs()
                    : grpc.getDurationMs() / rest.getDurationMs();
            parts.add(String.format(RU, "%s быстрее в %.1f×", grpcFaster ? "gRPC" : "REST", ratio));
        }
        if (rest.getPayloadBytes() > 0 && grpc.getPayloadBytes() != rest.getPayloadBytes()) {
            boolean grpcLighter = grpc.getPayloadBytes() < rest.getPayloadBytes();
            double percent = grpcLighter
                    ? (rest.getPayloadBytes() - grpc.getPayloadBytes()) * 100.0 / rest.getPayloadBytes()
                    : (grpc.getPayloadBytes() - rest.getPayloadBytes()) * 100.0 / grpc.getPayloadBytes();
            parts.add(String.format(RU, "данных %s на %.0f%%", grpcLighter ? "меньше" : "больше", percent));
        }
        return parts.isEmpty() ? null : String.join(" · ", parts);
    }
}
