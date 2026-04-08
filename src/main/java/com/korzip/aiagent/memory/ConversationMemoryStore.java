package com.korzip.aiagent.memory;

import com.korzip.aiagent.config.AgentProperties;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Component;

@Component
public class ConversationMemoryStore {

    private final ConcurrentMap<String, Deque<ConversationMessage>> conversations = new ConcurrentHashMap<>();
    private final AgentProperties agentProperties;

    public ConversationMemoryStore(AgentProperties agentProperties) {
        this.agentProperties = agentProperties;
    }

    public List<ConversationMessage> getConversation(String conversationId) {
        Deque<ConversationMessage> messages = conversations.get(conversationId);
        if (messages == null) {
            return List.of();
        }

        synchronized (messages) {
            return List.copyOf(messages);
        }
    }

    public void append(String conversationId, String role, String content) {
        Deque<ConversationMessage> messages = conversations.computeIfAbsent(conversationId, key -> new ArrayDeque<>());
        synchronized (messages) {
            messages.addLast(new ConversationMessage(role, content, Instant.now()));
            trim(messages);
        }
    }

    public void clear(String conversationId) {
        conversations.remove(conversationId);
    }

    public int size(String conversationId) {
        Deque<ConversationMessage> messages = conversations.get(conversationId);
        if (messages == null) {
            return 0;
        }

        synchronized (messages) {
            return messages.size();
        }
    }

    private void trim(Deque<ConversationMessage> messages) {
        int maxMessages = Math.max(2, agentProperties.getMemoryWindowSize() * 2);
        while (messages.size() > maxMessages) {
            messages.removeFirst();
        }
    }
}
