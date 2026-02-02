package com.im.server.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 会话实体类
 */
@Data
@Entity
@Table(name = "t_conversation", indexes = {
        @Index(name = "idx_user_ids", columnList = "userId1, userId2")
})
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 会话唯一标识
     */
    @Column(nullable = false, length = 64, unique = true)
    private String conversationId;

    /**
     * 会话类型: 1-私聊, 2-群聊, 3-AI对话
     */
    @Column(nullable = false)
    private Integer type = 1;

    /**
     * 用户1 ID
     */
    @Column(nullable = false)
    private Long userId1;

    /**
     * 用户2 ID (私聊时使用)
     */
    private Long userId2;

    /**
     * 最后一条消息内容预览
     */
    @Column(length = 200)
    private String lastMessage;

    /**
     * 最后消息时间
     */
    private LocalDateTime lastMessageTime;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
