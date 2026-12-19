package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.controller;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = PreviewApiController.class)
@org.springframework.context.annotation.Import(io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.service.PayloadPreviewService.class)
class PreviewApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsRestAndGrpcPayloadPreview() throws Exception {
        mockMvc.perform(get("/api/payload-preview").param("itemCount", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.externalId").value(endsWith("-1")))
                .andExpect(jsonPath("$.itemCount").value(5))
                .andExpect(jsonPath("$.restJson").value(containsString("\"item-5\"")))
                .andExpect(jsonPath("$.restBytes").isNumber())
                .andExpect(jsonPath("$.grpcText").value(containsString("item-5")))
                .andExpect(jsonPath("$.grpcBytes").isNumber())
                .andExpect(jsonPath("$.grpcMethod").value(containsString("MessageService/Echo")));
    }

    @Test
    void returnsDefaultItemCount() throws Exception {
        mockMvc.perform(get("/api/payload-preview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount").value(100));
    }

    @Test
    void rejectsInvalidItemCount() {
        assertThatThrownBy(() -> mockMvc.perform(get("/api/payload-preview").param("itemCount", "0")))
                .hasRootCauseInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> mockMvc.perform(get("/api/payload-preview").param("itemCount", "1001")))
                .hasRootCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNonNumericItemCountWithBadRequest() throws Exception {
        mockMvc.perform(get("/api/payload-preview").param("itemCount", "abc"))
                .andExpect(status().isBadRequest());
    }
}
