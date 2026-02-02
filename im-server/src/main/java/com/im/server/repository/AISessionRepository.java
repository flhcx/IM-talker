package com.im.server.repository;

import com.im.server.entity.AISession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AI 会话历史数据访问层
 */
@Repository
public interface AISessionRepository extends JpaRepository<AISession, Long> {

    /**
     * 根据会话 ID 查询历史记录
     */
    List<AISession> findBySessionIdOrderByCreatedAtAsc(String sessionId);

    /**
     * 根据用户 ID 和 Agent 类型查询最近会话
     */
    List<AISession> findTop10ByUserIdAndAgentTypeOrderByCreatedAtDesc(Long userId, String agentType);

    /**
     * 删除会话历史
     */
    void deleteBySessionId(String sessionId);
}
