package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Component
public class RestMessageClient {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();
    private static final Duration MAX_CONNECT_TIMEOUT = Duration.ofSeconds(2);
    private static final Duration MAX_CALL_TIMEOUT = Duration.ofSeconds(10);

    @Value("${app.backend2.rest-url:http://localhost:8081}")
    private String baseUrl;

    public int send(MessagePayload payload, Duration timeout) {
        Duration effectiveTimeout = timeout.compareTo(MAX_CALL_TIMEOUT) < 0 ? timeout : MAX_CALL_TIMEOUT;
        if (effectiveTimeout.isZero() || effectiveTimeout.isNegative()) {
            effectiveTimeout = Duration.ofMillis(1);
        }
        Duration connectTimeout = effectiveTimeout.dividedBy(2).compareTo(MAX_CONNECT_TIMEOUT) < 0
                ? effectiveTimeout.dividedBy(2) : MAX_CONNECT_TIMEOUT;
        if (connectTimeout.isZero()) {
            connectTimeout = Duration.ofMillis(1);
        }
        Duration readTimeout = effectiveTimeout.minus(connectTimeout);
        if (readTimeout.isZero() || readTimeout.isNegative()) {
            readTimeout = Duration.ofMillis(1);
        }

        byte[] body = serialize(payload);
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(connectTimeout)
                .build();
        try {
            JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
            requestFactory.setReadTimeout(readTimeout);
            RestClient.builder()
                    .baseUrl(baseUrl)
                    .requestFactory(requestFactory)
                    .build()
                    .post()
                    .uri("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } finally {
            httpClient.close();
        }
        return body.length;
    }

    public static byte[] serialize(MessagePayload payload) {
        return JSON_MAPPER.writeValueAsBytes(payload);
    }

    public static String toPrettyJson(MessagePayload payload) {
        return JSON_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(payload);
    }
}
