<template>
  <div class="chat-page">
    <div class="chat-container">
      <div class="chat-header">
        <el-button icon="ArrowLeft" @click="$router.back()" circle />
        <el-avatar :size="40" :src="getAvatarUrl(otherUser?.avatar)" />
        <div class="user-info">
          <span class="username">{{ otherUser?.nickname || '用户' }}</span>
          <span class="online-status" :class="{ online: isOnline }">
            {{ isOnline ? '在线' : '离线' }}
          </span>
        </div>
      </div>

      <div class="messages-container" ref="messagesRef">
        <div
          v-for="msg in messages"
          :key="msg.id"
          class="message-item"
          :class="{ 'is-mine': msg.senderId === currentUserId }"
        >
          <el-avatar
            :size="36"
            :src="msg.senderId === currentUserId ? getAvatarUrl(currentUser?.avatar) : getAvatarUrl(otherUser?.avatar)"
            class="message-avatar"
          />
          <div class="message-wrapper">
            <div class="message-content">
              <img v-if="msg.contentType === 'IMAGE'" :src="msg.content" class="message-image" />
              <span v-else class="message-text">{{ msg.content }}</span>
            </div>
            <span class="message-time">{{ formatTime(msg.createTime) }}</span>
          </div>
        </div>
      </div>

      <div class="input-area">
        <div class="input-wrapper">
          <button class="image-btn" @click="triggerImageUpload" :disabled="wsReadyState !== 1">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
              <circle cx="8.5" cy="8.5" r="1.5"/>
              <polyline points="21 15 16 10 5 21"/>
            </svg>
          </button>

          <input
            type="file"
            ref="imageInput"
            accept="image/*"
            @change="handleImageUpload"
            style="display: none"
          />

          <div class="text-input-container">
            <input
              v-model="inputMessage"
              type="text"
              class="text-input"
              placeholder="说点什么吧..."
              @keyup.enter="sendMessage"
              :disabled="wsReadyState !== 1"
            />
          </div>

          <button
            class="send-btn"
            @click="sendMessage"
            :disabled="!inputMessage.trim() || wsReadyState !== 1"
            :class="{ active: inputMessage.trim() }"
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="22" y1="2" x2="11" y2="13"/>
              <polygon points="22 2 15 22 11 13 2 9 22 2"/>
            </svg>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useStore } from 'vuex'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const route = useRoute()
const store = useStore()
const messagesRef = ref(null)
const imageInput = ref(null)
const inputMessage = ref('')
const messages = ref([])
const otherUser = ref(null)
const isOnline = ref(false)
const currentUserId = ref(store.state.user?.id)
const currentUser = computed(() => store.state.user)
const wsReadyState = ref(0) // 0: CONNECTING, 1: OPEN, 2: CLOSING, 3: CLOSED
let ws = null
let heartbeatInterval = null
let onlineCheckInterval = null

const getAvatarUrl = (avatar) => {
  if (!avatar) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/uploads/')) {
    return `http://localhost:8080${avatar}`
  }
  return avatar
}

const connectWebSocket = () => {
  ws = new WebSocket(`ws://localhost:8080/ws/chat/${currentUserId.value}`)

  ws.onmessage = (event) => {
    try {
      const msg = JSON.parse(event.data)

      // 检查是否是在线状态通知
      if (msg.type === 'ONLINE_STATUS') {
        if (msg.userId == route.params.userId) {
          isOnline.value = msg.online
        }
        return
      }

      // 只接收来自当前聊天对象的消息
      if (msg.senderId == route.params.userId) {
        messages.value.push(msg)
        scrollToBottom()
      }
    } catch (error) {
      console.error('解析消息失败', error)
    }
  }

  ws.onopen = () => {
    console.log('WebSocket connected')
    wsReadyState.value = 1
    loadChatHistory()
    startHeartbeat()
    checkOnlineStatus()
  }

  ws.onerror = (error) => {
    console.error('WebSocket error', error)
    wsReadyState.value = 3
    ElMessage.error('连接失败，请刷新重试')
  }

  ws.onclose = () => {
    console.log('WebSocket closed')
    wsReadyState.value = 3
    stopHeartbeat()
    isOnline.value = false
  }
}

const startHeartbeat = () => {
  heartbeatInterval = setInterval(() => {
    if (ws && wsReadyState.value === 1) {
      ws.send(JSON.stringify({ type: 'HEARTBEAT' }))
    }
  }, 30000)
}

const stopHeartbeat = () => {
  if (heartbeatInterval) {
    clearInterval(heartbeatInterval)
    heartbeatInterval = null
  }
}

const checkOnlineStatus = () => {
  // 请求检查对方在线状态
  if (ws && wsReadyState.value === 1) {
    ws.send(JSON.stringify({
      type: 'CHECK_ONLINE',
      userId: route.params.userId
    }))
  }

  // 定期检查
  onlineCheckInterval = setInterval(() => {
    if (ws && wsReadyState.value === 1) {
      ws.send(JSON.stringify({
        type: 'CHECK_ONLINE',
        userId: route.params.userId
      }))
    }
  }, 10000)
}

const loadChatHistory = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/chat/history/${route.params.userId}`, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    messages.value = res.data.data || []

    // 加载对方用户信息
    const userRes = await axios.get(`http://localhost:8080/api/user/info/${route.params.userId}`, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    otherUser.value = userRes.data.data

    scrollToBottom()
  } catch (error) {
    console.error('加载聊天记录失败', error)
    ElMessage.error('加载聊天记录失败')
  }
}

const sendMessage = () => {
  if (!inputMessage.value.trim()) return
  if (!ws || wsReadyState.value !== 1) {
    ElMessage.error('连接已断开，请刷新页面')
    return
  }

  const msg = {
    receiverId: parseInt(route.params.userId),
    content: inputMessage.value,
    contentType: 'TEXT'
  }

  ws.send(JSON.stringify(msg))

  // 立即显示自己发送的消息
  messages.value.push({
    id: Date.now(),
    senderId: currentUserId.value,
    receiverId: parseInt(route.params.userId),
    content: inputMessage.value,
    contentType: 'TEXT',
    createTime: new Date().toISOString()
  })

  inputMessage.value = ''
  scrollToBottom()
}

const scrollToBottom = () => {
  setTimeout(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  }, 100)
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  if (diff < 86400000) return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  return date.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

const triggerImageUpload = () => {
  imageInput.value?.click()
}

const handleImageUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }

  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过5MB')
    return
  }

  try {
    const formData = new FormData()
    formData.append('file', file)

    const res = await axios.post('http://localhost:8080/api/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        Authorization: `Bearer ${localStorage.getItem('token')}`
      }
    })

    const imageUrl = `http://localhost:8080${res.data.data}`

    if (!ws || wsReadyState.value !== 1) {
      ElMessage.error('连接已断开，请刷新页面')
      return
    }

    const msg = {
      receiverId: parseInt(route.params.userId),
      content: imageUrl,
      contentType: 'IMAGE'
    }

    ws.send(JSON.stringify(msg))

    messages.value.push({
      id: Date.now(),
      senderId: currentUserId.value,
      receiverId: parseInt(route.params.userId),
      content: imageUrl,
      contentType: 'IMAGE',
      createTime: new Date().toISOString()
    })

    scrollToBottom()
    event.target.value = ''
  } catch (error) {
    console.error('上传图片失败', error)
    ElMessage.error('上传图片失败')
  }
}

onMounted(() => {
  connectWebSocket()
})

onUnmounted(() => {
  stopHeartbeat()
  if (onlineCheckInterval) {
    clearInterval(onlineCheckInterval)
  }
  if (ws) {
    ws.close()
  }
})
</script>

<style scoped>
.chat-page {
  height: 100vh;
  background: linear-gradient(180deg, #FFF5F0 0%, #F7F7F7 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.chat-container {
  width: 100%;
  max-width: 900px;
  height: 85vh;
  background: white;
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  padding: 20px 24px;
  border-bottom: 2px solid #F5F5F5;
  display: flex;
  align-items: center;
  gap: 16px;
  background: white;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.username {
  font-size: 18px;
  font-weight: 700;
  color: #1A1A2E;
}

.online-status {
  font-size: 12px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 6px;
}

.online-status::before {
  content: '';
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #999;
}

.online-status.online {
  color: #10b981;
}

.online-status.online::before {
  background: #10b981;
  box-shadow: 0 0 8px rgba(16, 185, 129, 0.5);
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  background: #FAFAFA;
}

.messages-container::-webkit-scrollbar {
  width: 6px;
}

.messages-container::-webkit-scrollbar-thumb {
  background: #DDD;
  border-radius: 3px;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  animation: messageSlideIn 0.3s ease;
}

@keyframes messageSlideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-item.is-mine {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
  border: 2px solid #F5F5F5;
}

.message-wrapper {
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-width: 60%;
}

.message-item.is-mine .message-wrapper {
  align-items: flex-end;
}

.message-content {
  padding: 12px 16px;
  border-radius: 16px;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  word-break: break-word;
}

.message-item.is-mine .message-content {
  background: linear-gradient(135deg, #FF6B35, #FF8C42);
  color: white;
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
}

.message-text {
  font-size: 15px;
  line-height: 1.5;
}

.message-image {
  max-width: 250px;
  border-radius: 12px;
  display: block;
}

.message-time {
  font-size: 11px;
  color: #999;
  padding: 0 4px;
}

.input-area {
  padding: 16px 24px 20px;
  border-top: 2px solid #F5F5F5;
  background: white;
}

.input-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
}

.image-btn {
  width: 48px;
  height: 48px;
  border-radius: 16px;
  border: 2px solid #E5E5E5;
  background: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
}

.image-btn svg {
  width: 22px;
  height: 22px;
  color: #666;
  transition: all 0.3s ease;
}

.image-btn:hover:not(:disabled) {
  border-color: #FF6B35;
  background: linear-gradient(135deg, #FFF5F0, #FFE8DC);
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.2);
}

.image-btn:hover:not(:disabled) svg {
  color: #FF6B35;
  transform: rotate(-5deg);
}

.image-btn:active:not(:disabled) {
  transform: translateY(0) scale(0.98);
}

.image-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.text-input-container {
  flex: 1;
  position: relative;
}

.text-input {
  width: 100%;
  height: 48px;
  border: 2px solid #E5E5E5;
  border-radius: 24px;
  padding: 0 20px;
  font-size: 15px;
  color: #1A1A2E;
  background: #FAFAFA;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  outline: none;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}

.text-input::placeholder {
  color: #999;
}

.text-input:focus {
  border-color: #FF6B35;
  background: white;
  box-shadow: 0 0 0 4px rgba(255, 107, 53, 0.1);
  transform: translateY(-1px);
}

.text-input:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.send-btn {
  width: 48px;
  height: 48px;
  border-radius: 16px;
  border: none;
  background: linear-gradient(135deg, #E5E5E5, #D0D0D0);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
  position: relative;
  overflow: hidden;
}

.send-btn svg {
  width: 20px;
  height: 20px;
  color: white;
  transition: all 0.3s ease;
  position: relative;
  z-index: 1;
}

.send-btn.active {
  background: linear-gradient(135deg, #FF6B35, #FF8C42);
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
}

.send-btn.active:hover:not(:disabled) {
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4);
}

.send-btn.active:hover:not(:disabled) svg {
  transform: translateX(2px) rotate(-10deg);
}

.send-btn.active::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  transform: translate(-50%, -50%);
  transition: width 0.6s ease, height 0.6s ease;
}

.send-btn.active:active::before {
  width: 100px;
  height: 100px;
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .input-area {
    padding: 12px 16px 16px;
  }

  .input-wrapper {
    gap: 8px;
  }

  .image-btn,
  .send-btn {
    width: 44px;
    height: 44px;
  }

  .text-input {
    height: 44px;
    font-size: 14px;
  }

  .chat-container {
    height: 100vh;
    border-radius: 0;
  }

  .message-wrapper {
    max-width: 75%;
  }
}
</style>
