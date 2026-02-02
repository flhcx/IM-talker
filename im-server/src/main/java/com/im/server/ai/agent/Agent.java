package com.im.server.ai.agent;

import java.util.List;
import java.util.Map;

/**
 * AI Agent 接口
 * 基于 MCP (Model Context Protocol) 架构思路设计
 */
public interface Agent {

    /**
     * 获取 Agent 类型
     */
    String getAgentType();

    /**
     * 获取系统提示词
     */
    String getSystemPrompt();

    /**
     * 处理用户消息
     * 
     * @param userId      用户 ID
     * @param sessionId   会话 ID
     * @param userMessage 用户消息
     * @param history     历史消息
     * @return AI 响应
     */
    String process(Long userId, String sessionId, String userMessage, List<Map<String, String>> history);

    /**
     * 是否需要保持上下文
     */
    default boolean needContext() {
        return true;
    }

    /**
     * 获取最大上下文轮数
     */
    default int getMaxContextTurns() {
        return 10;
    }
}
