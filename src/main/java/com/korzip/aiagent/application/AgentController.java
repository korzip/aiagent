package com.korzip.aiagent.application;

import com.korzip.aiagent.application.dto.ChatRequest;
import com.korzip.aiagent.application.dto.ChatResponse;
import com.korzip.aiagent.application.dto.ClearConversationResponse;
import com.korzip.aiagent.memory.ConversationMessage;
import com.korzip.aiagent.service.AgentChatService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class AgentController {

    private final AgentChatService agentChatService;

    public AgentController(AgentChatService agentChatService) {
        this.agentChatService = agentChatService;
    }

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return agentChatService.chat(request);
    }

    @GetMapping("/conversations/{conversationId}")
    public List<ConversationMessage> conversation(@PathVariable String conversationId) {
        return agentChatService.getConversation(conversationId);
    }

    @DeleteMapping("/conversations/{conversationId}")
    public ClearConversationResponse clear(@PathVariable String conversationId) {
        agentChatService.clearConversation(conversationId);
        return new ClearConversationResponse(conversationId, true);
    }
}
