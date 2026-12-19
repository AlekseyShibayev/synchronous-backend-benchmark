package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.web;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRow;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRunRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class BenchmarkPageController {

    private final BenchmarkRunRepository repository;

    @GetMapping("/")
    public String index(Model model) {
        List<BenchmarkRow> history = repository.findAllByOrderByCreatedAtDescIdDesc().stream()
                .map(BenchmarkRow::from)
                .toList();
        model.addAttribute("history", history);
        return "index";
    }
}
