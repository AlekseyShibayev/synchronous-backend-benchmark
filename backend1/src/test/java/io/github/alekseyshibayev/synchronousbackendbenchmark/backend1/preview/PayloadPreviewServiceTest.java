package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.preview;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import org.junit.jupiter.api.Test;

class PayloadPreviewServiceTest {

    private final PayloadPreviewService service = new PayloadPreviewService();

    @Test
    void buildsRestJsonAndGrpcProtobufPreviewForSameMessage() {
        PayloadPreviewService.PayloadPreview preview = service.preview();

        assertThat(preview.externalId()).endsWith("-1");
        assertThat(preview.text()).isEqualTo("message-" + preview.externalId());

        assertThat(preview.restJson())
                .contains("\"externalId\"")
                .contains(preview.externalId())
                .contains("\"text\"")
                .contains(preview.text());
        assertThat(preview.restBytes())
                .isEqualTo(RestMessageClient.serialize(new MessagePayload(preview.externalId(), preview.text())).length)
                .isPositive();

        assertThat(preview.grpcText())
                .contains("external_id: \"" + preview.externalId() + "\"")
                .contains("text: \"" + preview.text() + "\"");
        assertThat(preview.grpcBytes()).isPositive();
        assertThat(preview.grpcMethod())
                .isEqualTo("io.github.alekseyshibayev.synchronousbackendbenchmark.echo.v1.MessageService/Echo");
    }

    @Test
    void grpcPayloadIsSmallerThanRestJsonForDemoMessage() {
        PayloadPreviewService.PayloadPreview preview = service.preview();

        assertThat(preview.grpcBytes()).isLessThan(preview.restBytes());
    }
}
