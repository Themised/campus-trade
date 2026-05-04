<template>
  <div v-if="visible" class="message-notification" @click="handleClick">
    <div class="notification-content">
      <el-avatar :size="48" :src="avatarUrl" />
      <div class="notification-text">
        <div class="notification-title">{{ senderName }}</div>
        <div class="notification-message">{{ message }}</div>
      </div>
    </div>
    <button class="close-btn" @click.stop="close">✕</button>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const visible = ref(false)
const senderName = ref('')
const message = ref('')
const senderId = ref(null)
const senderAvatar = ref('')

const avatarUrl = computed(() => {
  if (!senderAvatar.value) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  if (senderAvatar.value.startsWith('http')) return senderAvatar.value
  if (senderAvatar.value.startsWith('/uploads/')) {
    return `http://localhost:8080${senderAvatar.value}`
  }
  return senderAvatar.value
})

const show = (data) => {
  console.log('[MessageNotification] 显示通知, data:', data)
  senderName.value = data.senderName || '新消息'
  message.value = data.message || ''
  senderId.value = data.senderId
  senderAvatar.value = data.senderAvatar || ''
  visible.value = true
  console.log('[MessageNotification] 通知已显示, visible:', visible.value)

  // 3秒后自动关闭
  setTimeout(() => {
    close()
  }, 5000)
}

const close = () => {
  visible.value = false
}

const handleClick = () => {
  if (senderId.value) {
    router.push(`/chat/${senderId.value}`)
  }
  close()
}

defineExpose({ show })
</script>

<style scoped>
.message-notification {
  position: fixed;
  top: 80px;
  right: 24px;
  width: 360px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  padding: 16px;
  cursor: pointer;
  z-index: 9999;
  animation: slideIn 0.3s ease;
  border: 2px solid #FF6B35;
}

@keyframes slideIn {
  from {
    transform: translateX(400px);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

.message-notification:hover {
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.2);
  transform: translateY(-2px);
}

.notification-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.notification-text {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-size: 15px;
  font-weight: 700;
  color: #1A1A2E;
  margin-bottom: 4px;
}

.notification-message {
  font-size: 14px;
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.close-btn {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 24px;
  height: 24px;
  border: none;
  background: #F5F5F5;
  border-radius: 50%;
  cursor: pointer;
  font-size: 14px;
  color: #999;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: #FF6B35;
  color: white;
}
</style>
