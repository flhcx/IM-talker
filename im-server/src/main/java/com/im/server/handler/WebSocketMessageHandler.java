package com.im.server.handler;

import com.alibaba.fastjson.JSON;
import com.im.server.protocol.ImProtocol;
import com.im.server.service.MessageDispatcher;
import com.im.server.session.SessionManager;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * WebSocket 消息处理器
 * 处理所有 WebSocket 消息
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@RequiredArgsConstructor
public class WebSocketMessageHandler extends SimpleChannelInboundHandler<ImProtocol> {

    private final SessionManager sessionManager;
    private final MessageDispatcher messageDispatcher;
    private final HeartbeatHandler heartbeatHandler;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ImProtocol msg) throws Exception {
        // 重置心跳计数
        heartbeatHandler.resetIdleCount(ctx);

        log.debug("收到消息: type={}, from={}", msg.getType(), msg.getSenderId());

        // 根据消息类型分发处理
        switch (msg.getType()) {
            case HEARTBEAT:
                handleHeartbeat(ctx, msg);
                break;
            case AUTH:
                handleAuth(ctx, msg);
                break;
            case CHAT_TEXT:
            case CHAT_IMAGE:
            case CHAT_FILE:
                messageDispatcher.dispatchChatMessage(ctx, msg);
                break;
            case AI_CHAT:
                messageDispatcher.dispatchAIMessage(ctx, msg);
                break;
            default:
                log.warn("未知消息类型: {}", msg.getType());
        }
    }

    /**
     * 处理心跳消息
     */
    private void handleHeartbeat(ChannelHandlerContext ctx, ImProtocol msg) {
        Long userId = sessionManager.getUserId(ctx.channel());
        if (userId != null) {
            sessionManager.refreshSession(userId);
        }

        // 发送心跳响应
        ImProtocol response = ImProtocol.builder()
                .type(ImProtocol.MessageType.HEARTBEAT_ACK)
                .timestamp(System.currentTimeMillis())
                .build();
        ctx.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(response)));
    }

    /**
     * 处理认证消息
     */
    private void handleAuth(ChannelHandlerContext ctx, ImProtocol msg) {
        // 简化的认证逻辑，实际应验证 token
        Long userId = msg.getSenderId();
        String token = msg.getExtra();

        if (userId != null && userId > 0) {
            sessionManager.online(userId, ctx.channel(), token);

            // 发送认证成功响应
            ImProtocol response = ImProtocol.builder()
                    .type(ImProtocol.MessageType.AUTH_ACK)
                    .content("认证成功")
                    .timestamp(System.currentTimeMillis())
                    .build();
            ctx.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(response)));
            log.info("用户 {} 认证成功", userId);
        } else {
            // 发送认证失败响应
            ImProtocol response = ImProtocol.builder()
                    .type(ImProtocol.MessageType.ERROR)
                    .content("认证失败：无效的用户ID")
                    .timestamp(System.currentTimeMillis())
                    .build();
            ctx.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(response)));
            ctx.close();
        }
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        log.info("新连接建立: {}", ctx.channel().remoteAddress());
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        Long userId = sessionManager.getUserId(ctx.channel());
        log.info("连接断开: userId={}, address={}", userId, ctx.channel().remoteAddress());
        sessionManager.offline(ctx.channel());
        super.channelInactive(ctx);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("连接异常: {}", cause.getMessage(), cause);
        sessionManager.offline(ctx.channel());
        ctx.close();
    }
}
