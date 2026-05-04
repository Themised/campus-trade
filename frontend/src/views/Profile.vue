<template>
  <div class="profile-page">
    <div class="profile-container">
      <div class="profile-header">
        <el-avatar :size="100" :src="user?.avatar" />
        <h2>{{ user?.nickname }}</h2>
        <p class="intro">{{ user?.intro || '这个人很懒，什么都没留下' }}</p>
        <el-button type="primary" icon="ChatDotRound" @click="goChat">聊一聊</el-button>
      </div>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="在售宝贝" name="selling">
          <div class="products-grid">
            <div v-for="product in products" :key="product.id" class="product-card">
              <img :src="getFirstImage(product.images)" />
              <div class="product-info">
                <h3>{{ product.title }}</h3>
                <p class="price">¥{{ product.price }}</p>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="已售出" name="sold">
          <el-empty description="暂无数据" />
        </el-tab-pane>

        <el-tab-pane label="评价" name="reviews">
          <div class="reviews-list">
            <div v-for="review in reviews" :key="review.id" class="review-item">
              <el-rate v-model="review.starRating" disabled />
              <p>{{ review.comment }}</p>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getUserInfo } from '@/api'

const route = useRoute()
const router = useRouter()
const user = ref(null)
const activeTab = ref('selling')
const products = ref([])
const reviews = ref([])

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo(route.params.userId)
    user.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const goChat = () => {
  router.push(`/chat/${route.params.userId}`)
}

const getFirstImage = (images) => {
  try {
    return JSON.parse(images)[0]
  } catch {
    return images
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f8f9fa;
  padding: 24px;
}

.profile-container {
  max-width: 1000px;
  margin: 0 auto;
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.profile-header {
  text-align: center;
  padding-bottom: 32px;
  border-bottom: 1px solid #e2e8f0;
  margin-bottom: 32px;
}

.profile-header h2 {
  margin: 16px 0 8px 0;
  font-size: 28px;
  font-weight: 700;
}

.intro {
  color: #64748b;
  margin-bottom: 20px;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.product-card {
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s;
}

.product-card:hover {
  transform: translateY(-4px);
}

.product-card img {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.product-info {
  padding: 16px;
}

.product-info h3 {
  margin: 0 0 8px 0;
  font-size: 16px;
}

.price {
  color: #f5576c;
  font-weight: 700;
  font-size: 18px;
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.review-item {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
}

.review-item p {
  margin: 12px 0 0 0;
  color: #475569;
}
</style>
