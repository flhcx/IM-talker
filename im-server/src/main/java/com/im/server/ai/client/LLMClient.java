package com.im.server.ai.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.im.server.config.AIProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * LLM 客户端
 * 支持多种大模型 API (OpenAI 兼容格式)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LLMClient {

    private final AIProperties aiProperties;

    private OkHttpClient httpClient;

    @PostConstruct
    public void init() {
        httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(aiProperties.getTimeout(), TimeUnit.MILLISECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
    }

    /**
     * 同步调用 LLM
     */
    public String chat(List<Map<String, String>> messages) {
        String url = aiProperties.getBaseUrl() + "/chat/completions";

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", aiProperties.getModel());
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", aiProperties.getMaxTokens());
        requestBody.put("temperature", 0.7);

        Request request = new Request.Builder()
                .url(url)
                .header("Authorization", "Bearer " + aiProperties.getApiKey())
                .header("Content-Type", "application/json")
                .post(RequestBody.create(requestBody.toJSONString(), MediaType.parse("application/json")))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                log.error("LLM API 调用失败: code={}, body={}", response.code(), response.body().string());
                throw new RuntimeException("LLM API 调用失败: " + response.code());
            }

            String responseBody = response.body().string();
            JSONObject jsonResponse = JSON.parseObject(responseBody);
            JSONArray choices = jsonResponse.getJSONArray("choices");

            if (choices != null && !choices.isEmpty()) {
                JSONObject firstChoice = choices.getJSONObject(0);
                JSONObject message = firstChoice.getJSONObject("message");
                return message.getString("content");
            }

            return "抱歉，我暂时无法回答这个问题。";

        } catch (IOException e) {
            log.error("LLM API 调用异常", e);
            throw new RuntimeException("LLM 服务暂时不可用", e);
        }
    }

    /**
     * 异步调用 LLM
     */
    public CompletableFuture<String> chatAsync(List<Map<String, String>> messages) {
        return CompletableFuture.supplyAsync(() -> chat(messages));
    }

    /**
     * 带超时控制的异步调用
     */
    public CompletableFuture<String> chatWithTimeout(List<Map<String, String>> messages, long timeoutMs) {
        CompletableFuture<String> future = chatAsync(messages);

        return future.orTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                .exceptionally(e -> {
                    log.error("LLM 调用超时或失败", e);
                    return "抱歉，响应超时，请稍后再试。";
                });
    }
}
