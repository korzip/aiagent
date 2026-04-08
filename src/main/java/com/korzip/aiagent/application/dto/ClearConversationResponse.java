package com.korzip.aiagent.application.dto;

public record ClearConversationResponse(
        String conversationId,
        boolean cleared
) {
}
