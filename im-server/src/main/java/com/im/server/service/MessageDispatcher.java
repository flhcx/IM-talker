package com.im.server.service;

import com.alibaba.fastjson.JSON;
import com.im.server.ai.AIAgentService;
import com.im.server.entity.Message;
import com.im.server.protocol.ImProtocol;
import com.im.server.repository.MessageRepository;
import com.im.server.session.SessionManager;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 消息分发器
 * 负责将消息路由到目标用户或 AI 服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageDispatcher {

    private final SessionManager sessionManager;
    private final MessageRepository messageRepository;
    private final AIAgentService aiAgentService;

    /**
     * 分发聊天消息
     */
    public void dispatchChatMessage(ChannelHandlerContext ctx, ImProtocol msg) {
        Long senderId = msg.getSenderId();
        Long receiverId = msg.getReceiverId();
        String conversationId = msg.getConversationId();

        // 保存消息到数据库
        Message message = new Message();
        message.setConversationId(conversationId);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setType(getMessageType(msg.getType()));
        message.setContent(msg.getContent());
        messageRepository.save(message);

        // 发送消息确认
        sendAck(ctx, msg);

        // 路由消息到接收者
        if (receiverId != null) {
            Channel receiverChannel = sessionManager.getChannel(receiverId);
            if (receiverChannel != null && receiverChannel.isActive()) {
                ImProtocol deliveryMsg = ImProtocol.builder()
                        .type(msg.getType())
                        .senderId(senderId)
                        .receiverId(receiverId)
                        .conversationId(conversationId)
                        .content(msg.getContent())
                        .timestamp(System.currentTimeMillis())
                        .build();
                receiverChannel.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(deliveryMsg)));
                log.debug("消息已送达用户 {}", receiverId);
            } else {
                log.debug("用户 {} 不在线，消息将在其上线时推送", receiverId);
                // 可以在这里实现离线消息推送逻辑
            }
        }
    }

    /**
     * 分发 AI 消息
     */
    @Async
    public void dispatchAIMessage(ChannelHandlerContext ctx, ImProtocol msg) {
        Long userId = msg.getSenderId();
        String sessionId = msg.getConversationId();
        String userMessage = msg.getContent();

        log.info("处理 AI 消息: userId={}, sessionId={}", userId, sessionId);

        try {
            // 调用 AI 服务
            String aiResponse = aiAgentService.chat(userId, sessionId, userMessage);

            // 发送 AI 响应
            ImProtocol response = ImProtocol.builder()
                    .type(ImProtocol.MessageType.AI_CHAT_RESPONSE)
                    .senderId(0L) // AI 的 ID 为 0
                    .receiverId(userId)
                    .conversationId(sessionId)
                    .content(aiResponse)
                    .timestamp(System.currentTimeMillis())
                    .build();

            if (ctx.channel().isActive()) {
                ctx.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(response)));
            }

        } catch (Exception e) {
            log.error("AI 处理失败", e);
            ImProtocol errorResponse = ImProtocol.builder()
                    .type(ImProtocol.MessageType.ERROR)
                    .content("AI 服务暂时不可用，请稍后重试")
                    .timestamp(System.currentTimeMillis())
                    .build();
            ctx.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(errorResponse)));
        }
    }

    /**
     * 发送消息确认
     */
    private void sendAck(ChannelHandlerContext ctx, ImProtocol msg) {
        ImProtocol ack = ImProtocol.builder()
                .type(ImProtocol.MessageType.CHAT_ACK)
                .sequence(msg.getSequence())
                .timestamp(System.currentTimeMillis())
                .build();
        ctx.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(ack)));
    }

    /**
     * 转换消息类型
     */
    private Integer getMessageType(ImProtocol.MessageType type) {
        switch (type) {
            case CHAT_TEXT:
                return 1;
            case CHAT_IMAGE:
                return 2;
            case CHAT_FILE:
                return 3;
            case AI_CHAT:
            case AI_CHAT_RESPONSE:
                return 5;
            default:
                return 4; // 系统消息
        }
    }
}
