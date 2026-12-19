package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.preview;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = PreviewApiController.class)
class PreviewApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PayloadPreviewService payloadPreviewService;

    @Test
    void returnsRestAndGrpcPayloadPreview() throws Exception {
        when(payloadPreviewService.preview(5)).thenReturn(new PayloadPreviewService.PayloadPreview(
                "batch-1",
                "message-batch-1",
                5,
                "{\n  \"externalId\" : \"batch-1\",\n  \"text\" : \"message-batch-1\"\n}",
                111,
                "external_id: \"batch-1\"\ntext: \"message-batch-1\"\n",
                88,
                "io.github.alekseyshibayev.synchronousbackendbenchmark.echo.v1.MessageService/Echo"));

        mockMvc.perform(get("/api/payload-preview").param("itemCount", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.externalId").value("batch-1"))
                .andExpect(jsonPath("$.text").value("message-batch-1"))
                .andExpect(jsonPath("$.itemCount").value(5))
                .andExpect(jsonPath("$.restJson").value(org.hamcrest.Matchers.containsString("externalId")))
                .andExpect(jsonPath("$.restBytes").value(111))
                .andExpect(jsonPath("$.grpcText").value(org.hamcrest.Matchers.containsString("external_id")))
                .andExpect(jsonPath("$.grpcBytes").value(88))
                .andExpect(jsonPath("$.grpcMethod").value(org.hamcrest.Matchers.containsString("MessageService/Echo")));
    }

    @Test
    void returnsBadRequestWhenPreviewItemCountIsInvalid() throws Exception {
        when(payloadPreviewService.preview(0))
                .thenThrow(new IllegalArgumentException("Количество элементов в сообщении должно быть от 1 до 1000"));

        mockMvc.perform(get("/api/payload-preview").param("itemCount", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value(org.hamcrest.Matchers.containsString("от 1 до 1000")));
    }
}
