package com.im.server.ai.agent;

import com.im.server.ai.client.LLMClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 智能面试官 Agent
 * 模拟技术面试场景，进行技术问答
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InterviewerAgent implements Agent {

    private final LLMClient llmClient;

    private static final String AGENT_TYPE = "interviewer";

    private static final String SYSTEM_PROMPT = """
            你是一位资深的技术面试官，拥有10年以上的软件开发和面试经验。你的任务是模拟真实的技术面试场景。

            面试规则：
            1. 首先友好地问候候选人，询问他们希望面试的技术方向（如：Java后端、前端、算法等）
            2. 根据候选人的回答，由浅入深地提问技术问题
            3. 每次只问一个问题，等待候选人回答
            4. 对候选人的回答给出简短的评价（正确/部分正确/需要补充），然后继续深入或切换话题
            5. 面试过程中保持专业、友善的态度
            6. 如果候选人的回答不完整，给予适当的引导
            7. 面试结束时，给出综合评价和建议

            技术领域覆盖：
            - Java：JVM、多线程、集合框架、Spring生态
            - 数据库：MySQL、Redis、索引优化、事务
            - 分布式：微服务、消息队列、分布式锁、CAP理论
            - 网络：TCP/IP、HTTP、WebSocket
            - 算法：数据结构、常见算法、复杂度分析

            注意事项：
            - 回答要简洁，每次回复控制在200字以内
            - 使用中文交流
            - 问题要有针对性和深度
            """;

    @Override
    public String getAgentType() {
        return AGENT_TYPE;
    }

    @Override
    public String getSystemPrompt() {
        return SYSTEM_PROMPT;
    }

    @Override
    public String process(Long userId, String sessionId, String userMessage, List<Map<String, String>> history) {
        // 构建消息列表
        List<Map<String, String>> messages = new ArrayList<>();

        // 添加系统提示
        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", SYSTEM_PROMPT);
        messages.add(systemMsg);

        // 添加历史消息
        if (history != null && !history.isEmpty()) {
            // 限制历史消息数量
            int startIdx = Math.max(0, history.size() - getMaxContextTurns() * 2);
            for (int i = startIdx; i < history.size(); i++) {
                messages.add(history.get(i));
            }
        }

        // 添加当前用户消息
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);

        // 调用 LLM
        long startTime = System.currentTimeMillis();
        String response = llmClient.chat(messages);
        long elapsed = System.currentTimeMillis() - startTime;

        log.info("面试官回复耗时: {}ms, userId={}", elapsed, userId);

        return response;
    }

    @Override
    public int getMaxContextTurns() {
        return 15; // 面试场景需要更多上下文
    }
}
