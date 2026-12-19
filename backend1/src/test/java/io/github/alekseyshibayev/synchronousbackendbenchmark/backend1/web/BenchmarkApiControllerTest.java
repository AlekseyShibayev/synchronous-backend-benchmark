package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkExecutionException;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkRun;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkService;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.Protocol;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = BenchmarkApiController.class)
class BenchmarkApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BenchmarkService benchmarkService;

    @Test
    void runsRestBatchAndReturnsRun() throws Exception {
        when(benchmarkService.run(Protocol.REST, 5, 100))
                .thenReturn(new BenchmarkRun(Protocol.REST, 5, 100, 12.5, 640, Instant.parse("2026-12-19T10:00:00Z")));

        mockMvc.perform(post("/api/benchmark-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"protocol":"REST","count":5,"itemCount":100}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.protocol").value("REST"))
                .andExpect(jsonPath("$.requestCount").value(5))
                .andExpect(jsonPath("$.itemCount").value(100))
                .andExpect(jsonPath("$.durationMs").value(12.5))
                .andExpect(jsonPath("$.payloadBytes").value(640))
                .andExpect(jsonPath("$.createdAt").value("2026-12-19T10:00:00Z"));

        verify(benchmarkService).run(Protocol.REST, 5, 100);
    }

    @Test
    void runsGrpcBatchAndReturnsRun() throws Exception {
        when(benchmarkService.run(Protocol.GRPC, 7, 25))
                .thenReturn(new BenchmarkRun(Protocol.GRPC, 7, 25, 8.25, 434, Instant.parse("2026-12-19T10:01:00Z")));

        mockMvc.perform(post("/api/benchmark-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"protocol":"GRPC","count":7,"itemCount":25}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.protocol").value("GRPC"))
                .andExpect(jsonPath("$.requestCount").value(7))
                .andExpect(jsonPath("$.itemCount").value(25))
                .andExpect(jsonPath("$.durationMs").value(8.25))
                .andExpect(jsonPath("$.payloadBytes").value(434))
                .andExpect(jsonPath("$.createdAt").value("2026-12-19T10:01:00Z"));

        verify(benchmarkService).run(Protocol.GRPC, 7, 25);
    }

    @Test
    void rejectsZeroCount() throws Exception {
        assertBadRequest("""
                {"protocol":"REST","count":0,"itemCount":10}
                """, "от 1 до 10000");
    }

    @Test
    void rejectsCountAboveMaximum() throws Exception {
        assertBadRequest("""
                {"protocol":"REST","count":10001,"itemCount":10}
                """, "от 1 до 10000");
    }

    @Test
    void rejectsMissingCount() throws Exception {
        assertBadRequest("""
                {"protocol":"REST","itemCount":10}
                """, "от 1 до 10000");
    }

    @Test
    void rejectsMissingItemCount() throws Exception {
        assertBadRequest("""
                {"protocol":"REST","count":5}
                """, "от 1 до 1000");
    }

    @Test
    void rejectsZeroItemCount() throws Exception {
        assertBadRequest("""
                {"protocol":"REST","count":5,"itemCount":0}
                """, "от 1 до 1000");
    }

    @Test
    void rejectsItemCountAboveMaximum() throws Exception {
        assertBadRequest("""
                {"protocol":"GRPC","count":5,"itemCount":1001}
                """, "от 1 до 1000");
    }

    @Test
    void rejectsMissingProtocol() throws Exception {
        assertBadRequest("""
                {"count":5,"itemCount":10}
                """, "Укажите протокол");
    }

    @Test
    void rejectsUnknownProtocol() throws Exception {
        assertBadRequest("""
                {"protocol":"SOAP","count":5,"itemCount":10}
                """, "Некорректный JSON");
    }

    @Test
    void rejectsNonNumericCount() throws Exception {
        assertBadRequest("""
                {"protocol":"REST","count":"abc","itemCount":10}
                """, "Некорректный JSON");
    }

    @Test
    void rejectsNonNumericItemCount() throws Exception {
        assertBadRequest("""
                {"protocol":"REST","count":5,"itemCount":"abc"}
                """, "Некорректный JSON");
    }

    @Test
    void returnsBadGatewayWhenBackend2Fails() throws Exception {
        when(benchmarkService.run(Protocol.REST, 5, 10))
                .thenThrow(new BenchmarkExecutionException(
                        "Ошибка вызова backend2 по REST: backend2 недоступен", new RuntimeException()));

        mockMvc.perform(post("/api/benchmark-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"protocol":"REST","count":5,"itemCount":10}
                                """))
                .andExpect(status().isBadGateway())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Ошибка вызова backend2")));

        verify(benchmarkService).run(Protocol.REST, 5, 10);
    }

    private void assertBadRequest(String body, String expectedMessagePart) throws Exception {
        mockMvc.perform(post("/api/benchmark-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString(expectedMessagePart)));

        verifyNoInteractions(benchmarkService);
    }
}
