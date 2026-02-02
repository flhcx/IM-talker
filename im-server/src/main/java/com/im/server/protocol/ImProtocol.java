package com.im.server.protocol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * IM 协议消息
 * 自定义协议格式：
 * +--------+--------+--------+--------+
 * | 魔数(4) | 版本(1) | 类型(1) | 长度(4) |
 * +--------+--------+--------+--------+
 * | 消息体 (JSON) |
 * +--------+--------+--------+--------+
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImProtocol {

    /**
     * 魔数，用于快速识别协议
     */
    public static final int MAGIC_NUMBER = 0x494D5350; // "IMSP"

    /**
     * 协议版本
     */
    public static final byte VERSION = 1;

    /**
     * 消息类型
     */
    private MessageType type;

    /**
     * 消息序列号（用于请求-响应匹配）
     */
    private Long sequence;

    /**
     * 发送者 ID
     */
    private Long senderId;

    /**
     * 接收者 ID
     */
    private Long receiverId;

    /**
     * 会话 ID
     */
    private String conversationId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 扩展字段（JSON格式）
     */
    private String extra;

    /**
     * 消息类型枚举
     */
    public enum MessageType {
        // 系统消息
        HEARTBEAT(0), // 心跳
        HEARTBEAT_ACK(1), // 心跳响应
        AUTH(2), // 认证请求
        AUTH_ACK(3), // 认证响应

        // 聊天消息
        CHAT_TEXT(10), // 文本消息
        CHAT_IMAGE(11), // 图片消息
        CHAT_FILE(12), // 文件消息
        CHAT_ACK(13), // 消息确认

        // AI 消息
        AI_CHAT(20), // AI 对话请求
        AI_CHAT_RESPONSE(21), // AI 对话响应
        AI_CHAT_STREAM(22), // AI 流式响应

        // 通知消息
        USER_ONLINE(30), // 用户上线
        USER_OFFLINE(31), // 用户下线

        // 错误消息
        ERROR(99); // 错误

        private final int code;

        MessageType(int code) {
            this.code = code;
        }

        public int getCode() {
            return code;
        }

        public static MessageType fromCode(int code) {
            for (MessageType type : values()) {
                if (type.code == code) {
                    return type;
                }
            }
            return ERROR;
        }
    }
}
