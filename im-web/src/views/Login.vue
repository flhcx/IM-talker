<template>
  <div class="login-page">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <div class="login-container glass-card fade-in">
      <!-- Logo -->
      <div class="logo">
        <div class="logo-icon">💬</div>
        <h1>IM 即时通讯</h1>
        <p>基于 Netty 与 AI Agent 的高并发系统</p>
      </div>

      <!-- 登录表单 -->
      <form @submit.prevent="handleSubmit" class="login-form">
        <div class="form-group">
          <label>用户名</label>
          <input
            v-model="form.username"
            type="text"
            class="input"
            placeholder="请输入用户名"
            required
          />
        </div>

        <div class="form-group">
          <label>密码</label>
          <input
            v-model="form.password"
            type="password"
            class="input"
            placeholder="请输入密码"
            required
          />
        </div>

        <div v-if="isRegister" class="form-group">
          <label>昵称</label>
          <input
            v-model="form.nickname"
            type="text"
            class="input"
            placeholder="请输入昵称（可选）"
          />
        </div>

        <button type="submit" class="btn btn-primary submit-btn" :disabled="loading">
          <span v-if="loading" class="loading-spinner"></span>
          {{ isRegister ? '注册' : '登录' }}
        </button>

        <div class="toggle-mode">
          <span>{{ isRegister ? '已有账号？' : '没有账号？' }}</span>
          <a href="#" @click.prevent="toggleMode">
            {{ isRegister ? '立即登录' : '立即注册' }}
          </a>
        </div>

        <div v-if="error" class="error-message">{{ error }}</div>
      </form>

      <!-- 功能特性 -->
      <div class="features">
        <div class="feature">
          <span class="feature-icon">⚡</span>
          <span>高并发</span>
        </div>
        <div class="feature">
          <span class="feature-icon">🤖</span>
          <span>AI 面试官</span>
        </div>
        <div class="feature">
          <span class="feature-icon">💬</span>
          <span>实时通讯</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '../api'

const router = useRouter()

const isRegister = ref(false)
const loading = ref(false)
const error = ref('')

const form = reactive({
  username: '',
  password: '',
  nickname: ''
})

const toggleMode = () => {
  isRegister.value = !isRegister.value
  error.value = ''
}

const handleSubmit = async () => {
  loading.value = true
  error.value = ''

  try {
    let result
    if (isRegister.value) {
      result = await userApi.register(form)
      if (result.success) {
        // 注册成功，切换到登录
        isRegister.value = false
        error.value = ''
        alert('注册成功，请登录')
      } else {
        error.value = result.message || '注册失败'
      }
    } else {
      result = await userApi.login({
        username: form.username,
        password: form.password
      })
      if (result.success) {
        // 保存用户信息和 token
        localStorage.setItem('user', JSON.stringify(result.data))
        localStorage.setItem('token', result.token)
        // 跳转到聊天页面
        router.push('/chat')
      } else {
        error.value = result.message || '登录失败'
      }
    }
  } catch (e) {
    error.value = '网络错误，请稍后重试'
    console.error(e)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;
}

.circle-1 {
  width: 400px;
  height: 400px;
  background: var(--primary-color);
  top: -100px;
  right: -100px;
}

.circle-2 {
  width: 300px;
  height: 300px;
  background: #764ba2;
  bottom: -50px;
  left: -50px;
}

.circle-3 {
  width: 200px;
  height: 200px;
  background: var(--success-color);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

/* 登录容器 */
.login-container {
  width: 100%;
  max-width: 420px;
  padding: 48px 40px;
  position: relative;
  z-index: 1;
}

/* Logo */
.logo {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.logo h1 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
  background: var(--primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.logo p {
  font-size: 14px;
  color: var(--text-secondary);
}

/* 表单 */
.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  margin-top: 8px;
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.loading-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.toggle-mode {
  text-align: center;
  font-size: 14px;
  color: var(--text-secondary);
}

.toggle-mode a {
  color: var(--primary-color);
  text-decoration: none;
  font-weight: 500;
  margin-left: 4px;
}

.toggle-mode a:hover {
  text-decoration: underline;
}

.error-message {
  text-align: center;
  color: var(--error-color);
  font-size: 14px;
  padding: 12px;
  background: rgba(239, 68, 68, 0.1);
  border-radius: 8px;
}

/* 功能特性 */
.features {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);
}

.feature {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--text-secondary);
}

.feature-icon {
  font-size: 24px;
}
</style>
