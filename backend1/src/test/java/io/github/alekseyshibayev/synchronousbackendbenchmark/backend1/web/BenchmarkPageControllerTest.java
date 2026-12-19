package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.web;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRow;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRun;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRunRepository;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.Protocol;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = BenchmarkPageController.class)
class BenchmarkPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BenchmarkRunRepository repository;

    @Test
    void showsDefaultsAndEmptyHistory() throws Exception {
        when(repository.findAllByOrderByCreatedAtDescIdDesc()).thenReturn(List.of());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("restHistory", hasSize(0)))
                .andExpect(model().attribute("grpcHistory", hasSize(0)))
                .andExpect(content().string(containsString("Synchronous Backend Benchmark")))
                .andExpect(content().string(containsString("Параметры запуска")))
                .andExpect(content().string(containsString("Количество сообщений")))
                .andExpect(content().string(containsString("1–10000")))
                .andExpect(content().string(containsString("id=\"count\"")))
                .andExpect(content().string(containsString("Количество элементов в сообщении")))
                .andExpect(content().string(containsString("1–1000")))
                .andExpect(content().string(containsString("id=\"item-count\"")))
                .andExpect(content().string(containsString("Запустить REST")))
                .andExpect(content().string(containsString("Запустить gRPC")))
                .andExpect(content().string(containsString("Последние запуски REST")))
                .andExpect(content().string(containsString("Последние запуски gRPC")))
                .andExpect(content().string(containsString("Время запуска")))
                .andExpect(content().string(containsString("Количество сообщений")))
                .andExpect(content().string(containsString("Элементов в сообщении")))
                .andExpect(content().string(containsString("Время выполнения, ms")))
                .andExpect(content().string(containsString("Размер данных, КБ")))
                .andExpect(content().string(containsString("Запусков REST пока нет")))
                .andExpect(content().string(containsString("Запусков gRPC пока нет")))
                .andExpect(content().string(containsString("/js/app.js")))
                .andExpect(content().string(containsString("Как работает приложение")))
                .andExpect(content().string(containsString("id=\"request-flow\"")))
                .andExpect(content().string(containsString("data-node=\"front\"")))
                .andExpect(content().string(containsString("data-node=\"backend1\"")))
                .andExpect(content().string(containsString("data-node=\"backend2\"")))
                .andExpect(content().string(containsString("data-node=\"database1\"")))
                .andExpect(content().string(containsString("data-node=\"database2\"")))
                .andExpect(content().string(containsString("HTTP-запрос")))
                .andExpect(content().string(containsString("echo-ответ")))
                .andExpect(content().string(containsString("Как выглядят отправляемые сообщения")))
                .andExpect(content().string(containsString("id=\"preview-rest-json\"")))
                .andExpect(content().string(containsString("Псевдокод сообщения в формате JSON.")))
                .andExpect(content().string(not(containsString("Обновить пример"))))
                .andExpect(content().string(containsString("id=\"info-content\" class=\"collapsible-content\" hidden")))
                .andExpect(content().string(containsString("onclick=\"toggleBlock('info-content', this)\"")))
                .andExpect(content().string(containsString("<h3>Как выглядят отправляемые сообщения</h3>")))
                .andExpect(content().string(containsString("Развернуть")));
    }

    @Test
    void showsSeparateHistoryTablesNewestFirstWithTimeItemCountAndFormattedDuration() throws Exception {
        BenchmarkRun newestGrpc = new BenchmarkRun(
                Protocol.GRPC, 5, 25, 1.23456, 640, Instant.parse("2026-12-19T10:00:02Z"));
        BenchmarkRun olderRest = new BenchmarkRun(
                Protocol.REST, 10, 100, 42.5, 2048, Instant.parse("2026-12-19T10:00:01Z"));
        when(repository.findAllByOrderByCreatedAtDescIdDesc()).thenReturn(List.of(newestGrpc, olderRest));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("grpcHistory", contains(
                        new BenchmarkRow("13:00:02", 5, 25, "1.235", 640, "0.6"))))
                .andExpect(model().attribute("restHistory", contains(
                        new BenchmarkRow("13:00:01", 10, 100, "42.500", 2048, "2.0"))))
                .andExpect(content().string(containsString("13:00:01")))
                .andExpect(content().string(containsString("13:00:02")))
                .andExpect(content().string(containsString("1.235")))
                .andExpect(content().string(containsString("0.6")))
                .andExpect(content().string(containsString("42.500")))
                .andExpect(content().string(containsString("2.0")));
    }
}
