package com.morningstar.infra.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "morningstar.ai.model")
@Data
public class AiModelProperties {
    private String apiUrl;
    private String apiKey;
    private String modelName;
}
