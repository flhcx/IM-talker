# 基于 Netty 与 AI Agent 的高并发即时通讯系统

## 项目简介

这是一个基于 **Reactor 模型** 的 IM 后端系统，融合大模型能力实现智能交互。系统采用 **Spring Boot + Netty** 架构，支持高并发 WebSocket 通信，并集成了 **AI Agent** 实现"智能面试官"功能。

## 技术栈

| 层次 | 技术 |
|------|------|
| 后端框架 | Spring Boot 2.7.x |
| 网络层 | Netty 4.1.x, WebSocket |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis |
| AI | LLM API (支持 OpenAI/通义千问) |
| 前端 | Vue.js 3, Vite |

## 项目结构

```
se/
├── im-server/                    # 后端服务
│   ├── pom.xml                   # Maven 配置
│   └── src/main/java/com/im/server/
│       ├── ImServerApplication.java    # 入口
│       ├── config/               # 配置类
│       ├── netty/                # Netty 服务
│       ├── protocol/             # 自定义协议
│       ├── codec/                # 编解码器
│       ├── handler/              # 消息处理器
│       ├── session/              # 会话管理
│       ├── service/              # 业务服务
│       ├── ai/                   # AI Agent
│       ├── entity/               # 实体类
│       ├── repository/           # 数据访问层
│       └── controller/           # REST 控制器
├── im-web/                       # 前端应用
│   ├── package.json
│   └── src/
│       ├── api/                  # API 封装
│       ├── utils/                # 工具类 (WebSocket)
│       ├── views/                # 页面
│       └── styles/               # 样式
└── docs/                         # 文档
```

## 核心特性

### 1. 网络层设计
- 基于 Netty 实现 WebSocket 服务端
- 自定义协议解决 TCP 拆包粘包问题
- 支持千级并发连接

### 2. 稳定性保障
- IdleStateHandler 心跳检测机制
- 自动剔除僵尸连接
- Redis 缓存用户会话状态

### 3. AI 能力集成
- 基于 MCP 架构设计 AI Agent 接口层
- 异步接入大模型 API
- "智能面试官"聊天机器人
- 响应延迟控制在 500ms 以内

### 4. 前端特性
- Vue.js 3 + Vite
- WebSocket 实时通信
- 断线自动重连（指数退避）
- 现代化 UI 设计

## 快速开始

### 环境要求

- JDK 11+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+

### 1. 数据库准备

```sql
CREATE DATABASE im_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 配置修改

编辑 `im-server/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/im_db
    username: your_username
    password: your_password
  redis:
    host: localhost
    port: 6379
    password: your_redis_password

ai:
  llm:
    provider: qwen  # 或 openai
    api-key: your_api_key
    base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
    model: qwen-plus
```

### 3. 启动后端

```bash
cd im-server
mvn spring-boot:run
```

服务将在以下端口启动：
- HTTP API: `http://localhost:8080`
- WebSocket: `ws://localhost:9000/ws`

### 4. 启动前端

```bash
cd im-web
npm install
npm run dev
```

前端将在 `http://localhost:3000` 启动。

## API 文档

### 用户接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/user/register | 用户注册 |
| POST | /api/user/login | 用户登录 |
| GET | /api/user/{userId} | 获取用户信息 |
| GET | /api/user/list | 获取用户列表 |

### AI 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/ai/session | 创建 AI 会话 |
| POST | /api/ai/chat | AI 对话 (HTTP) |
| DELETE | /api/ai/session/{sessionId} | 清除会话 |

## WebSocket 协议

### 消息格式

```json
{
  "type": "CHAT_TEXT",
  "senderId": 1,
  "receiverId": 2,
  "conversationId": "chat_1_2",
  "content": "Hello!",
  "timestamp": 1706889600000
}
```

### 消息类型

| 类型 | 说明 |
|------|------|
| HEARTBEAT | 心跳 |
| AUTH | 认证 |
| CHAT_TEXT | 文本消息 |
| AI_CHAT | AI 对话请求 |
| AI_CHAT_RESPONSE | AI 对话响应 |

## 架构图

```
┌─────────────┐     WebSocket     ┌─────────────────┐
│   Vue.js    │◄─────────────────►│   Netty Server  │
│   Client    │                   │   (Port 9000)   │
└─────────────┘                   └────────┬────────┘
                                           │
                                  ┌────────▼────────┐
                                  │  Message Router │
                                  └────────┬────────┘
                                           │
                     ┌─────────────────────┼─────────────────────┐
                     │                     │                     │
              ┌──────▼──────┐       ┌──────▼──────┐       ┌──────▼──────┐
              │   Session   │       │     AI      │       │   Message   │
              │   Manager   │       │    Agent    │       │   Service   │
              └──────┬──────┘       └──────┬──────┘       └──────┬──────┘
                     │                     │                     │
              ┌──────▼──────┐       ┌──────▼──────┐       ┌──────▼──────┐
              │    Redis    │       │   LLM API   │       │    MySQL    │
              └─────────────┘       └─────────────┘       └─────────────┘
```

## 许可证

MIT License
