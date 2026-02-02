package com.im.server.netty;

import com.im.server.codec.WebSocketMessageDecoder;
import com.im.server.config.NettyProperties;
import com.im.server.handler.HeartbeatHandler;
import com.im.server.handler.WebSocketMessageHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.stream.ChunkedWriteHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * WebSocket Channel 初始化器
 * 配置 ChannelPipeline 处理器链
 */
@Component
@RequiredArgsConstructor
public class WebSocketChannelInitializer extends ChannelInitializer<SocketChannel> {

    private final NettyProperties nettyProperties;
    private final HeartbeatHandler heartbeatHandler;
    private final WebSocketMessageHandler webSocketMessageHandler;

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();

        // HTTP 编解码器
        pipeline.addLast("httpCodec", new HttpServerCodec());

        // HTTP 消息聚合器（处理分块传输）
        pipeline.addLast("httpAggregator", new HttpObjectAggregator(65536));

        // 支持大文件写入
        pipeline.addLast("chunkedWriter", new ChunkedWriteHandler());

        // 心跳检测处理器
        NettyProperties.HeartBeat heartBeat = nettyProperties.getHeartBeat();
        pipeline.addLast("idleStateHandler", new IdleStateHandler(
                heartBeat.getReaderIdleTime(),
                heartBeat.getWriterIdleTime(),
                heartBeat.getAllIdleTime(),
                TimeUnit.SECONDS));
        pipeline.addLast("heartbeatHandler", heartbeatHandler);

        // WebSocket 协议处理器
        pipeline.addLast("webSocketProtocol", new WebSocketServerProtocolHandler(
                nettyProperties.getPath(),
                null,
                true,
                65536,
                false,
                true));

        // WebSocket 消息解码器
        pipeline.addLast("webSocketDecoder", new WebSocketMessageDecoder());

        // 业务消息处理器
        pipeline.addLast("messageHandler", webSocketMessageHandler);
    }
}
