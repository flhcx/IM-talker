package com.im.server.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Netty WebSocket 配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "netty.websocket")
public class NettyProperties {

    /**
     * WebSocket 端口
     */
    private int port = 9000;

    /**
     * WebSocket 路径
     */
    private String path = "/ws";

    /**
     * Boss 线程数
     */
    private int bossThreads = 1;

    /**
     * Worker 线程数
     */
    private int workerThreads = 0;

    /**
     * SO_BACKLOG 参数
     */
    private int soBacklog = 1024;

    /**
     * 心跳配置
     */
    private HeartBeat heartBeat = new HeartBeat();

    @Data
    public static class HeartBeat {
        /**
         * 读空闲超时时间（秒）
         */
        private int readerIdleTime = 60;

        /**
         * 写空闲超时时间（秒）
         */
        private int writerIdleTime = 30;

        /**
         * 读写空闲超时时间（秒）
         */
        private int allIdleTime = 0;
    }
}
