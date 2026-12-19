package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.message;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageItem;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = MessageController.class)
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MessageService messageService;

    @Test
    void returnsEchoResponseForValidMessage() throws Exception {
        Instant processedAt = Instant.parse("2026-12-19T10:15:30Z");
        List<MessageItem> items = List.of(
                new MessageItem("item-1", "value-1"),
                new MessageItem("item-2", "value-2"));
        when(messageService.process("run-1", "hello", items))
                .thenReturn(new Message("run-1", "hello", "[]", processedAt));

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

        verify(messageService).process("run-1", "hello", items);
    }

    @Test
    void rejectsBlankTextWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"externalId":"run-1","text":" ","items":[{"key":"item-1","value":"value-1"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("text")));

        verify(messageService, never()).process(anyString(), anyString(), anyList());
    }

    @Test
    void rejectsMissingTextWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"externalId":"run-1","items":[{"key":"item-1","value":"value-1"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("text")));

        verify(messageService, never()).process(anyString(), anyString(), anyList());
    }

    @Test
    void rejectsMissingItemsWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"externalId":"run-1","text":"hello"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("items")));

        verifyNoInteractions(messageService);
    }

    @Test
    void rejectsEmptyItemsWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"externalId":"run-1","text":"hello","items":[]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("items")));

        verifyNoInteractions(messageService);
    }

    @Test
    void rejectsBlankItemFieldWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"externalId":"run-1","text":"hello","items":[{"key":" ","value":"value-1"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("items")));

        verifyNoInteractions(messageService);
    }

    @Test
    void rejectsBlankExternalIdWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"externalId":" ","text":"hello","items":[{"key":"item-1","value":"value-1"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("externalId")));

        verifyNoInteractions(messageService);
    }

    @Test
    void rejectsMalformedJsonWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Некорректный JSON")));

        verifyNoInteractions(messageService);
    }
}
