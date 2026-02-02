import axios from 'axios'

// 创建 axios 实例
const api = axios.create({
    baseURL: '/api',
    timeout: 30000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// 请求拦截器
api.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// 响应拦截器
api.interceptors.response.use(
    response => {
        return response.data
    },
    error => {
        console.error('API 错误:', error)
        return Promise.reject(error)
    }
)

// 用户相关 API
export const userApi = {
    // 注册
    register(data) {
        return api.post('/user/register', data)
    },

    // 登录
    login(data) {
        return api.post('/user/login', data)
    },

    // 获取用户信息
    getUser(userId) {
        return api.get(`/user/${userId}`)
    },

    // 获取用户列表
    listUsers() {
        return api.get('/user/list')
    }
}

// AI 相关 API
export const aiApi = {
    // 创建 AI 会话
    createSession(userId, agentType = 'interviewer') {
        return api.post('/ai/session', { userId, agentType })
    },

    // AI 聊天 (HTTP 方式，用于测试)
    chat(userId, sessionId, message) {
        return api.post('/ai/chat', { userId, sessionId, message })
    },

    // 清除会话
    clearSession(sessionId) {
        return api.delete(`/ai/session/${sessionId}`)
    }
}

export default api
