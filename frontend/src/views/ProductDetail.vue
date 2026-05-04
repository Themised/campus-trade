<template>
  <div class="product-detail">
    <div class="page-header">
      <el-button icon="ArrowLeft" @click="$router.back()">返回</el-button>
      <h1>商品详情</h1>
      <div></div>
    </div>

    <div class="detail-container" v-if="product">
      <div class="image-section">
        <el-carousel height="500px">
          <el-carousel-item v-for="(img, index) in images" :key="index">
            <img :src="img" :alt="product.title" />
          </el-carousel-item>
        </el-carousel>
      </div>

      <div class="info-section">
        <h1 class="product-title">{{ product.title }}</h1>
        <div class="product-price">¥{{ product.price }}</div>
        <div class="product-tags">
          <el-tag v-if="isSoldOut" type="info" size="large">已售出</el-tag>
          <el-tag v-if="product.bargain && !isSoldOut" type="danger">可砍价</el-tag>
          <el-tag type="info">{{ categoryName }}</el-tag>
        </div>

        <div class="product-description">
          <h3>商品描述</h3>
          <p>{{ product.description }}</p>
        </div>

        <div class="action-buttons" v-if="!isMyProduct">
          <el-button
            type="primary"
            size="large"
            icon="ChatDotRound"
            @click="goChat"
            :disabled="isSoldOut">
            聊一聊
          </el-button>
          <el-button
            type="success"
            size="large"
            icon="ShoppingCart"
            @click="buyNow"
            :disabled="isSoldOut">
            {{ isSoldOut ? '已售出' : '立即购买' }}
          </el-button>
          <el-button
            size="large"
            icon="Star"
            @click="toggleFavorite"
            :disabled="isSoldOut">
            {{ isFavorite ? '已收藏' : '收藏' }}
          </el-button>
        </div>
        <div class="action-buttons" v-else>
          <el-alert
            title="这是您发布的商品"
            type="info"
            :closable="false"
            show-icon />
        </div>
      </div>
    </div>

    <!-- 购买对话框 -->
    <el-dialog v-model="buyDialogVisible" title="确认购买" width="600px" :close-on-click-modal="false">
      <div class="buy-dialog-content">
        <div class="product-summary">
          <div class="summary-item">
            <span class="summary-label">商品名称</span>
            <span class="summary-value">{{ product?.title }}</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">价格</span>
            <span class="summary-price">¥{{ product?.price }}</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">交易方式</span>
            <el-tag type="info" size="small">校园内线下交易</el-tag>
          </div>
        </div>

        <!-- 中文日期时间选择器 -->
        <div class="datetime-section">
          <DateTimePicker v-model="orderForm.meetingTime" />
        </div>

        <!-- 交易地址 -->
        <div class="address-section">
          <div class="section-label">
            <span class="label-icon">📍</span>
            <span class="label-text">约定交易地点</span>
          </div>
          <el-input
            v-model="orderForm.meetingAddress"
            placeholder="请输入校园内具体地点，如：图书馆门口、食堂二楼..."
            maxlength="100"
            show-word-limit
            :rows="2"
            type="textarea"
          />
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="buyDialogVisible = false" size="large">取消</el-button>
          <el-button type="primary" @click="confirmBuy" size="large">确认下单</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { getProductById, createOrder, checkFavorite, addFavorite, removeFavorite } from '@/api'
import DateTimePicker from '@/components/DateTimePicker.vue'

const route = useRoute()
const router = useRouter()
const store = useStore()
const product = ref(null)
const isFavorite = ref(false)
const loading = ref(false)
const buyDialogVisible = ref(false)
const orderForm = ref({
  meetingTime: '',
  meetingAddress: ''
})

// 判断是否是自己的商品
const isMyProduct = computed(() => {
  return store.state.user?.id === product.value?.userId
})

// 判断商品是否已售出
const isSoldOut = computed(() => {
  return product.value?.status === 'SOLD'
})

const images = computed(() => {
  if (!product.value?.images) return []
  try {
    const arr = JSON.parse(product.value.images)
    return arr.map(img => {
      if (img.startsWith('/uploads/')) {
        return `http://localhost:8080${img}`
      }
      return img
    })
  } catch {
    const img = product.value.images
    if (img.startsWith('/uploads/')) {
      return [`http://localhost:8080${img}`]
    }
    return [img]
  }
})

const categoryName = computed(() => '数码产品')

const loadProduct = async () => {
  loading.value = true
  try {
    const res = await getProductById(route.params.id)
    product.value = res.data

    // 检查是否已收藏
    try {
      const favRes = await checkFavorite(route.params.id)
      isFavorite.value = favRes.data
    } catch (error) {
      console.error('检查收藏状态失败', error)
    }
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const goChat = () => {
  router.push(`/chat/${product.value.userId}`)
}

const buyNow = () => {
  orderForm.value = {
    meetingTime: '',
    meetingAddress: ''
  }
  buyDialogVisible.value = true
}

const confirmBuy = async () => {
  if (!orderForm.value.meetingTime || !orderForm.value.meetingAddress) {
    ElMessage.warning('请填写交易时间和地址')
    return
  }

  try {
    await createOrder(product.value.id, orderForm.value)
    ElMessage.success('下单成功！')
    buyDialogVisible.value = false
    router.push('/my')
  } catch (error) {
    ElMessage.error(error.message || '下单失败')
  }
}

const toggleFavorite = async () => {
  try {
    if (isFavorite.value) {
      await removeFavorite(product.value.id)
      ElMessage.success('取消收藏')
      isFavorite.value = false
    } else {
      await addFavorite(product.value.id)
      ElMessage.success('收藏成功')
      isFavorite.value = true
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.product-detail {
  min-height: 100vh;
  background: #f8f9fa;
  padding: 24px;
}

.page-header {
  max-width: 1200px;
  margin: 0 auto 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px 30px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.page-header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #1e293b;
}

.detail-container {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.image-section img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 12px;
}

.product-title {
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 16px;
}

.product-price {
  font-size: 36px;
  font-weight: 700;
  color: #f5576c;
  margin-bottom: 16px;
}

.product-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
}

.product-description {
  margin-bottom: 32px;
}

.product-description h3 {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 12px;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

@media (max-width: 768px) {
  .detail-container {
    grid-template-columns: 1fr;
    padding: 20px;
  }
}

.dialog-price {
  font-size: 24px;
  font-weight: 700;
  color: #f5576c;
}

/* 购买对话框样式 */
.buy-dialog-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.product-summary {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.summary-label {
  font-size: 14px;
  color: #666;
}

.summary-value {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
}

.summary-price {
  font-size: 24px;
  font-weight: 700;
  color: #f5576c;
}

.datetime-section {
  margin: 0;
}

.address-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.section-label {
  display: flex;
  align-items: center;
  gap: 8px;
}

.label-icon {
  font-size: 20px;
}

.label-text {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
