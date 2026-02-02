package com.im.server.handler;

import com.im.server.session.SessionManager;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 心跳检测处理器
 * 基于 IdleStateHandler 实现心跳检测，自动剔除僵尸连接
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@RequiredArgsConstructor
public class HeartbeatHandler extends ChannelInboundHandlerAdapter {

    private final SessionManager sessionManager;

    /**
     * 读空闲计数器（多次读空闲后关闭连接）
     */
    private static final int MAX_IDLE_COUNT = 3;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;

            if (event.state() == IdleState.READER_IDLE) {
                // 读空闲：客户端长时间没有发送数据
                Long userId = sessionManager.getUserId(ctx.channel());
                Integer idleCount = ctx.channel().attr(io.netty.util.AttributeKey.<Integer>valueOf("idleCount")).get();
                idleCount = idleCount == null ? 1 : idleCount + 1;

                if (idleCount >= MAX_IDLE_COUNT) {
                    log.warn("用户 {} 连续 {} 次读空闲，关闭连接", userId, idleCount);
                    sessionManager.offline(ctx.channel());
                    ctx.close();
                } else {
                    ctx.channel().attr(io.netty.util.AttributeKey.<Integer>valueOf("idleCount")).set(idleCount);
                    log.debug("用户 {} 读空闲 {} 次", userId, idleCount);
                }

            } else if (event.state() == IdleState.WRITER_IDLE) {
                // 写空闲：服务端长时间没有向客户端发送数据
                // 可以在这里发送心跳包
                log.debug("写空闲，可发送心跳");

            } else if (event.state() == IdleState.ALL_IDLE) {
                // 读写都空闲
                log.debug("读写都空闲");
            }
        } else {
            super.userEventTriggered(ctx, evt);
        }
    }

    /**
     * 重置空闲计数器（收到消息时调用）
     */
    public void resetIdleCount(ChannelHandlerContext ctx) {
        ctx.channel().attr(io.netty.util.AttributeKey.<Integer>valueOf("idleCount")).set(0);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        Long userId = sessionManager.getUserId(ctx.channel());
        log.error("用户 {} 连接异常: {}", userId, cause.getMessage());
        sessionManager.offline(ctx.channel());
        ctx.close();
    }
}
