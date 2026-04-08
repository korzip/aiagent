package com.korzip.aiagent.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.korzip.aiagent.application.dto.ChatResponse;
import com.korzip.aiagent.memory.ConversationMessage;
import com.korzip.aiagent.service.AgentChatService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AgentController.class)
class AgentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AgentChatService agentChatService;

    @Test
    void shouldReturnChatResponse() throws Exception {
        when(agentChatService.chat(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new ChatResponse("demo", "hello back", 2));

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of("conversationId", "demo", "message", "hello"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value("demo"))
                .andExpect(jsonPath("$.answer").value("hello back"))
                .andExpect(jsonPath("$.storedMessages").value(2));
    }

    @Test
    void shouldValidateBlankMessage() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of("conversationId", "demo", "message", ""))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("validation_failed"));
    }

    @Test
    void shouldReturnConversationHistory() throws Exception {
        when(agentChatService.getConversation("demo"))
                .thenReturn(List.of(
                        new ConversationMessage("user", "hello", Instant.parse("2026-04-08T15:00:00Z")),
                        new ConversationMessage("assistant", "hi", Instant.parse("2026-04-08T15:00:01Z"))));

        mockMvc.perform(get("/api/chat/conversations/demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("user"))
                .andExpect(jsonPath("$[1].content").value("hi"));
    }

    @Test
    void shouldClearConversation() throws Exception {
        doNothing().when(agentChatService).clearConversation("demo");

        mockMvc.perform(delete("/api/chat/conversations/demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value("demo"))
                .andExpect(jsonPath("$.cleared").value(true));

        verify(agentChatService).clearConversation("demo");
    }
}
