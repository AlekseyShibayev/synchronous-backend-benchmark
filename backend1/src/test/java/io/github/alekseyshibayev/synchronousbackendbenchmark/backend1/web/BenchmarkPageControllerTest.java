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
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(controllers = BenchmarkPageController.class)
class BenchmarkPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BenchmarkRunRepository repository;

    @Test
    void showsDefaultsAndEmptyHistory() throws Exception {
        when(repository.findAllByOrderByCreatedAtDescIdDesc()).thenReturn(List.of());

        ResultActions page = mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("restHistory", hasSize(0)))
                .andExpect(model().attribute("grpcHistory", hasSize(0)));
        assertPageContains(page,
                "Synchronous Backend Benchmark",
                "Параметры запуска",
                "Количество сообщений",
                "1–10000",
                "id=\"count\"",
                "Количество элементов в сообщении",
                "1–1000",
                "id=\"item-count\"",
                "Запустить REST",
                "Запустить gRPC",
                "Последние запуски REST",
                "Последние запуски gRPC",
                "Время запуска",
                "Элементов в сообщении",
                "Время выполнения, ms",
                "Размер данных, КБ",
                "Запусков REST пока нет",
                "Запусков gRPC пока нет",
                "/js/app.js",
                "Как работает приложение",
                "id=\"request-flow\"",
                "data-node=\"front\"",
                "data-node=\"backend1\"",
                "data-node=\"backend2\"",
                "data-node=\"database1\"",
                "data-node=\"database2\"",
                "id=\"active-protocol-label\"",
                ">browser<",
                ">db1<",
                ">db2<",
                "Как выглядят отправляемые сообщения",
                "id=\"preview-rest-json\"",
                "Псевдокод сообщения в формате JSON.",
                "id=\"info-content\" class=\"collapsible-content\" hidden",
                "onclick=\"toggleBlock('info-content', this)\"",
                "<h3>Как выглядят отправляемые сообщения</h3>",
                "Развернуть");
        page.andExpect(content().string(not(containsString("Обновить пример"))));
    }

    @Test
    void showsSeparateHistoryTablesNewestFirstWithTimeItemCountAndFormattedDuration() throws Exception {
        BenchmarkRun newestGrpc = new BenchmarkRun(
                Protocol.GRPC, 5, 25, 1.23456, 640, Instant.parse("2026-12-19T10:00:02Z"));
        BenchmarkRun olderRest = new BenchmarkRun(
                Protocol.REST, 10, 100, 42.5, 2048, Instant.parse("2026-12-19T10:00:01Z"));
        when(repository.findAllByOrderByCreatedAtDescIdDesc()).thenReturn(List.of(newestGrpc, olderRest));

        ResultActions page = mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("grpcHistory", contains(
                        new BenchmarkRow("13:00:02", 5, 25, "1.235", 640, "0.6"))))
                .andExpect(model().attribute("restHistory", contains(
                        new BenchmarkRow("13:00:01", 10, 100, "42.500", 2048, "2.0"))));
        assertPageContains(page, "13:00:01", "13:00:02", "1.235", "0.6", "42.500", "2.0");
    }

    private static void assertPageContains(ResultActions page, String... fragments) throws Exception {
        for (String fragment : fragments) {
            page.andExpect(content().string(containsString(fragment)));
        }
    }
}
