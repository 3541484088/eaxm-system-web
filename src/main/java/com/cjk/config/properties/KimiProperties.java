package com.cjk.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "kimi.api")
@Data
@Configuration
public class KimiProperties {

    private String model;
    private String baseUrl;
    private String apiKey;
    private Integer maxTokens;
    private Double temperature;
}