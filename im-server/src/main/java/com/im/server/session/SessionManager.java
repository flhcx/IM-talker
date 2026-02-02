package com.im.server.session;

import com.alibaba.fastjson.JSON;
import io.netty.channel.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 会话管理器
 * 结合本地 ChannelHolder 和 Redis 进行分布式会话管理
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SessionManager {

    private final ChannelHolder channelHolder;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Redis 键前缀
     */
    private static final String SESSION_PREFIX = "im:session:";
    private static final String ONLINE_PREFIX = "im:online:";

    /**
     * 会话过期时间（秒）
     */
    private static final long SESSION_EXPIRE = 3600;

    /**
     * 用户上线
     */
    public void online(Long userId, Channel channel, String token) {
        // 本地绑定
        channelHolder.bind(userId, channel);

        // Redis 存储会话信息
        Map<String, Object> sessionInfo = new HashMap<>();
        sessionInfo.put("userId", userId);
        sessionInfo.put("token", token);
        sessionInfo.put("loginTime", System.currentTimeMillis());
        sessionInfo.put("serverNode", getServerNode());

        String sessionKey = SESSION_PREFIX + userId;
        redisTemplate.opsForHash().putAll(sessionKey, sessionInfo);
        redisTemplate.expire(sessionKey, SESSION_EXPIRE, TimeUnit.SECONDS);

        // 设置在线状态
        String onlineKey = ONLINE_PREFIX + userId;
        redisTemplate.opsForValue().set(onlineKey, "1", SESSION_EXPIRE, TimeUnit.SECONDS);

        log.info("用户 {} 上线成功", userId);
    }

    /**
     * 用户下线
     */
    public void offline(Channel channel) {
        Long userId = channelHolder.getUserId(channel);
        if (userId != null) {
            offline(userId);
        }
        channelHolder.unbind(channel);
    }

    /**
     * 用户下线
     */
    public void offline(Long userId) {
        // 本地解绑
        Channel channel = channelHolder.getChannel(userId);
        if (channel != null) {
            channelHolder.unbind(channel);
        }

        // 清除 Redis 会话
        redisTemplate.delete(SESSION_PREFIX + userId);
        redisTemplate.delete(ONLINE_PREFIX + userId);

        log.info("用户 {} 下线", userId);
    }

    /**
     * 刷新会话
     */
    public void refreshSession(Long userId) {
        String sessionKey = SESSION_PREFIX + userId;
        String onlineKey = ONLINE_PREFIX + userId;
        redisTemplate.expire(sessionKey, SESSION_EXPIRE, TimeUnit.SECONDS);
        redisTemplate.expire(onlineKey, SESSION_EXPIRE, TimeUnit.SECONDS);
    }

    /**
     * 检查用户是否在线（本地）
     */
    public boolean isOnlineLocal(Long userId) {
        return channelHolder.isOnline(userId);
    }

    /**
     * 检查用户是否在线（分布式）
     */
    public boolean isOnline(Long userId) {
        String onlineKey = ONLINE_PREFIX + userId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(onlineKey));
    }

    /**
     * 获取用户 Channel
     */
    public Channel getChannel(Long userId) {
        return channelHolder.getChannel(userId);
    }

    /**
     * 获取用户 ID
     */
    public Long getUserId(Channel channel) {
        return channelHolder.getUserId(channel);
    }

    /**
     * 获取在线用户数（本地）
     */
    public int getOnlineCount() {
        return channelHolder.getOnlineCount();
    }

    /**
     * 获取会话信息
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getSessionInfo(Long userId) {
        String sessionKey = SESSION_PREFIX + userId;
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(sessionKey);
        Map<String, Object> result = new HashMap<>();
        entries.forEach((k, v) -> result.put(k.toString(), v));
        return result;
    }

    /**
     * 获取当前服务器节点标识
     */
    private String getServerNode() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }
}
