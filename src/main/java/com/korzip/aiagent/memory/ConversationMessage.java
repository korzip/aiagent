package com.korzip.aiagent.memory;

import java.time.Instant;

public record ConversationMessage(
        String role,
        String content,
        Instant createdAt
) {
}
