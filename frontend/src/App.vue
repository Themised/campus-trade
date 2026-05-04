<template>
  <div id="app">
    <MessageNotification ref="notificationRef" />
    <router-view />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useStore } from 'vuex'
import { useRoute } from 'vue-router'
import MessageNotification from '@/components/MessageNotification.vue'
import axios from 'axios'

const store = useStore()
const route = useRoute()
const notificationRef = ref(null)
let ws = null

const connectGlobalWebSocket = () => {
  const userId = store.state.user?.id
  console.log('[App.vue] 尝试连接全局WebSocket, userId:', userId)
  if (!userId) {
    console.log('[App.vue] 用户未登录，跳过WebSocket连接')
    return
  }

  // 如果已经在聊天页面，不建立全局连接
  if (route.path.startsWith('/chat/')) {
    console.log('[App.vue] 当前在聊天页面，跳过全局WebSocket连接')
    return
  }

  console.log('[App.vue] 正在连接WebSocket...')
  ws = new WebSocket(`ws://localhost:8080/ws/chat/${userId}`)

  ws.onopen = () => {
    console.log('[App.vue] Global WebSocket connected')
  }

  ws.onmessage = async (event) => {
    console.log('[App.vue] 收到WebSocket消息:', event.data)
    try {
      const msg = JSON.parse(event.data)

      // 忽略在线状态和心跳消息
      if (msg.type === 'ONLINE_STATUS' || msg.type === 'HEARTBEAT') {
        console.log('[App.vue] 忽略系统消息:', msg.type)
        return
      }

      // 收到新消息
      if (msg.senderId && msg.content) {
        console.log('[App.vue] 收到聊天消息, senderId:', msg.senderId, 'content:', msg.content)
        // 如果当前不在对应的聊天页面，显示通知
        if (!route.path.startsWith(`/chat/${msg.senderId}`)) {
          console.log('[App.vue] 不在对应聊天页面，准备显示通知')
          // 获取发送者信息
          try {
            const res = await axios.get(`http://localhost:8080/api/user/info/${msg.senderId}`, {
              headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
            })
            const sender = res.data.data
            console.log('[App.vue] 获取到发送者信息:', sender)

            console.log('[App.vue] 调用通知组件显示通知')
            notificationRef.value?.show({
              senderName: sender.nickname || '新消息',
              message: msg.content,
              senderId: msg.senderId,
              senderAvatar: sender.avatar
            })

            // 播放提示音（可选）
            playNotificationSound()
          } catch (error) {
            console.error('[App.vue] 获取发送者信息失败', error)
          }
        } else {
          console.log('[App.vue] 当前在对应聊天页面，不显示通知')
        }
      }
    } catch (error) {
      console.error('[App.vue] 解析消息失败', error)
    }
  }

  ws.onerror = (error) => {
    console.error('Global WebSocket error', error)
  }

  ws.onclose = () => {
    console.log('Global WebSocket closed')
  }
}

const playNotificationSound = () => {
  // 创建简单的提示音
  try {
    const audioContext = new (window.AudioContext || window.webkitAudioContext)()
    const oscillator = audioContext.createOscillator()
    const gainNode = audioContext.createGain()

    oscillator.connect(gainNode)
    gainNode.connect(audioContext.destination)

    oscillator.frequency.value = 800
    oscillator.type = 'sine'

    gainNode.gain.setValueAtTime(0.3, audioContext.currentTime)
    gainNode.gain.exponentialRampToValueAtTime(0.01, audioContext.currentTime + 0.3)

    oscillator.start(audioContext.currentTime)
    oscillator.stop(audioContext.currentTime + 0.3)
  } catch (error) {
    console.error('播放提示音失败', error)
  }
}

// 监听路由变化
watch(() => route.path, (newPath) => {
  // 如果进入聊天页面，关闭全局WebSocket
  if (newPath.startsWith('/chat/')) {
    if (ws) {
      ws.close()
      ws = null
    }
  } else {
    // 离开聊天页面，重新建立全局连接
    if (!ws && store.state.user?.id) {
      setTimeout(() => {
        connectGlobalWebSocket()
      }, 500)
    }
  }
})

// 监听登录状态
watch(() => store.state.user, (newUser) => {
  if (newUser && !ws && !route.path.startsWith('/chat/')) {
    connectGlobalWebSocket()
  } else if (!newUser && ws) {
    ws.close()
    ws = null
  }
})

onMounted(() => {
  if (store.state.user?.id && !route.path.startsWith('/chat/')) {
    connectGlobalWebSocket()
  }
})

onUnmounted(() => {
  if (ws) {
    ws.close()
  }
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
  min-height: 100vh;
  background: #f5f5f5;
}
</style>
