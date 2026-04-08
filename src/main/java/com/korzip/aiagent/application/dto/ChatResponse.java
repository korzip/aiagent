package com.korzip.aiagent.application.dto;

public record ChatResponse(
        String conversationId,
        String answer,
        int storedMessages
) {
}
