package com.im.server.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 消息实体类
 */
@Data
@Entity
@Table(name = "t_message", indexes = {
        @Index(name = "idx_conversation_id", columnList = "conversationId"),
        @Index(name = "idx_sender_id", columnList = "senderId"),
        @Index(name = "idx_created_at", columnList = "createdAt")
})
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 会话 ID
     */
    @Column(nullable = false, length = 64)
    private String conversationId;

    /**
     * 发送者 ID
     */
    @Column(nullable = false)
    private Long senderId;

    /**
     * 接收者 ID (私聊时使用)
     */
    private Long receiverId;

    /**
     * 消息类型: 1-文本, 2-图片, 3-文件, 4-系统消息, 5-AI消息
     */
    @Column(nullable = false)
    private Integer type = 1;

    /**
     * 消息内容
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 消息状态: 0-未读, 1-已读
     */
    @Column(nullable = false)
    private Integer status = 0;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
