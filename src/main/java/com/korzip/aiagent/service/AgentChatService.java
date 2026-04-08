package com.korzip.aiagent.service;

import com.korzip.aiagent.application.dto.ChatRequest;
import com.korzip.aiagent.application.dto.ChatResponse;
import com.korzip.aiagent.config.AgentProperties;
import com.korzip.aiagent.memory.ConversationMemoryStore;
import com.korzip.aiagent.memory.ConversationMessage;
import com.korzip.aiagent.tool.UtilityTools;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AgentChatService {

    private final ChatClient chatClient;
    private final ConversationMemoryStore memoryStore;
    private final AgentProperties agentProperties;
    private final Environment environment;

    public AgentChatService(
            ObjectProvider<ChatClient.Builder> chatClientBuilderProvider,
            ConversationMemoryStore memoryStore,
            AgentProperties agentProperties,
            UtilityTools utilityTools,
            WeatherService weatherService,
            Environment environment
    ) {
        ChatClient.Builder chatClientBuilder = chatClientBuilderProvider.getIfAvailable();
        this.chatClient = chatClientBuilder == null ? null : chatClientBuilder
                .defaultTools(utilityTools, weatherService)
                .build();
        this.memoryStore = memoryStore;
        this.agentProperties = agentProperties;
        this.environment = environment;
    }

    public ChatResponse chat(ChatRequest request) {
        ensureConfigured();

        String conversationId = resolveConversationId(request.conversationId());
        List<Message> historyMessages = buildHistoryMessages(conversationId);

        ChatClient.ChatClientRequestSpec prompt = chatClient
                .prompt()
                .system(agentProperties.getSystemPrompt());

        if (!historyMessages.isEmpty()) {
            prompt = prompt.messages(historyMessages);
        }

        String answer = prompt
                .user(request.message())
                .call()
                .content();

        memoryStore.append(conversationId, "user", request.message());
        memoryStore.append(conversationId, "assistant", answer);

        return new ChatResponse(conversationId, answer, memoryStore.size(conversationId));
    }

    public List<ConversationMessage> getConversation(String conversationId) {
        return memoryStore.getConversation(resolveConversationId(conversationId));
    }

    public void clearConversation(String conversationId) {
        memoryStore.clear(resolveConversationId(conversationId));
    }

    private void ensureConfigured() {
        if (chatClient == null) {
            throw new IllegalStateException(
                    "Spring AI ChatClient is not available. Reload the Gradle project with JDK 22 and a valid OPENAI_API_KEY."
            );
        }

        String apiKey = environment.getProperty("spring.ai.openai.api-key");
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException(
                    "OPENAI_API_KEY is not configured. Set the environment variable and run the app with Gradle on JDK 22."
            );
        }
    }

    private String resolveConversationId(String requestedConversationId) {
        if (StringUtils.hasText(requestedConversationId)) {
            return requestedConversationId;
        }
        return agentProperties.getDefaultConversationId();
    }

    private List<Message> buildHistoryMessages(String conversationId) {
        List<ConversationMessage> history = memoryStore.getConversation(conversationId);
        if (history.isEmpty()) {
            return List.of();
        }

        return history.stream()
                .map(this::toChatMessage)
                .toList();
    }

    private Message toChatMessage(ConversationMessage message) {
        return switch (message.role()) {
            case "assistant" -> new AssistantMessage(message.content());
            case "user" -> new UserMessage(message.content());
            default -> new UserMessage(message.content());
        };
    }
}
