package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.web;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRow;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRun;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRunRepository;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.Protocol;
import java.time.ZoneId;
import java.util.List;
import java.util.function.Predicate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BenchmarkPageController {

    private final BenchmarkRunRepository repository;
    private final ZoneId displayZone;

    public BenchmarkPageController(
            BenchmarkRunRepository repository,
            @Value("${app.display-zone:Europe/Moscow}") String displayZone) {
        this.repository = repository;
        this.displayZone = ZoneId.of(displayZone);
    }

    @GetMapping("/")
    public String index(Model model) {
        List<BenchmarkRun> runs = repository.findAllByOrderByCreatedAtDescIdDesc();
        model.addAttribute("restHistory", history(runs, Protocol.REST));
        model.addAttribute("grpcHistory", history(runs, Protocol.GRPC));
        return "index";
    }

    private List<BenchmarkRow> history(List<BenchmarkRun> runs, Protocol protocol) {
        return runs.stream()
                .filter(ofProtocol(protocol))
                .map(run -> BenchmarkRow.from(run, displayZone))
                .toList();
    }

    private static Predicate<BenchmarkRun> ofProtocol(Protocol protocol) {
        return run -> run.getProtocol() == protocol;
    }
}
