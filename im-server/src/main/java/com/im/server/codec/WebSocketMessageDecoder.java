package com.im.server.codec;

import com.alibaba.fastjson.JSON;
import com.im.server.protocol.ImProtocol;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * WebSocket 文本帧解码器
 * 将 TextWebSocketFrame 解码为 ImProtocol
 */
@Slf4j
public class WebSocketMessageDecoder extends MessageToMessageDecoder<TextWebSocketFrame> {

    @Override
    protected void decode(ChannelHandlerContext ctx, TextWebSocketFrame frame, List<Object> out) throws Exception {
        String text = frame.text();
        log.debug("收到 WebSocket 消息: {}", text);

        try {
            ImProtocol protocol = JSON.parseObject(text, ImProtocol.class);
            if (protocol.getTimestamp() == null) {
                protocol.setTimestamp(System.currentTimeMillis());
            }
            out.add(protocol);
        } catch (Exception e) {
            log.error("解析消息失败: {}", text, e);
            // 发送错误响应
            ImProtocol errorMsg = ImProtocol.builder()
                    .type(ImProtocol.MessageType.ERROR)
                    .content("消息格式错误")
                    .timestamp(System.currentTimeMillis())
                    .build();
            ctx.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(errorMsg)));
        }
    }
}
