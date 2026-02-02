package com.im.server.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI LLM 配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "ai.llm")
public class AIProperties {

    /**
     * LLM 提供商: openai, qwen, deepseek
     */
    private String provider = "qwen";

    /**
     * API 密钥
     */
    private String apiKey;

    /**
     * API 基础 URL
     */
    private String baseUrl;

    /**
     * 模型名称
     */
    private String model = "qwen-plus";

    /**
     * 超时时间（毫秒）
     */
    private int timeout = 30000;

    /**
     * 最大 Token 数
     */
    private int maxTokens = 2048;
}
