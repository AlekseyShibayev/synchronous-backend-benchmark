package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.controller;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.entity.BenchmarkRun;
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

@WebMvcTest(controllers = HistoryApiController.class)
@org.springframework.context.annotation.Import(io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service.BenchmarkPageService.class)
class HistoryApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BenchmarkRunRepository repository;

    @Test
    void returnsHistorySliceWithNextCursor() throws Exception {
        BenchmarkRun run = new BenchmarkRun()
                .setId(1L)
                .setProtocol("REST")
                .setRequestCount(2)
                .setItemCount(3)
                .setDurationMs(4L)
                .setPayloadBytes(1024)
                .setCreatedAt(Instant.parse("2026-12-19T10:00:00Z"));
        when(repository.findByProtocolOrderByCreatedAtDescIdDesc(eq("REST"), any(Pageable.class)))
                .thenReturn(new SliceImpl<>(List.of(run), PageRequest.of(0, 10), true));

        mockMvc.perform(get("/api/history").param("protocol", "REST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.nextCreatedAt").value("2026-12-19T10:00:00Z"))
                .andExpect(jsonPath("$.nextId").value(1))
                .andExpect(jsonPath("$.rows[0].createdAt").value("2026-12-19T10:00:00Z"))
                .andExpect(jsonPath("$.rows[0].durationMs").value(4))
                .andExpect(jsonPath("$.rows[0].payloadKb").value("1.0"));
    }

    @Test
    void loadsNextPageByCursor() throws Exception {
        when(repository.findHistoryBefore(eq("REST"), eq(Instant.parse("2026-12-19T10:00:00Z")),
                eq(1L), any(Pageable.class)))
                .thenReturn(new SliceImpl<>(List.of(), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/history")
                        .param("protocol", "REST")
                        .param("cursorCreatedAt", "2026-12-19T10:00:00Z")
                        .param("cursorId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.nextCreatedAt").doesNotExist())
                .andExpect(jsonPath("$.nextId").doesNotExist())
                .andExpect(jsonPath("$.rows").isEmpty());
    }

    @Test
    void rejectsInvalidSizeAndCursor() {
        assertInvalidHistory("size", "0");
        assertInvalidHistory("size", "101");
        assertInvalidCursor("2026-12-19T10:00:00Z", null);
        assertInvalidCursor(null, "1");
        assertInvalidCursor("", "1");
        assertInvalidCursor("not-a-date", "1");
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsMissingProtocolWithBadRequestAndUnknownProtocolInService() throws Exception {
        mockMvc.perform(get("/api/history"))
                .andExpect(status().isBadRequest());
        assertThatThrownBy(() -> mockMvc.perform(get("/api/history").param("protocol", "SOAP")))
                .hasRootCauseInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(repository);
    }

    private void assertInvalidHistory(String parameter, String value) {
        assertThatThrownBy(() -> mockMvc.perform(get("/api/history")
                        .param("protocol", "REST")
                        .param(parameter, value)))
                .hasCauseInstanceOf(IllegalArgumentException.class);
    }

    private void assertInvalidCursor(String cursorCreatedAt, String cursorId) {
        var request = get("/api/history").param("protocol", "REST");
        if (cursorCreatedAt != null) {
            request.param("cursorCreatedAt", cursorCreatedAt);
        }
        if (cursorId != null) {
            request.param("cursorId", cursorId);
        }
        assertThatThrownBy(() -> mockMvc.perform(request))
                .hasCauseInstanceOf(IllegalArgumentException.class);
    }
}
