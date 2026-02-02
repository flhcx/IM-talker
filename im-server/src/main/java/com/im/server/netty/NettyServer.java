package com.im.server.netty;

import com.im.server.config.NettyProperties;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;

/**
 * Netty WebSocket 服务器
 * 基于 Reactor 模型的高并发服务器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NettyServer implements CommandLineRunner {

    private final NettyProperties nettyProperties;
    private final WebSocketChannelInitializer channelInitializer;

    /**
     * Boss 线程组，负责接收连接
     */
    private EventLoopGroup bossGroup;

    /**
     * Worker 线程组，负责处理 I/O
     */
    private EventLoopGroup workerGroup;

    /**
     * 服务器 Channel
     */
    private Channel serverChannel;

    @Override
    public void run(String... args) throws Exception {
        start();
    }

    /**
     * 启动服务器
     */
    public void start() {
        // 创建线程组
        int bossThreads = nettyProperties.getBossThreads();
        int workerThreads = nettyProperties.getWorkerThreads();

        bossGroup = new NioEventLoopGroup(bossThreads);
        workerGroup = new NioEventLoopGroup(workerThreads);

        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    // 使用 NIO 通道
                    .channel(NioServerSocketChannel.class)
                    // 配置 TCP 参数
                    .option(ChannelOption.SO_BACKLOG, nettyProperties.getSoBacklog())
                    .option(ChannelOption.SO_REUSEADDR, true)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    // 设置处理器
                    .childHandler(channelInitializer);

            // 绑定端口并启动
            ChannelFuture future = bootstrap.bind(nettyProperties.getPort()).sync();
            serverChannel = future.channel();

            log.info("========================================");
            log.info(" Netty WebSocket 服务器启动成功");
            log.info(" 端口: {}", nettyProperties.getPort());
            log.info(" 路径: {}", nettyProperties.getPath());
            log.info(" Boss 线程: {}", bossThreads);
            log.info(" Worker 线程: {}", workerThreads == 0 ? "默认" : workerThreads);
            log.info("========================================");

            // 等待服务器关闭（非阻塞方式）
            future.channel().closeFuture().addListener(f -> {
                log.info("Netty 服务器已关闭");
            });

        } catch (Exception e) {
            log.error("Netty 服务器启动失败", e);
            shutdown();
        }
    }

    /**
     * 关闭服务器
     */
    @PreDestroy
    public void shutdown() {
        log.info("正在关闭 Netty 服务器...");

        if (serverChannel != null) {
            serverChannel.close();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }

        log.info("Netty 服务器已关闭");
    }
}
