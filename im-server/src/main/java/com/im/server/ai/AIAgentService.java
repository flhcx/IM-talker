package com.im.server.ai;

import com.im.server.ai.agent.Agent;
import com.im.server.ai.agent.InterviewerAgent;
import com.im.server.entity.AISession;
import com.im.server.repository.AISessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * AI Agent 服务
 * 管理 Agent 调用和会话历史
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIAgentService {

    private final InterviewerAgent interviewerAgent;
    private final AISessionRepository aiSessionRepository;

    /**
     * 默认 Agent 类型
     */
    private static final String DEFAULT_AGENT = "interviewer";

    /**
     * 响应延迟 SLA (毫秒)
     */
    private static final long RESPONSE_SLA_MS = 500;

    /**
     * 同步聊天
     */
    public String chat(Long userId, String sessionId, String userMessage) {
        return chat(userId, sessionId, userMessage, DEFAULT_AGENT);
    }

    /**
     * 同步聊天（指定 Agent）
     */
    public String chat(Long userId, String sessionId, String userMessage, String agentType) {
        long startTime = System.currentTimeMillis();

        // 获取 Agent
        Agent agent = getAgent(agentType);

        // 获取历史消息
        List<Map<String, String>> history = getHistory(sessionId);

        // 处理消息
        String response = agent.process(userId, sessionId, userMessage, history);

        // 保存会话历史
        saveHistory(sessionId, userId, "user", userMessage, agentType);
        saveHistory(sessionId, userId, "assistant", response, agentType);

        long elapsed = System.currentTimeMillis() - startTime;
        log.info("AI 响应完成: elapsed={}ms, sla={}ms, {}",
                elapsed, RESPONSE_SLA_MS, elapsed <= RESPONSE_SLA_MS ? "达标" : "超时");

        return response;
    }

    /**
     * 异步聊天
     */
    @Async
    public CompletableFuture<String> chatAsync(Long userId, String sessionId, String userMessage) {
        return CompletableFuture.completedFuture(chat(userId, sessionId, userMessage));
    }

    /**
     * 获取 Agent
     */
    private Agent getAgent(String agentType) {
        // 目前只有面试官 Agent，后续可扩展
        if ("interviewer".equals(agentType)) {
            return interviewerAgent;
        }
        return interviewerAgent; // 默认
    }

    /**
     * 获取会话历史
     */
    private List<Map<String, String>> getHistory(String sessionId) {
        List<AISession> sessions = aiSessionRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
        List<Map<String, String>> history = new ArrayList<>();

        for (AISession session : sessions) {
            Map<String, String> msg = new HashMap<>();
            msg.put("role", session.getRole());
            msg.put("content", session.getContent());
            history.add(msg);
        }

        return history;
    }

    /**
     * 保存会话历史
     */
    private void saveHistory(String sessionId, Long userId, String role, String content, String agentType) {
        AISession session = new AISession();
        session.setSessionId(sessionId);
        session.setUserId(userId);
        session.setRole(role);
        session.setContent(content);
        session.setAgentType(agentType);
        aiSessionRepository.save(session);
    }

    /**
     * 清除会话历史
     */
    public void clearHistory(String sessionId) {
        aiSessionRepository.deleteBySessionId(sessionId);
        log.info("已清除会话历史: {}", sessionId);
    }

    /**
     * 创建新会话
     */
    public String createSession(Long userId, String agentType) {
        String sessionId = "ai_" + userId + "_" + System.currentTimeMillis();
        log.info("创建新 AI 会话: sessionId={}, userId={}, agent={}", sessionId, userId, agentType);
        return sessionId;
    }
}
