package com.im.server.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * AI 会话历史实体类
 */
@Data
@Entity
@Table(name = "t_ai_session", indexes = {
        @Index(name = "idx_user_id", columnList = "userId"),
        @Index(name = "idx_session_id", columnList = "sessionId")
})
public class AISession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 会话 ID
     */
    @Column(nullable = false, length = 64)
    private String sessionId;

    /**
     * 用户 ID
     */
    @Column(nullable = false)
    private Long userId;

    /**
     * 角色: user, assistant, system
     */
    @Column(nullable = false, length = 20)
    private String role;

    /**
     * 消息内容
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * Agent 类型: interviewer (面试官)
     */
    @Column(length = 50)
    private String agentType;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
