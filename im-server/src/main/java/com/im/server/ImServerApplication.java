package com.im.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * IM 服务器应用程序入口
 * 基于 Spring Boot + Netty 的高并发即时通讯系统
 */
@SpringBootApplication
@EnableAsync
public class ImServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImServerApplication.class, args);
    }
}
