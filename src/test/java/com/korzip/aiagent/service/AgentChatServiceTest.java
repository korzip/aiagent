package com.korzip.aiagent.service;

import com.korzip.aiagent.application.dto.ChatRequest;
import com.korzip.aiagent.application.dto.ChatResponse;
import com.korzip.aiagent.config.AgentProperties;
import com.korzip.aiagent.memory.ConversationMemoryStore;
import com.korzip.aiagent.tool.UtilityTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AbstractMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
class AgentChatServiceTest {

    private final ObjectProvider<ChatClient.Builder> chatClientBuilderProvider = mock(ObjectProvider.class);
    private final ChatClient.Builder chatClientBuilder = mock(ChatClient.Builder.class);
    private final ChatClient chatClient = mock(ChatClient.class);
    private final ChatClient.ChatClientRequestSpec requestSpec = mock(ChatClient.ChatClientRequestSpec.class);
    private final ChatClient.CallResponseSpec responseSpec = mock(ChatClient.CallResponseSpec.class);
    private final Environment environment = mock(Environment.class);
    private final WeatherService weatherService = mock(WeatherService.class);

    private AgentProperties agentProperties;
    private ConversationMemoryStore memoryStore;
    private AgentChatService agentChatService;

    @BeforeEach
    void setUp() {
        agentProperties = new AgentProperties();
        memoryStore = new ConversationMemoryStore(agentProperties);

        when(chatClientBuilderProvider.getIfAvailable()).thenReturn(chatClientBuilder);
        when(chatClientBuilder.defaultTools(
                org.mockito.ArgumentMatchers.<Object>any(),
                org.mockito.ArgumentMatchers.<Object>any()
        )).thenReturn(chatClientBuilder);
        when(chatClientBuilder.build()).thenReturn(chatClient);
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.messages(anyList())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(responseSpec);
        when(responseSpec.content()).thenReturn("stubbed answer");
        when(environment.getProperty("spring.ai.openai.api-key")).thenReturn("test-key");

        agentChatService = new AgentChatService(
                chatClientBuilderProvider,
                memoryStore,
                agentProperties,
                new UtilityTools(),
                weatherService,
                environment
        );
    }

    @Test
    void shouldUseDefaultConversationIdAndStoreMessages() {
        ChatResponse response = agentChatService.chat(new ChatRequest(null, "hello"));

        assertThat(response.conversationId()).isEqualTo(agentProperties.getDefaultConversationId());
        assertThat(response.answer()).isEqualTo("stubbed answer");
        assertThat(response.storedMessages()).isEqualTo(2);
        assertThat(memoryStore.getConversation(agentProperties.getDefaultConversationId()))
                .extracting(message -> message.role() + ":" + message.content())
                .containsExactly("user:hello", "assistant:stubbed answer");
    }

    @Test
    void shouldIncludeConversationHistoryAsMessages() {
        memoryStore.append("demo", "user", "first");
        memoryStore.append("demo", "assistant", "second");

        agentChatService.chat(new ChatRequest("demo", "third"));

        org.mockito.ArgumentCaptor<List<Message>> historyCaptor = org.mockito.ArgumentCaptor.forClass(List.class);
        verify(requestSpec).messages(historyCaptor.capture());

        assertThat(historyCaptor.getValue())
                .hasSize(2)
                .extracting(message -> ((AbstractMessage) message).getText())
                .containsExactly("first", "second");
    }

    @Test
    void shouldFailWhenApiKeyIsMissing() {
        when(environment.getProperty("spring.ai.openai.api-key")).thenReturn("");

        assertThatThrownBy(() -> agentChatService.chat(new ChatRequest("demo", "hello")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("OPENAI_API_KEY is not configured");
    }
}
