package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.GrpcMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.entity.BenchmarkRun;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.repository.BenchmarkRunRepository;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.util.Map;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.autoconfigure.exclude="
                + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
                + "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration,"
                + "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration")
@AutoConfigureTestRestTemplate
class ErrorHttpStatusTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @MockitoBean
    private RestMessageClient restMessageClient;

    @MockitoBean
    private GrpcMessageClient grpcMessageClient;

    @MockitoBean
    private BenchmarkRunRepository repository;

    @Test
    void validationErrorReturnsServerErrorAndDoesNotCallBackend2() {
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/benchmark-runs",
                Map.of("protocol", "REST", "count", 0, "itemCount", 10),
                String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        verifyNoInteractions(restMessageClient, grpcMessageClient, repository);
    }

    @Test
    void backend2FailureReturnsServerErrorAndDoesNotSaveRun() {
        when(restMessageClient.send(any(MessagePayload.class), any(Duration.class)))
                .thenThrow(new RuntimeException("backend2 недоступен"));

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/benchmark-runs",
                Map.of("protocol", "REST", "count", 5, "itemCount", 10),
                String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        verify(repository, never()).save(any(BenchmarkRun.class));
    }
}
