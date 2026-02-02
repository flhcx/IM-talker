package com.im.server.controller;

import com.im.server.ai.AIAgentService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * AI 控制器
 * 提供 AI 相关的 REST API
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AIController {

    private final AIAgentService aiAgentService;

    /**
     * 创建 AI 会话
     */
    @PostMapping("/session")
    public ResponseEntity<Map<String, Object>> createSession(@RequestBody CreateSessionRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String sessionId = aiAgentService.createSession(
                    request.getUserId(),
                    request.getAgentType() != null ? request.getAgentType() : "interviewer");
            result.put("success", true);
            result.put("sessionId", sessionId);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    /**
     * AI 聊天（HTTP 方式，用于测试）
     */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody ChatRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            long startTime = System.currentTimeMillis();
            String response = aiAgentService.chat(
                    request.getUserId(),
                    request.getSessionId(),
                    request.getMessage());
            long elapsed = System.currentTimeMillis() - startTime;

            result.put("success", true);
            result.put("response", response);
            result.put("elapsed", elapsed);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    /**
     * 清除会话历史
     */
    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> clearSession(@PathVariable String sessionId) {
        Map<String, Object> result = new HashMap<>();
        try {
            aiAgentService.clearHistory(sessionId);
            result.put("success", true);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    @Data
    public static class CreateSessionRequest {
        private Long userId;
        private String agentType;
    }

    @Data
    public static class ChatRequest {
        private Long userId;
        private String sessionId;
        private String message;
    }
}
