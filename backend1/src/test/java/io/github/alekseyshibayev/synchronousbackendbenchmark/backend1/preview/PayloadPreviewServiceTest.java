package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.preview;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.client.RestMessageClient;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageContract;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessagePayload;
import java.util.List;
import org.junit.jupiter.api.Test;

class PayloadPreviewServiceTest {

    private final PayloadPreviewService service = new PayloadPreviewService();

    @Test
    void buildsRestJsonAndGrpcProtobufPreviewForSameMessage() {
        PayloadPreviewService.PayloadPreview preview = service.preview(null);

        assertThat(preview.externalId()).endsWith("-1");
        assertThat(preview.text()).isEqualTo("message-" + preview.externalId());
        assertThat(preview.itemCount()).isEqualTo(MessageContract.DEFAULT_ITEM_COUNT);

        List<MessageItem> expectedItems = previewItems(preview.externalId(), MessageContract.DEFAULT_ITEM_COUNT);
        assertThat(preview.restJson())
                .contains("\"externalId\"")
                .contains(preview.externalId())
                .contains("\"text\"")
                .contains(preview.text())
                .contains("\"items\"")
                .contains("\"key\" : \"item-1\"")
                .contains("\"value\" : \"" + expectedItems.get(0).value() + "\"");
        assertThat(preview.restBytes())
                .isEqualTo(RestMessageClient.serialize(
                        new MessagePayload(preview.externalId(), preview.text(), expectedItems)).length)
                .isPositive();

        assertThat(preview.grpcText())
                .contains("external_id: \"" + preview.externalId() + "\"")
                .contains("text: \"" + preview.text() + "\"")
                .contains("items {")
                .contains("key: \"item-1\"")
                .contains("value: \"" + expectedItems.get(0).value() + "\"");
        assertThat(preview.grpcBytes()).isPositive();
        assertThat(preview.grpcMethod())
                .isEqualTo("io.github.alekseyshibayev.synchronousbackendbenchmark.echo.v1.MessageService/Echo");
    }

    @Test
    void grpcPayloadIsSmallerThanRestJsonForDemoMessage() {
        PayloadPreviewService.PayloadPreview preview = service.preview(null);

        assertThat(preview.grpcBytes()).isLessThan(preview.restBytes());
    }

    @Test
    void usesRequestedItemCount() {
        PayloadPreviewService.PayloadPreview preview = service.preview(3);

        assertThat(preview.itemCount()).isEqualTo(3);
        assertThat(preview.restJson()).contains("item-3").doesNotContain("item-4");
        assertThat(preview.grpcText()).contains("key: \"item-3\"").doesNotContain("key: \"item-4\"");
    }

    @Test
    void rejectsItemCountOutOfRange() {
        assertThatThrownBy(() -> service.preview(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("от 1 до 1000");
        assertThatThrownBy(() -> service.preview(1001))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("от 1 до 1000");
    }

    private static List<MessageItem> previewItems(String externalId, int itemCount) {
        String batchId = externalId.substring(0, externalId.length() - 2);
        return java.util.stream.IntStream.rangeClosed(1, itemCount)
                .mapToObj(index -> new MessageItem(
                        MessageContract.ITEM_KEY_PREFIX + index,
                        MessageContract.ITEM_VALUE_PREFIX + batchId + "-1-" + index))
                .toList();
    }
}
