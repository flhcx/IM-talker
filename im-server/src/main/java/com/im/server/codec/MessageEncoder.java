package com.im.server.codec;

import com.alibaba.fastjson.JSON;
import com.im.server.protocol.ImProtocol;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;

/**
 * 消息编码器
 * 将 ImProtocol 对象编码为字节流
 */
@Slf4j
public class MessageEncoder extends MessageToByteEncoder<ImProtocol> {

    @Override
    protected void encode(ChannelHandlerContext ctx, ImProtocol msg, ByteBuf out) throws Exception {
        // 将消息体转换为 JSON 字节数组
        byte[] bodyBytes = JSON.toJSONString(msg).getBytes(StandardCharsets.UTF_8);

        // 写入魔数 (4字节)
        out.writeInt(ImProtocol.MAGIC_NUMBER);

        // 写入版本号 (1字节)
        out.writeByte(ImProtocol.VERSION);

        // 写入消息类型 (1字节)
        out.writeByte(msg.getType().getCode());

        // 写入消息体长度 (4字节)
        out.writeInt(bodyBytes.length);

        // 写入消息体
        out.writeBytes(bodyBytes);

        log.debug("编码消息: type={}, length={}", msg.getType(), bodyBytes.length);
    }
}
