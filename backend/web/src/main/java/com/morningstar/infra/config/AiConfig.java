package com.morningstar.infra.config;

import com.morningstar.infra.properties.AiModelProperties;
import lombok.RequiredArgsConstructor;
import org.noear.solon.ai.chat.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class AiConfig {

    private final AiModelProperties aiModelProperties;

    @Bean
    ChatModel chatModel() {
        return ChatModel.of(aiModelProperties.getApiUrl())
                .apiKey(aiModelProperties.getApiKey())
                .model(aiModelProperties.getModelName())
                .build();
    }
}
