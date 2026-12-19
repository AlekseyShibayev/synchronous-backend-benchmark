package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.controller;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.entity.Message;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message.MessageService;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.repository.MessageRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = MessageController.class)
@org.springframework.context.annotation.Import(MessageService.class)
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MessageRepository repository;

    @Test
    void returnsEchoResponseForValidMessage() throws Exception {
        when(repository.save(any(Message.class)))
                .thenReturn(new Message()
                        .setExternalId("run-1")
                        .setText("hello")
                        .setItemsJson("[]")
                        .setProcessedAt(Instant.parse("2026-12-19T10:15:30Z")));

        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"externalId":"run-1","text":"hello","items":[
                                  {"key":"item-1","value":"value-1"},
                                  {"key":"item-2","value":"value-2"}
                                ]}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.externalId").value("run-1"))
                .andExpect(jsonPath("$.text").value("hello"))
                .andExpect(jsonPath("$.processedAt").value("2026-12-19T10:15:30Z"));

        verify(repository).save(any(Message.class));
    }

    @Test
    void rejectsInvalidMessageInService() {
        assertInvalid("""
                {"externalId":"run-1","text":" ","items":[{"key":"item-1","value":"value-1"}]}
                """);
        assertInvalid("""
                {"externalId":"run-1","text":"hello","items":[]}
                """);
        assertInvalid("""
                {"externalId":"run-1","text":"hello","items":[{"key":" ","value":"value-1"}]}
                """);
        assertInvalid("""
                {"externalId":" ","text":"hello","items":[{"key":"item-1","value":"value-1"}]}
                """);
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsMalformedJsonWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(repository);
    }

    private void assertInvalid(String json) {
        assertThatThrownBy(() -> mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)))
                .hasRootCauseInstanceOf(IllegalArgumentException.class);
    }
}
