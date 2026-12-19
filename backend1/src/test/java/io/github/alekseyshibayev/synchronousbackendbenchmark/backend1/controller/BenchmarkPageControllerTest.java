package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.entity.BenchmarkRun;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.BenchmarkRow;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.repository.BenchmarkRunRepository;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.SliceImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(controllers = BenchmarkPageController.class)
@org.springframework.context.annotation.Import(io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service.BenchmarkPageService.class)
class BenchmarkPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BenchmarkRunRepository repository;

    @Test
    void showsDefaultsAndEmptyHistory() throws Exception {
        SliceImpl<BenchmarkRun> empty = new SliceImpl<>(List.of(), PageRequest.of(0, 10), false);
        when(repository.findByProtocolOrderByCreatedAtDescIdDesc(eq("REST"), any(Pageable.class)))
                .thenReturn(empty);
        when(repository.findByProtocolOrderByCreatedAtDescIdDesc(eq("GRPC"), any(Pageable.class)))
                .thenReturn(empty);

        ResultActions page = mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("restHistory", hasSize(0)))
                .andExpect(model().attribute("grpcHistory", hasSize(0)));
        assertPageContains(page,
                "Synchronous Backend Benchmark",
                "Параметры запуска",
                "Количество сообщений",
                "1–1000",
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
        BenchmarkRun newestGrpc = new BenchmarkRun()
                .setProtocol("GRPC")
                .setRequestCount(5)
                .setItemCount(25)
                .setDurationMs(1235L)
                .setPayloadBytes(640)
                .setCreatedAt(Instant.parse("2026-12-19T10:00:02Z"));
        BenchmarkRun olderRest = new BenchmarkRun()
                .setProtocol("REST")
                .setRequestCount(10)
                .setItemCount(100)
                .setDurationMs(42500L)
                .setPayloadBytes(2048)
                .setCreatedAt(Instant.parse("2026-12-19T10:00:01Z"));
        when(repository.findByProtocolOrderByCreatedAtDescIdDesc(eq("REST"), any(Pageable.class)))
                .thenReturn(new SliceImpl<>(List.of(olderRest), PageRequest.of(0, 10), false));
        when(repository.findByProtocolOrderByCreatedAtDescIdDesc(eq("GRPC"), any(Pageable.class)))
                .thenReturn(new SliceImpl<>(List.of(newestGrpc), PageRequest.of(0, 10), false));

        ResultActions page = mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("grpcHistory", contains(
                        new BenchmarkRow("2026-12-19T10:00:02Z", 5, 25, 1235L, 640, "0.6"))))
                .andExpect(model().attribute("restHistory", contains(
                        new BenchmarkRow("2026-12-19T10:00:01Z", 10, 100, 42500L, 2048, "2.0"))));
        assertPageContains(page,
                "2026-12-19T10:00:01Z", "2026-12-19T10:00:02Z",
                "1235", "0.6", "42500", "2.0");
    }

    @Test
    void passesSeparateNextCursorFieldsToHistoryTables() throws Exception {
        BenchmarkRun run = new BenchmarkRun()
                .setId(15L)
                .setProtocol("REST")
                .setRequestCount(2)
                .setItemCount(3)
                .setDurationMs(4L)
                .setPayloadBytes(1024)
                .setCreatedAt(Instant.parse("2026-12-19T10:00:00Z"));
        when(repository.findByProtocolOrderByCreatedAtDescIdDesc(eq("REST"), any(Pageable.class)))
                .thenReturn(new SliceImpl<>(List.of(run), PageRequest.of(0, 10), true));
        when(repository.findByProtocolOrderByCreatedAtDescIdDesc(eq("GRPC"), any(Pageable.class)))
                .thenReturn(new SliceImpl<>(List.of(), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("restNextCreatedAt", "2026-12-19T10:00:00Z"))
                .andExpect(model().attribute("restNextId", 15L))
                .andExpect(content().string(containsString("data-next-created-at=\"2026-12-19T10:00:00Z\"")))
                .andExpect(content().string(containsString("data-next-id=\"15\"")));
    }

    private static void assertPageContains(ResultActions page, String... fragments) throws Exception {
        for (String fragment : fragments) {
            page.andExpect(content().string(containsString(fragment)));
        }
    }
}
