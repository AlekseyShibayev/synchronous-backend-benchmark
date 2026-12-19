package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.preview;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.api.PreviewApi;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.api.model.PayloadPreviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PreviewApiController implements PreviewApi {

    private final PayloadPreviewService payloadPreviewService;

    @Override
    public ResponseEntity<PayloadPreviewResponse> getPayloadPreview() {
        PayloadPreviewService.PayloadPreview preview = payloadPreviewService.preview();
        PayloadPreviewResponse response = new PayloadPreviewResponse()
                .externalId(preview.externalId())
                .text(preview.text())
                .restJson(preview.restJson())
                .restBytes(preview.restBytes())
                .grpcText(preview.grpcText())
                .grpcBytes(preview.grpcBytes())
                .grpcMethod(preview.grpcMethod());
        return ResponseEntity.ok(response);
    }
}
