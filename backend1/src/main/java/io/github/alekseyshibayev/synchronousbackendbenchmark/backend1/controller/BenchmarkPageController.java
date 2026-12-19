package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.controller;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service.BenchmarkPageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class BenchmarkPageController {

    private final BenchmarkPageService benchmarkPageService;

    @GetMapping("/")
    public String index(Model model) {
        benchmarkPageService.populateModel(model);
        return "index";
    }
}
