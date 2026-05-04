<template>
  <div class="messages-page">
    <div class="page-header">
      <el-button icon="ArrowLeft" @click="$router.back()">返回</el-button>
      <h1>我的消息</h1>
      <el-button type="primary" icon="Refresh" @click="loadChatSessions">刷新</el-button>
    </div>

    <div class="messages-container">
      <div v-loading="loading" class="chat-list">
        <div
          v-for="session in chatSessions"
          :key="session.id"
          class="chat-item"
          @click="goToChat(session.otherUserId)"
        >
          <div class="avatar-wrapper">
            <el-avatar :size="56" :src="getAvatarUrl(session.otherUserAvatar)" />
            <span class="online-dot" :class="{ online: onlineUsers.has(session.otherUserId) }"></span>
          </div>
          <div class="chat-info">
            <div class="chat-header">
              <span class="chat-name">{{ session.otherUserName || '用户' }}</span>
              <span class="chat-time">{{ formatTime(session.lastTime) }}</span>
            </div>
            <div class="chat-preview">
              <span class="last-message">{{ session.lastMessage || '暂无消息' }}</span>
              <el-badge v-if="session.unreadCount > 0" :value="session.unreadCount" class="unread-badge" />
            </div>
          </div>
        </div>

        <el-empty v-if="!loading && chatSessions.length === 0" description="暂无消息" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import axios from 'axios'

const router = useRouter()
const store = useStore()
const loading = ref(false)
const chatSessions = ref([])
const onlineUsers = ref(new Set())
let ws = null
let checkInterval = null

const api = axios.create({
  baseURL: 'http://localhost:8080/api'
})

// 添加请求拦截器，动态获取token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

const getAvatarUrl = (avatar) => {
  if (!avatar) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/uploads/')) {
    return `http://localhost:8080${avatar}`
  }
  return avatar
}

const connectWebSocket = () => {
  const userId = store.state.user?.id
  if (!userId) return

  ws = new WebSocket(`ws://localhost:8080/ws/chat/${userId}`)

  ws.onopen = () => {
    console.log('Messages WebSocket connected')
    checkAllOnlineStatus()
  }

  ws.onmessage = (event) => {
    try {
      const msg = JSON.parse(event.data)

      // 处理在线状态响应
      if (msg.type === 'ONLINE_STATUS') {
        if (msg.online) {
          onlineUsers.value.add(msg.userId)
        } else {
          onlineUsers.value.delete(msg.userId)
        }
        return
      }

      // 收到新消息，刷新列表
      if (msg.senderId) {
        loadChatSessions()
      }
    } catch (error) {
      console.error('解析消息失败', error)
    }
  }

  ws.onerror = (error) => {
    console.error('WebSocket error', error)
  }

  ws.onclose = () => {
    console.log('WebSocket closed')
  }
}

const checkAllOnlineStatus = () => {
  if (!ws || ws.readyState !== 1) return

  chatSessions.value.forEach(session => {
    ws.send(JSON.stringify({
      type: 'CHECK_ONLINE',
      userId: session.otherUserId
    }))
  })
}

const loadChatSessions = async () => {
  loading.value = true
  console.log('[Messages.vue] 开始加载聊天会话列表')
  try {
    const res = await api.get('/chat/sessions')
    console.log('[Messages.vue] 聊天会话API响应:', res.data)
    chatSessions.value = res.data.data || []
    console.log('[Messages.vue] 聊天会话数量:', chatSessions.value.length)

    // 加载完成后检查在线状态
    setTimeout(() => {
      checkAllOnlineStatus()
    }, 500)
  } catch (error) {
    console.error('[Messages.vue] 加载聊天会话失败:', error)
    if (error.response) {
      console.error('[Messages.vue] 错误响应:', error.response.data)
    }
  } finally {
    loading.value = false
  }
}

const goToChat = (userId) => {
  router.push(`/chat/${userId}`)
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadChatSessions()
  connectWebSocket()

  // 定期检查在线状态
  checkInterval = setInterval(() => {
    checkAllOnlineStatus()
  }, 15000)
})

onUnmounted(() => {
  if (ws) {
    ws.close()
  }
  if (checkInterval) {
    clearInterval(checkInterval)
  }
})
</script>

<style scoped>
.messages-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #FFF5F0 0%, #F7F7F7 100%);
  padding: 24px;
}

.page-header {
  max-width: 900px;
  margin: 0 auto 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px 30px;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.page-header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #1A1A2E;
}

.messages-container {
  max-width: 900px;
  margin: 0 auto;
  background: white;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  min-height: 500px;
}

.chat-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.chat-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  background: #FAFAFA;
}

.chat-item:hover {
  background: white;
  border-color: #FF6B35;
  transform: translateX(4px);
  box-shadow: 0 4px 16px rgba(255, 107, 53, 0.15);
}

.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.online-dot {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #999;
  border: 3px solid white;
  transition: all 0.3s ease;
}

.online-dot.online {
  background: #10b981;
  box-shadow: 0 0 12px rgba(16, 185, 129, 0.6);
  animation: pulse-online 2s infinite;
}

@keyframes pulse-online {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.chat-info {
  flex: 1;
  min-width: 0;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.chat-name {
  font-size: 16px;
  font-weight: 700;
  color: #1A1A2E;
}

.chat-time {
  font-size: 12px;
  color: #999;
}

.chat-preview {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.last-message {
  font-size: 14px;
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.unread-badge {
  flex-shrink: 0;
}

:deep(.el-badge__content) {
  background: linear-gradient(135deg, #FF6B35, #FF8C42);
  border: none;
  font-weight: 700;
}
</style>
