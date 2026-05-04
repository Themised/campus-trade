<template>
  <div class="home-container">
    <!-- Header -->
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <div class="logo-badge">🎒</div>
          <div class="logo-text">
            <span class="logo-main">校园闲置</span>
            <span class="logo-sub">Campus Market</span>
          </div>
        </div>

        <div class="search-wrapper">
          <input
            v-model="searchKeyword"
            type="text"
            class="search-input"
            placeholder="搜索你想要的宝贝..."
            @keyup.enter="handleSearch"
          />
          <button class="search-btn" @click="handleSearch">
            <span class="search-icon">🔍</span>
          </button>
        </div>

        <div class="header-actions">
          <template v-if="isLoggedIn">
            <button v-if="isAdmin" class="action-btn admin-btn" @click="$router.push('/admin')">
              <span>⚙️</span>
              <span>管理</span>
            </button>
            <button class="action-btn publish-btn" @click="$router.push('/publish')">
              <span>➕</span>
              <span>发布</span>
            </button>
            <button class="action-btn" @click="$router.push('/messages')">
              <span>💬</span>
              <span>消息</span>
            </button>
            <button class="action-btn" @click="$router.push('/my')">
              <span>👤</span>
              <span>我的</span>
            </button>
          </template>
          <template v-else>
            <button class="action-btn login-btn" @click="$router.push('/login')">登录</button>
            <button class="action-btn register-btn" @click="$router.push('/register')">注册</button>
          </template>
        </div>
      </div>
    </header>

    <!-- Main Content -->
    <div class="main-content">
      <!-- Carousel -->
      <div class="carousel-section">
        <Carousel :slides="carouselSlides" />
      </div>

      <!-- Categories -->
      <div class="categories-section">
        <div class="section-header-simple">
          <h2 class="section-title-simple">热门分类</h2>
          <div class="title-decoration"></div>
        </div>
        <div class="categories-scroll">
          <div
            v-for="category in categories"
            :key="category.id"
            class="category-item"
            :class="{ active: selectedCategory === category.id }"
            @click="filterByCategory(category.id)"
          >
            <div class="category-icon-wrapper">
              <span class="category-emoji">{{ getCategoryIcon(category.icon) }}</span>
            </div>
            <span class="category-label">{{ category.name }}</span>
          </div>
        </div>
      </div>

      <!-- Products -->
      <div class="products-section">
        <div class="products-header">
          <div class="products-title-group">
            <h2 class="products-title">发现好物</h2>
            <p class="products-subtitle">{{ total }} 件宝贝等你来淘</p>
          </div>
          <div class="sort-tabs">
            <button
              class="sort-tab"
              :class="{ active: sortType === 'latest' }"
              @click="sortType = 'latest'; loadProducts()"
            >
              最新
            </button>
            <button
              class="sort-tab"
              :class="{ active: sortType === 'hot' }"
              @click="sortType = 'hot'; loadProducts()"
            >
              最热
            </button>
          </div>
        </div>

        <div v-loading="loading" class="products-waterfall">
          <div
            v-for="product in products"
            :key="product.id"
            class="product-item"
            @click="$router.push(`/product/${product.id}`)"
          >
            <div class="product-cover">
              <img :src="getFirstImage(product.images)" :alt="product.title" />
              <div v-if="product.bargain" class="bargain-tag">可砍价</div>
            </div>
            <div class="product-details">
              <h3 class="product-name">{{ product.title }}</h3>
              <p class="product-description">{{ product.description }}</p>
              <div class="product-meta">
                <span class="product-price-tag">¥{{ product.price }}</span>
                <span class="product-views-tag">{{ product.viewCount }} 浏览</span>
              </div>
            </div>
          </div>
        </div>

        <div v-if="!loading && products.length === 0" class="empty-state">
          <div class="empty-icon">📦</div>
          <p class="empty-text">暂无商品</p>
        </div>

        <div class="pagination-area">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="loadProducts"
            background
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { getProductList, getCarousels, getCategories } from '@/api'
import Carousel from '@/components/Carousel.vue'

const store = useStore()
const searchKeyword = ref('')
const sortType = ref('latest')
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const loading = ref(false)
const products = ref([])
const carousels = ref([])
const categories = ref([])
const selectedCategory = ref(null)

const isLoggedIn = computed(() => !!store.state.token)
const isAdmin = computed(() => store.state.user?.role === 'ADMIN')

// 转换轮播图数据格式
const carouselSlides = computed(() => {
  return carousels.value.map(item => ({
    image: getCarouselImage(item.imageUrl) || 'https://via.placeholder.com/500x280/FF6B35/FFFFFF?text=校园闲置',
    title: item.title || '校园闲置',
    description: item.description || '发现更多好物'
  }))
})

const loadProducts = async () => {
  loading.value = true
  try {
    const res = await getProductList({
      page: currentPage.value,
      size: pageSize.value,
      categoryId: selectedCategory.value,
      keyword: searchKeyword.value
    })
    products.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadCarousels = async () => {
  try {
    const res = await getCarousels()
    carousels.value = res.data.filter(item => item.status)
  } catch (error) {
    console.error(error)
  }
}

const loadCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const filterByCategory = (categoryId) => {
  // 如果点击的是当前分类，则取消选择
  if (selectedCategory.value === categoryId) {
    selectedCategory.value = null
  } else {
    selectedCategory.value = categoryId
  }
  searchKeyword.value = '' // 清空搜索关键词
  currentPage.value = 1
  loadProducts()
}

const handleSearch = () => {
  selectedCategory.value = null // 清空分类选择
  currentPage.value = 1
  loadProducts()
}

const getCategoryIcon = (icon) => {
  const iconMap = {
    'phone': '📱',
    'laptop': '💻',
    'book': '📚',
    'shirt': '👕',
    'ball': '⚽',
    'home': '🏠',
    'headphone': '🎧',
    'box': '📦'
  }
  return iconMap[icon] || icon
}

const getCarouselImage = (imageUrl) => {
  if (!imageUrl) return ''
  if (imageUrl.startsWith('http')) return imageUrl
  if (imageUrl.startsWith('/uploads/')) {
    return `http://localhost:8080${imageUrl}`
  }
  return imageUrl
}

const getFirstImage = (images) => {
  if (!images) return 'https://via.placeholder.com/400x400?text=No+Image'
  try {
    const arr = JSON.parse(images)
    const img = arr[0] || 'https://via.placeholder.com/400x400?text=No+Image'
    // 如果是相对路径，加上后端地址
    if (img.startsWith('/uploads/')) {
      return `http://localhost:8080${img}`
    }
    return img
  } catch {
    if (images.startsWith('/uploads/')) {
      return `http://localhost:8080${images}`
    }
    return images
  }
}

onMounted(() => {
  loadProducts()
  loadCarousels()
  loadCategories()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;700&family=Fredoka:wght@600;700&display=swap');

:root {
  --primary: #FF6B35;
  --secondary: #FFD23F;
  --accent: #00D9FF;
  --dark: #1A1A2E;
  --light: #F7F7F7;
  --card-bg: #FFFFFF;
}

* {
  box-sizing: border-box;
}

.home-container {
  min-height: 100vh;
  background: linear-gradient(180deg, #FFF5F0 0%, #F7F7F7 100%);
  font-family: 'DM Sans', sans-serif;
}

/* Header */
.header {
  background: #FFFFFF;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  position: sticky;
  top: 0;
  z-index: 1000;
  border-bottom: 3px solid var(--primary);
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  align-items: center;
  gap: 32px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.logo:hover {
  transform: scale(1.05);
}

.logo-badge {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, var(--primary), var(--secondary));
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
  transform: rotate(-5deg);
}

.logo-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.logo-main {
  font-family: 'Fredoka', sans-serif;
  font-size: 22px;
  font-weight: 700;
  color: var(--dark);
  line-height: 1;
  letter-spacing: -0.5px;
}

.logo-sub {
  font-size: 11px;
  font-weight: 500;
  color: #999;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.search-wrapper {
  flex: 1;
  max-width: 560px;
  display: flex;
  background: #F5F5F5;
  border-radius: 24px;
  overflow: hidden;
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

.search-wrapper:focus-within {
  background: white;
  border-color: var(--primary);
  box-shadow: 0 4px 16px rgba(255, 107, 53, 0.15);
}

.search-input {
  flex: 1;
  border: none;
  background: transparent;
  padding: 12px 20px;
  font-size: 15px;
  color: var(--dark);
  outline: none;
  font-family: 'DM Sans', sans-serif;
}

.search-input::placeholder {
  color: #999;
}

.search-btn {
  background: var(--primary);
  border: none;
  padding: 0 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-btn:hover {
  background: #FF5722;
}

.search-icon {
  font-size: 20px;
}

.header-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.action-btn {
  background: transparent;
  border: 2px solid #E5E5E5;
  padding: 10px 18px;
  border-radius: 12px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  color: var(--dark);
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.3s ease;
  font-family: 'DM Sans', sans-serif;
}

.action-btn:hover {
  border-color: var(--primary);
  color: var(--primary);
  transform: translateY(-2px);
}

.action-btn span:first-child {
  font-size: 16px;
}

.publish-btn {
  background: linear-gradient(135deg, #FF6B35, #FF8C42);
  border-color: #FF6B35;
  color: white;
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
}

.publish-btn:hover {
  background: linear-gradient(135deg, #FF5722, #FF7A29);
  border-color: #FF5722;
  color: white;
  box-shadow: 0 6px 16px rgba(255, 107, 53, 0.4);
}

.admin-btn {
  background: #6C63FF;
  border-color: #6C63FF;
  color: white;
}

.admin-btn:hover {
  background: #5A52E0;
  border-color: #5A52E0;
  color: white;
}

.login-btn {
  background: linear-gradient(135deg, #6C63FF, #8B7FFF);
  border-color: #6C63FF;
  color: white;
  box-shadow: 0 4px 12px rgba(108, 99, 255, 0.3);
}

.login-btn:hover {
  background: linear-gradient(135deg, #5A52E0, #7A6FE8);
  border-color: #5A52E0;
  color: white;
  box-shadow: 0 6px 16px rgba(108, 99, 255, 0.4);
}

.register-btn:hover {
  background: #F5F5F5;
}

/* Main Content */
.main-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

/* Carousel */
.carousel-section {
  margin-bottom: 32px;
  margin-left: -24px;
  margin-right: -24px;
  width: calc(100% + 48px);
}

/* Categories */
.categories-section {
  margin-bottom: 40px;
}

.section-header-simple {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.section-title-simple {
  font-family: 'Fredoka', sans-serif;
  font-size: 24px;
  font-weight: 700;
  color: var(--dark);
  margin: 0;
}

.title-decoration {
  flex: 1;
  height: 3px;
  background: linear-gradient(90deg, var(--primary) 0%, transparent 100%);
  border-radius: 2px;
}

.categories-scroll {
  display: flex;
  gap: 16px;
  overflow-x: auto;
  padding: 8px 0;
  scrollbar-width: none;
}

.categories-scroll::-webkit-scrollbar {
  display: none;
}

.category-item {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 20px;
  background: white;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  min-width: 100px;
}

.category-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.category-item.active {
  background: linear-gradient(135deg, var(--primary), var(--secondary));
  border-color: var(--primary);
  box-shadow: 0 8px 20px rgba(255, 107, 53, 0.3);
}

.category-icon-wrapper {
  width: 56px;
  height: 56px;
  background: #FFF5F0;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.category-item.active .category-icon-wrapper {
  background: rgba(255, 255, 255, 0.3);
}

.category-emoji {
  font-size: 28px;
}

.category-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--dark);
  transition: color 0.3s ease;
}

.category-item.active .category-label {
  color: white;
}

/* Products */
.products-section {
  margin-bottom: 40px;
}

.products-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.products-title-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.products-title {
  font-family: 'Fredoka', sans-serif;
  font-size: 28px;
  font-weight: 700;
  color: var(--dark);
  margin: 0;
}

.products-subtitle {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.sort-tabs {
  display: flex;
  gap: 8px;
  background: white;
  padding: 4px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.sort-tab {
  background: transparent;
  border: none;
  padding: 10px 24px;
  border-radius: 10px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  color: #666;
  transition: all 0.3s ease;
  font-family: 'DM Sans', sans-serif;
}

.sort-tab.active {
  background: linear-gradient(135deg, #FF6B35, #FF8C42);
  color: white;
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
  transform: translateY(-2px);
}

.sort-tab:hover:not(.active) {
  background: #F5F5F5;
  color: var(--dark);
}

/* Products Waterfall */
.products-waterfall {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.product-item {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.product-item:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);
}

.product-cover {
  position: relative;
  width: 100%;
  padding-top: 100%;
  background: #F5F5F5;
  overflow: hidden;
}

.product-cover img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.product-item:hover .product-cover img {
  transform: scale(1.1);
}

.bargain-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #FF6B35, #FFD23F);
  color: white;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 700;
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.4);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

.product-details {
  padding: 16px;
}

.product-name {
  font-size: 16px;
  font-weight: 700;
  color: var(--dark);
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
}

.product-description {
  font-size: 13px;
  color: #999;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price-tag {
  font-size: 20px;
  font-weight: 700;
  color: var(--primary);
  font-family: 'Fredoka', sans-serif;
}

.product-views-tag {
  font-size: 12px;
  color: #999;
}

/* Empty State */
.empty-state {
  text-align: center;
  padding: 80px 20px;
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 16px;
  opacity: 0.3;
}

.empty-text {
  font-size: 16px;
  color: #999;
}

/* Pagination */
.pagination-area {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

/* Responsive */
@media (max-width: 768px) {
  .header-content {
    flex-wrap: wrap;
    gap: 16px;
  }

  .search-wrapper {
    order: 3;
    width: 100%;
    max-width: none;
  }

  .header-actions {
    gap: 6px;
  }

  .action-btn span:last-child {
    display: none;
  }

  .action-btn {
    padding: 10px 12px;
  }

  .products-waterfall {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 12px;
  }

  .products-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .categories-scroll {
    gap: 12px;
  }

  .category-item {
    min-width: 80px;
    padding: 12px 16px;
  }

  .category-icon-wrapper {
    width: 48px;
    height: 48px;
  }

  .category-emoji {
    font-size: 24px;
  }
}
</style>
