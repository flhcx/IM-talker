/**
 * WebSocket 管理器
 * 实现连接管理、心跳保活、断线重连
 */
class WebSocketManager {
    constructor() {
        this.ws = null
        this.url = ''
        this.userId = null
        this.token = null
        this.reconnectAttempts = 0
        this.maxReconnectAttempts = 5
        this.reconnectDelay = 1000
        this.heartbeatInterval = null
        this.messageHandlers = new Map()
        this.isConnecting = false
    }

    /**
     * 连接 WebSocket
     */
    connect(userId, token) {
        if (this.isConnecting || (this.ws && this.ws.readyState === WebSocket.OPEN)) {
            console.log('WebSocket 已连接或正在连接中')
            return
        }

        this.userId = userId
        this.token = token
        this.isConnecting = true

        // 构建 WebSocket URL
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
        this.url = `${protocol}//${window.location.hostname}:9000/ws`

        console.log('正在连接 WebSocket:', this.url)

        this.ws = new WebSocket(this.url)

        this.ws.onopen = () => {
            console.log('WebSocket 连接成功')
            this.isConnecting = false
            this.reconnectAttempts = 0

            // 发送认证消息
            this.send({
                type: 'AUTH',
                senderId: this.userId,
                extra: this.token,
                timestamp: Date.now()
            })

            // 启动心跳
            this.startHeartbeat()

            // 触发连接事件
            this.emit('connected')
        }

        this.ws.onmessage = (event) => {
            try {
                const message = JSON.parse(event.data)
                console.log('收到消息:', message)
                this.handleMessage(message)
            } catch (e) {
                console.error('解析消息失败:', e)
            }
        }

        this.ws.onclose = (event) => {
            console.log('WebSocket 连接关闭:', event.code, event.reason)
            this.isConnecting = false
            this.stopHeartbeat()
            this.emit('disconnected')

            // 尝试重连
            if (this.reconnectAttempts < this.maxReconnectAttempts) {
                this.scheduleReconnect()
            }
        }

        this.ws.onerror = (error) => {
            console.error('WebSocket 错误:', error)
            this.isConnecting = false
        }
    }

    /**
     * 发送消息
     */
    send(message) {
        if (this.ws && this.ws.readyState === WebSocket.OPEN) {
            this.ws.send(JSON.stringify(message))
        } else {
            console.warn('WebSocket 未连接，无法发送消息')
        }
    }

    /**
     * 发送聊天消息
     */
    sendChat(receiverId, conversationId, content) {
        this.send({
            type: 'CHAT_TEXT',
            senderId: this.userId,
            receiverId: receiverId,
            conversationId: conversationId,
            content: content,
            timestamp: Date.now()
        })
    }

    /**
     * 发送 AI 消息
     */
    sendAIChat(sessionId, content) {
        this.send({
            type: 'AI_CHAT',
            senderId: this.userId,
            conversationId: sessionId,
            content: content,
            timestamp: Date.now()
        })
    }

    /**
     * 处理接收到的消息
     */
    handleMessage(message) {
        const { type } = message

        switch (type) {
            case 'AUTH_ACK':
                console.log('认证成功')
                this.emit('auth_success')
                break
            case 'HEARTBEAT_ACK':
                // 心跳响应，不需要处理
                break
            case 'CHAT_TEXT':
            case 'CHAT_IMAGE':
            case 'CHAT_FILE':
                this.emit('chat_message', message)
                break
            case 'AI_CHAT_RESPONSE':
                this.emit('ai_response', message)
                break
            case 'CHAT_ACK':
                this.emit('message_ack', message)
                break
            case 'USER_ONLINE':
                this.emit('user_online', message)
                break
            case 'USER_OFFLINE':
                this.emit('user_offline', message)
                break
            case 'ERROR':
                console.error('收到错误消息:', message.content)
                this.emit('error', message)
                break
            default:
                console.warn('未知消息类型:', type)
        }
    }

    /**
     * 启动心跳
     */
    startHeartbeat() {
        this.stopHeartbeat()
        this.heartbeatInterval = setInterval(() => {
            this.send({
                type: 'HEARTBEAT',
                timestamp: Date.now()
            })
        }, 30000) // 30秒一次心跳
    }

    /**
     * 停止心跳
     */
    stopHeartbeat() {
        if (this.heartbeatInterval) {
            clearInterval(this.heartbeatInterval)
            this.heartbeatInterval = null
        }
    }

    /**
     * 安排重连
     */
    scheduleReconnect() {
        this.reconnectAttempts++
        // 指数退避
        const delay = this.reconnectDelay * Math.pow(2, this.reconnectAttempts - 1)
        console.log(`将在 ${delay}ms 后尝试第 ${this.reconnectAttempts} 次重连`)

        setTimeout(() => {
            if (this.userId && this.token) {
                this.connect(this.userId, this.token)
            }
        }, delay)
    }

    /**
     * 断开连接
     */
    disconnect() {
        this.stopHeartbeat()
        if (this.ws) {
            this.ws.close()
            this.ws = null
        }
        this.reconnectAttempts = this.maxReconnectAttempts // 阻止自动重连
    }

    /**
     * 注册消息处理器
     */
    on(event, handler) {
        if (!this.messageHandlers.has(event)) {
            this.messageHandlers.set(event, [])
        }
        this.messageHandlers.get(event).push(handler)
    }

    /**
     * 移除消息处理器
     */
    off(event, handler) {
        const handlers = this.messageHandlers.get(event)
        if (handlers) {
            const index = handlers.indexOf(handler)
            if (index !== -1) {
                handlers.splice(index, 1)
            }
        }
    }

    /**
     * 触发事件
     */
    emit(event, data) {
        const handlers = this.messageHandlers.get(event)
        if (handlers) {
            handlers.forEach(handler => handler(data))
        }
    }

    /**
     * 获取连接状态
     */
    isConnected() {
        return this.ws && this.ws.readyState === WebSocket.OPEN
    }
}

// 导出单例
export const wsManager = new WebSocketManager()
export default wsManager
