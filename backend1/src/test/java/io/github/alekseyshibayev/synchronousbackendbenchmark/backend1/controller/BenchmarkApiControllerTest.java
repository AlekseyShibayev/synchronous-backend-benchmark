package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.GrpcMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.entity.BenchmarkRun;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.repository.BenchmarkRunRepository;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = BenchmarkApiController.class)
@org.springframework.context.annotation.Import(io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service.BenchmarkService.class)
class BenchmarkApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RestMessageClient restMessageClient;

    @MockitoBean
    private GrpcMessageClient grpcMessageClient;

    @MockitoBean
    private BenchmarkRunRepository repository;

    @Test
    void runsRestBatchAndSavesRun() throws Exception {
        when(restMessageClient.send(any(MessagePayload.class), any(Duration.class))).thenReturn(120);
        when(repository.save(any(BenchmarkRun.class))).thenAnswer(invocation ->
                ((BenchmarkRun) invocation.getArgument(0)).setId(1L));

        mockMvc.perform(post("/api/benchmark-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"protocol":"REST","count":5,"itemCount":100}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.protocol").value("REST"))
                .andExpect(jsonPath("$.requestCount").value(5))
                .andExpect(jsonPath("$.itemCount").value(100))
                .andExpect(jsonPath("$.payloadBytes").value(600));

        verify(restMessageClient, times(5)).send(any(MessagePayload.class), any(Duration.class));
        verifyNoInteractions(grpcMessageClient);
        ArgumentCaptor<BenchmarkRun> saved = ArgumentCaptor.forClass(BenchmarkRun.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getProtocol()).isEqualTo("REST");
        assertThat(saved.getValue().getDurationMs()).isPositive();
    }

    @Test
    void runsGrpcBatchAndSavesRun() throws Exception {
        when(grpcMessageClient.send(any(MessagePayload.class), any(Duration.class))).thenReturn(80);
        when(repository.save(any(BenchmarkRun.class))).thenAnswer(invocation ->
                ((BenchmarkRun) invocation.getArgument(0)).setId(1L));

        mockMvc.perform(post("/api/benchmark-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"protocol":"GRPC","count":2,"itemCount":5}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.protocol").value("GRPC"))
                .andExpect(jsonPath("$.payloadBytes").value(160));

        verify(grpcMessageClient, times(2)).send(any(MessagePayload.class), any(Duration.class));
        verifyNoInteractions(restMessageClient);
        verify(repository).save(any(BenchmarkRun.class));
    }

    @Test
    void rejectsInvalidFieldsWithException() {
        assertInvalid("""
                {"protocol":"REST","count":0,"itemCount":10}
                """);
        assertInvalid("""
                {"protocol":"REST","count":1001,"itemCount":10}
                """);
        assertInvalid("""
                {"protocol":"REST","count":5,"itemCount":0}
                """);
        assertInvalid("""
                {"protocol":"REST","count":5,"itemCount":1001}
                """);
        assertInvalid("""
                {"protocol":"REST","count":5}
                """);
        assertInvalid("""
                {"count":5,"itemCount":10}
                """);
        assertInvalid("""
                {"protocol":"SOAP","count":5,"itemCount":10}
                """);
        verifyNoInteractions(restMessageClient, grpcMessageClient, repository);
    }

    @Test
    void rejectsMalformedJsonWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/benchmark-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"protocol":"REST","count":"abc","itemCount":10}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/benchmark-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"protocol":"REST","count":5,"itemCount":"abc"}
                                """))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(restMessageClient, grpcMessageClient, repository);
    }

    @Test
    void doesNotSaveWhenBackend2Fails() {
        when(restMessageClient.send(any(MessagePayload.class), any(Duration.class)))
                .thenThrow(new RuntimeException("backend2 недоступен"));

        assertThatThrownBy(() -> mockMvc.perform(post("/api/benchmark-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"protocol":"REST","count":5,"itemCount":10}
                                """)))
                .hasRootCauseInstanceOf(RuntimeException.class);

        verify(repository, never()).save(any(BenchmarkRun.class));
    }

    private void assertInvalid(String body) {
        assertThatThrownBy(() -> mockMvc.perform(post("/api/benchmark-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)))
                .hasRootCauseInstanceOf(IllegalArgumentException.class);
    }
}
