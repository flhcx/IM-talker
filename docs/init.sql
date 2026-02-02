-- IM 即时通讯系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS im_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE im_db;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    status INT DEFAULT 0 COMMENT '在线状态: 0-离线, 1-在线',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 消息表
CREATE TABLE IF NOT EXISTS t_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    conversation_id VARCHAR(64) NOT NULL COMMENT '会话ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT COMMENT '接收者ID',
    type INT DEFAULT 1 COMMENT '消息类型: 1-文本, 2-图片, 3-文件, 4-系统消息, 5-AI消息',
    content TEXT NOT NULL COMMENT '消息内容',
    status INT DEFAULT 0 COMMENT '消息状态: 0-未读, 1-已读',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_conversation_id (conversation_id),
    INDEX idx_sender_id (sender_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- 会话表
CREATE TABLE IF NOT EXISTS t_conversation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会话ID',
    conversation_id VARCHAR(64) NOT NULL UNIQUE COMMENT '会话唯一标识',
    type INT DEFAULT 1 COMMENT '会话类型: 1-私聊, 2-群聊, 3-AI对话',
    user_id1 BIGINT NOT NULL COMMENT '用户1 ID',
    user_id2 BIGINT COMMENT '用户2 ID',
    last_message VARCHAR(200) COMMENT '最后一条消息内容预览',
    last_message_time DATETIME COMMENT '最后消息时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_ids (user_id1, user_id2)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会话表';

-- AI会话历史表
CREATE TABLE IF NOT EXISTS t_ai_session (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    session_id VARCHAR(64) NOT NULL COMMENT '会话ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role VARCHAR(20) NOT NULL COMMENT '角色: user, assistant, system',
    content TEXT NOT NULL COMMENT '消息内容',
    agent_type VARCHAR(50) COMMENT 'Agent类型: interviewer (面试官)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_session_id (session_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI会话历史表';

-- 插入测试用户
INSERT INTO t_user (username, password, nickname) VALUES 
('admin', 'admin123', '管理员'),
('test', 'test123', '测试用户'),
('alice', 'alice123', 'Alice'),
('bob', 'bob123', 'Bob');
