package com.korzip.aiagent.config;

import com.korzip.aiagent.service.WeatherService;
import com.korzip.aiagent.tool.UtilityTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpToolConfiguration {

    @Bean
    public ToolCallbackProvider agentToolCallbackProvider(
            UtilityTools utilityTools,
            WeatherService weatherService
    ) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(utilityTools, weatherService)
                .build();
    }
}
