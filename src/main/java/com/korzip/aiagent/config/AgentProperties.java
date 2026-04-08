package com.korzip.aiagent.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "aiagent")
public class AgentProperties {

    private String systemPrompt = """
        You are the core assistant for this application.
        Be concise, accurate, and explicit about assumptions.
        Use available tools when they provide a more reliable answer.
        """;

    private int memoryWindowSize = 12;

    private String defaultConversationId = "default";

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }

    public int getMemoryWindowSize() {
        return memoryWindowSize;
    }

    public void setMemoryWindowSize(int memoryWindowSize) {
        this.memoryWindowSize = memoryWindowSize;
    }

    public String getDefaultConversationId() {
        return defaultConversationId;
    }

    public void setDefaultConversationId(String defaultConversationId) {
        this.defaultConversationId = defaultConversationId;
    }
}
