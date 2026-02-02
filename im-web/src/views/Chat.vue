<template>
  <div class="chat-page">
    <!-- 侧边栏 -->
    <aside class="sidebar glass-card">
      <div class="sidebar-header">
        <div class="user-info">
          <div class="avatar">{{ user?.nickname?.charAt(0) || 'U' }}</div>
          <div class="user-details">
            <span class="username">{{ user?.nickname || user?.username }}</span>
            <span class="status">
              <span class="status-dot" :class="{ online: wsConnected }"></span>
              {{ wsConnected ? '在线' : '离线' }}
            </span>
          </div>
        </div>
        <button class="btn-icon" @click="logout" title="退出登录">
          🚪
        </button>
      </div>

      <div class="sidebar-menu">
        <button
          class="menu-item"
          :class="{ active: activeTab === 'ai' }"
          @click="activeTab = 'ai'"
        >
          <span class="menu-icon">🤖</span>
          <span>AI 面试官</span>
        </button>
        <button
          class="menu-item"
          :class="{ active: activeTab === 'users' }"
          @click="activeTab = 'users'"
        >
          <span class="menu-icon">👥</span>
          <span>在线用户</span>
        </button>
      </div>

      <!-- 用户列表 -->
      <div v-if="activeTab === 'users'" class="user-list">
        <div
          v-for="u in users"
          :key="u.id"
          class="user-item"
          :class="{ active: selectedUser?.id === u.id }"
          @click="selectUser(u)"
        >
          <div class="avatar small">{{ u.nickname?.charAt(0) || 'U' }}</div>
          <span>{{ u.nickname || u.username }}</span>
        </div>
      </div>
    </aside>

    <!-- 聊天区域 -->
    <main class="chat-main">
      <div class="chat-header glass-card">
        <div class="chat-title">
          <span v-if="activeTab === 'ai'">🤖 智能面试官</span>
          <span v-else-if="selectedUser">💬 {{ selectedUser.nickname || selectedUser.username }}</span>
          <span v-else>选择一个聊天对象</span>
        </div>
        <div v-if="activeTab === 'ai'" class="chat-actions">
          <button class="btn btn-secondary" @click="clearAISession">
            🗑️ 清空对话
          </button>
        </div>
      </div>

      <!-- 消息列表 -->
      <div class="messages-container" ref="messagesContainer">
        <div v-if="messages.length === 0" class="empty-messages">
          <div class="empty-icon">{{ activeTab === 'ai' ? '🤖' : '💬' }}</div>
          <p v-if="activeTab === 'ai'">
            你好！我是智能面试官，可以模拟技术面试。<br>
            告诉我你想面试的方向（如 Java、前端、算法等），让我们开始吧！
          </p>
          <p v-else>开始聊天吧~</p>
        </div>

        <div
          v-for="(msg, index) in messages"
          :key="index"
          class="message"
          :class="{ sent: msg.isSent, received: !msg.isSent }"
        >
          <div class="message-avatar">
            {{ msg.isSent ? (user?.nickname?.charAt(0) || 'U') : (activeTab === 'ai' ? '🤖' : '👤') }}
          </div>
          <div class="message-content">
            <div class="message-bubble">{{ msg.content }}</div>
            <div class="message-time">{{ formatTime(msg.timestamp) }}</div>
          </div>
        </div>

        <!-- AI 正在输入指示器 -->
        <div v-if="aiTyping" class="message received">
          <div class="message-avatar">🤖</div>
          <div class="message-content">
            <div class="message-bubble typing">
              <span class="typing-dot"></span>
              <span class="typing-dot"></span>
              <span class="typing-dot"></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-area glass-card">
        <input
          v-model="inputMessage"
          type="text"
          class="input message-input"
          :placeholder="activeTab === 'ai' ? '向面试官提问或回答问题...' : '输入消息...'"
          @keyup.enter="sendMessage"
          :disabled="aiTyping"
        />
        <button
          class="btn btn-primary send-btn"
          @click="sendMessage"
          :disabled="!inputMessage.trim() || aiTyping"
        >
          发送
        </button>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { wsManager } from '../utils/websocket'
import { userApi, aiApi } from '../api'

const router = useRouter()

// 用户信息
const user = ref(null)
const token = ref('')
const users = ref([])

// 连接状态
const wsConnected = ref(false)

// 聊天状态
const activeTab = ref('ai')
const selectedUser = ref(null)
const messages = ref([])
const inputMessage = ref('')
const aiTyping = ref(false)

// AI 会话
const aiSessionId = ref('')

// 消息容器引用
const messagesContainer = ref(null)

// 初始化
onMounted(async () => {
  // 获取用户信息
  const userStr = localStorage.getItem('user')
  const tokenStr = localStorage.getItem('token')
  
  if (!userStr || !tokenStr) {
    router.push('/login')
    return
  }

  user.value = JSON.parse(userStr)
  token.value = tokenStr

  // 设置 WebSocket 事件处理
  setupWebSocketHandlers()

  // 连接 WebSocket
  wsManager.connect(user.value.id, token.value)

  // 加载用户列表
  await loadUsers()

  // 创建 AI 会话
  await createAISession()
})

onUnmounted(() => {
  wsManager.disconnect()
})

// 设置 WebSocket 事件处理
const setupWebSocketHandlers = () => {
  wsManager.on('connected', () => {
    console.log('WebSocket 已连接')
  })

  wsManager.on('auth_success', () => {
    wsConnected.value = true
  })

  wsManager.on('disconnected', () => {
    wsConnected.value = false
  })

  wsManager.on('chat_message', (msg) => {
    if (activeTab.value === 'users' && selectedUser.value?.id === msg.senderId) {
      messages.value.push({
        content: msg.content,
        timestamp: msg.timestamp,
        isSent: false
      })
      scrollToBottom()
    }
  })

  wsManager.on('ai_response', (msg) => {
    aiTyping.value = false
    messages.value.push({
      content: msg.content,
      timestamp: msg.timestamp,
      isSent: false
    })
    scrollToBottom()
  })

  wsManager.on('error', (msg) => {
    aiTyping.value = false
    alert('错误: ' + msg.content)
  })
}

// 加载用户列表
const loadUsers = async () => {
  try {
    const result = await userApi.listUsers()
    if (result.success) {
      users.value = result.data.filter(u => u.id !== user.value.id)
    }
  } catch (e) {
    console.error('加载用户列表失败', e)
  }
}

// 创建 AI 会话
const createAISession = async () => {
  try {
    const result = await aiApi.createSession(user.value.id)
    if (result.success) {
      aiSessionId.value = result.sessionId
    }
  } catch (e) {
    console.error('创建 AI 会话失败', e)
  }
}

// 选择用户
const selectUser = (u) => {
  selectedUser.value = u
  messages.value = []
  // TODO: 加载历史消息
}

// 发送消息
const sendMessage = () => {
  const content = inputMessage.value.trim()
  if (!content) return

  // 添加到消息列表
  messages.value.push({
    content,
    timestamp: Date.now(),
    isSent: true
  })
  inputMessage.value = ''
  scrollToBottom()

  if (activeTab.value === 'ai') {
    // AI 对话
    aiTyping.value = true
    wsManager.sendAIChat(aiSessionId.value, content)
  } else if (selectedUser.value) {
    // 用户聊天
    const conversationId = `chat_${Math.min(user.value.id, selectedUser.value.id)}_${Math.max(user.value.id, selectedUser.value.id)}`
    wsManager.sendChat(selectedUser.value.id, conversationId, content)
  }
}

// 清空 AI 对话
const clearAISession = async () => {
  if (!aiSessionId.value) return
  
  try {
    await aiApi.clearSession(aiSessionId.value)
    messages.value = []
    await createAISession()
  } catch (e) {
    console.error('清空会话失败', e)
  }
}

// 退出登录
const logout = () => {
  wsManager.disconnect()
  localStorage.removeItem('user')
  localStorage.removeItem('token')
  router.push('/login')
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 格式化时间
const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

// 监听 tab 切换
watch(activeTab, () => {
  messages.value = []
  selectedUser.value = null
})
</script>

<style scoped>
.chat-page {
  height: 100%;
  display: flex;
  gap: 16px;
  padding: 16px;
  background: var(--bg-darker);
}

/* 侧边栏 */
.sidebar {
  width: 280px;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  border-bottom: 1px solid var(--border-color);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: var(--primary-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 600;
  color: white;
}

.avatar.small {
  width: 36px;
  height: 36px;
  font-size: 14px;
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.username {
  font-weight: 600;
  font-size: 14px;
}

.status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-secondary);
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--text-muted);
}

.status-dot.online {
  background: var(--success-color);
  box-shadow: 0 0 8px var(--success-color);
}

.btn-icon {
  width: 40px;
  height: 40px;
  border: none;
  background: var(--bg-card);
  border-radius: 50%;
  cursor: pointer;
  font-size: 16px;
  transition: var(--transition-fast);
}

.btn-icon:hover {
  background: var(--bg-card-hover);
}

/* 菜单 */
.sidebar-menu {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  font-size: 14px;
  border-radius: 12px;
  cursor: pointer;
  transition: var(--transition-fast);
}

.menu-item:hover {
  background: var(--bg-card);
  color: var(--text-primary);
}

.menu-item.active {
  background: var(--primary-gradient);
  color: white;
}

.menu-icon {
  font-size: 18px;
}

/* 用户列表 */
.user-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 16px 16px;
}

.user-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: var(--transition-fast);
}

.user-item:hover {
  background: var(--bg-card);
}

.user-item.active {
  background: var(--bg-card-hover);
}

/* 聊天区域 */
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
}

.chat-title {
  font-size: 18px;
  font-weight: 600;
}

/* 消息容器 */
.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.empty-messages {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: var(--text-secondary);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-messages p {
  max-width: 400px;
  line-height: 1.8;
}

/* 消息 */
.message {
  display: flex;
  gap: 12px;
  max-width: 70%;
  animation: slideIn 0.3s ease;
}

.message.sent {
  flex-direction: row-reverse;
  align-self: flex-end;
}

.message.received {
  align-self: flex-start;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--bg-card);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.message.sent .message-avatar {
  background: var(--primary-gradient);
  color: white;
  font-size: 14px;
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  background: var(--bg-card);
  line-height: 1.6;
  word-break: break-word;
}

.message.sent .message-bubble {
  background: var(--primary-gradient);
  color: white;
}

.message-time {
  font-size: 11px;
  color: var(--text-muted);
  padding: 0 8px;
}

.message.sent .message-time {
  text-align: right;
}

/* 输入区域 */
.input-area {
  display: flex;
  gap: 12px;
  padding: 16px 24px;
}

.message-input {
  flex: 1;
}

.send-btn {
  flex-shrink: 0;
}

/* Typing 指示器 */
.typing {
  display: flex;
  gap: 4px;
  padding: 16px !important;
}

.typing-dot {
  width: 8px;
  height: 8px;
  background: var(--text-secondary);
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 80%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  40% {
    transform: translateY(-6px);
    opacity: 1;
  }
}

/* 响应式 */
@media (max-width: 768px) {
  .sidebar {
    width: 80px;
  }
  
  .user-details,
  .menu-item span:not(.menu-icon),
  .user-item span {
    display: none;
  }
  
  .menu-item {
    justify-content: center;
    padding: 12px;
  }
  
  .user-item {
    justify-content: center;
  }
}
</style>
