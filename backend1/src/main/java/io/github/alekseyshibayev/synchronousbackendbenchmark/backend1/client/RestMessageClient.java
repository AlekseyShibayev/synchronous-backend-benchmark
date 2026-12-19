package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class RestMessageClient implements MessageClient {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final RestClient backend2RestClient;

    public int send(MessagePayload payload) {
        byte[] body = serialize(payload);
        backend2RestClient.post()
                .uri("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
        return body.length;
    }

    public static byte[] serialize(MessagePayload payload) {
        return JSON_MAPPER.writeValueAsBytes(payload);
    }

    public static String toPrettyJson(MessagePayload payload) {
        return JSON_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(payload);
    }
}
