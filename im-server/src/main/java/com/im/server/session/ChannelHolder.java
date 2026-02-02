package com.im.server.session;

import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Channel 持有者
 * 管理 userId 与 Channel 的双向映射
 */
@Slf4j
@Component
public class ChannelHolder {

    /**
     * userId -> Channel 映射
     */
    private final Map<Long, Channel> userChannelMap = new ConcurrentHashMap<>();

    /**
     * Channel -> userId 映射
     */
    private final Map<Channel, Long> channelUserMap = new ConcurrentHashMap<>();

    /**
     * 绑定用户和 Channel
     */
    public void bind(Long userId, Channel channel) {
        // 先移除旧的绑定
        Channel oldChannel = userChannelMap.get(userId);
        if (oldChannel != null && oldChannel != channel) {
            channelUserMap.remove(oldChannel);
            oldChannel.close();
            log.info("用户 {} 的旧连接已关闭", userId);
        }

        userChannelMap.put(userId, channel);
        channelUserMap.put(channel, userId);
        log.info("用户 {} 绑定 Channel 成功, 当前在线: {}", userId, userChannelMap.size());
    }

    /**
     * 解绑 Channel
     */
    public void unbind(Channel channel) {
        Long userId = channelUserMap.remove(channel);
        if (userId != null) {
            userChannelMap.remove(userId);
            log.info("用户 {} 解绑 Channel, 当前在线: {}", userId, userChannelMap.size());
        }
    }

    /**
     * 根据用户 ID 获取 Channel
     */
    public Channel getChannel(Long userId) {
        return userChannelMap.get(userId);
    }

    /**
     * 根据 Channel 获取用户 ID
     */
    public Long getUserId(Channel channel) {
        return channelUserMap.get(channel);
    }

    /**
     * 检查用户是否在线
     */
    public boolean isOnline(Long userId) {
        Channel channel = userChannelMap.get(userId);
        return channel != null && channel.isActive();
    }

    /**
     * 获取在线用户数
     */
    public int getOnlineCount() {
        return userChannelMap.size();
    }

    /**
     * 获取所有在线用户的 Channel
     */
    public Map<Long, Channel> getAllChannels() {
        return userChannelMap;
    }
}
