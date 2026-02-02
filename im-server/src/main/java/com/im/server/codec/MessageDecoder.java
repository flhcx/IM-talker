package com.im.server.codec;

import com.alibaba.fastjson.JSON;
import com.im.server.protocol.ImProtocol;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;

/**
 * 消息解码器
 * 基于 LengthFieldBasedFrameDecoder 解决 TCP 拆包粘包问题
 * 
 * 协议格式：
 * +--------+--------+--------+--------+
 * | 魔数(4) | 版本(1) | 类型(1) | 长度(4) | 消息体(N)
 * +--------+--------+--------+--------+
 */
@Slf4j
public class MessageDecoder extends LengthFieldBasedFrameDecoder {

    /**
     * 协议头部长度: 魔数(4) + 版本(1) + 类型(1) + 长度(4) = 10 字节
     */
    private static final int HEADER_LENGTH = 10;

    public MessageDecoder() {
        // maxFrameLength: 最大帧长度 (1MB)
        // lengthFieldOffset: 长度字段偏移量 (魔数4 + 版本1 + 类型1 = 6)
        // lengthFieldLength: 长度字段长度 (4字节)
        // lengthAdjustment: 长度调整值 (0)
        // initialBytesToStrip: 跳过的字节数 (0，我们需要读取完整头部)
        super(1024 * 1024, 6, 4, 0, 0);
    }

    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        // 调用父类解码，处理拆包粘包
        ByteBuf frame = (ByteBuf) super.decode(ctx, in);
        if (frame == null) {
            return null;
        }

        try {
            // 读取魔数
            int magicNumber = frame.readInt();
            if (magicNumber != ImProtocol.MAGIC_NUMBER) {
                log.error("无效的魔数: 0x{}", Integer.toHexString(magicNumber));
                throw new IllegalArgumentException("Invalid magic number");
            }

            // 读取版本号
            byte version = frame.readByte();
            if (version != ImProtocol.VERSION) {
                log.warn("协议版本不匹配: expected={}, actual={}", ImProtocol.VERSION, version);
            }

            // 读取消息类型
            byte typeCode = frame.readByte();
            ImProtocol.MessageType type = ImProtocol.MessageType.fromCode(typeCode);

            // 读取消息体长度
            int bodyLength = frame.readInt();

            // 读取消息体
            byte[] bodyBytes = new byte[bodyLength];
            frame.readBytes(bodyBytes);
            String bodyJson = new String(bodyBytes, StandardCharsets.UTF_8);

            // 解析 JSON
            ImProtocol protocol = JSON.parseObject(bodyJson, ImProtocol.class);
            protocol.setType(type);

            log.debug("解码消息: type={}, length={}", type, bodyLength);
            return protocol;

        } finally {
            frame.release();
        }
    }
}
