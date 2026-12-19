package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.controller;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.model.PayloadPreviewResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service.PayloadPreviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PreviewApiController implements PreviewApi {

    private final PayloadPreviewService payloadPreviewService;

    @Override
    public ResponseEntity<PayloadPreviewResponse> getPayloadPreview(Integer itemCount) {
        return ResponseEntity.ok(payloadPreviewService.preview(itemCount));
    }
}
