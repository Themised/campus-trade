<template>
  <div class="my-page">
    <div class="page-header">
      <el-button icon="ArrowLeft" @click="$router.push('/')">返回首页</el-button>
      <h1>个人中心</h1>
      <el-button type="danger" icon="SwitchButton" @click="handleLogout">退出登录</el-button>
    </div>

    <div class="my-container">
      <div class="profile-header">
        <el-avatar :size="80" :src="userAvatar" />
        <div class="user-info">
          <h2>{{ user?.nickname }}</h2>
          <p>@{{ user?.username }}</p>
        </div>
        <el-button type="primary" icon="Edit" @click="$router.push('/edit-profile')">
          编辑资料
        </el-button>
      </div>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="我的发布" name="published">
          <div v-loading="loading" class="products-grid">
            <div v-for="product in onSaleProducts" :key="product.id" class="product-card">
              <img :src="getFirstImage(product.images)" />
              <div class="product-info">
                <h3>{{ product.title }}</h3>
                <p class="price">¥{{ product.price }}</p>
                <div class="product-actions">
                  <el-button size="small" type="primary" @click="editProduct(product.id)">编辑</el-button>
                  <el-button size="small" @click="viewProduct(product.id)">查看</el-button>
                  <el-button size="small" type="danger" @click="handleDelete(product.id)">删除</el-button>
                </div>
              </div>
            </div>
            <el-empty v-if="!loading && onSaleProducts.length === 0" description="暂无发布" />
          </div>
        </el-tab-pane>

        <el-tab-pane label="已售出" name="sold">
          <div v-loading="loading" class="products-grid">
            <div v-for="product in soldProducts" :key="product.id" class="product-card">
              <img :src="getFirstImage(product.images)" />
              <div class="product-info">
                <h3>{{ product.title }}</h3>
                <p class="price">¥{{ product.price }}</p>
                <el-tag type="info" size="small">已售出</el-tag>
                <div class="product-actions" style="margin-top: 8px;">
                  <el-button size="small" @click="viewProduct(product.id)">查看</el-button>
                  <el-button size="small" type="danger" @click="handleDelete(product.id)">删除</el-button>
                </div>
              </div>
            </div>
            <el-empty v-if="!loading && soldProducts.length === 0" description="暂无已售商品" />
          </div>
        </el-tab-pane>

        <el-tab-pane label="我的订单" name="orders">
          <div v-loading="ordersLoading" class="orders-list">
            <el-card v-for="order in orders" :key="order.id" class="order-card" shadow="hover">
              <div class="order-header">
                <span class="order-id">订单号：{{ order.id }}</span>
                <el-tag :type="getOrderStatusType(order.status)">
                  {{ getOrderStatusText(order.status) }}
                </el-tag>
              </div>
              <div class="order-content">
                <el-image
                  :src="getFirstImage(order.product?.images)"
                  style="width: 100px; height: 100px; border-radius: 8px;"
                  fit="cover"
                />
                <div class="order-info">
                  <h4>{{ order.product?.title }}</h4>
                  <p class="order-price">¥{{ order.product?.price }}</p>
                  <p class="order-time">下单时间：{{ formatTime(order.createTime) }}</p>
                </div>
              </div>
              <div class="order-actions">
                <el-button
                  v-if="order.status === 'PENDING'"
                  type="success"
                  size="small"
                  @click="completeOrder(order.id)"
                >
                  确认收货
                </el-button>
                <el-button
                  v-if="order.status === 'COMPLETED' && !order.evaluated"
                  type="primary"
                  size="small"
                  @click="showEvaluateDialog(order)"
                >
                  评价
                </el-button>
              </div>
            </el-card>
            <el-empty v-if="!ordersLoading && orders.length === 0" description="暂无订单" />
          </div>
        </el-tab-pane>

        <el-tab-pane label="我的收藏" name="favorites">
          <div v-loading="favoritesLoading" class="products-grid">
            <div v-for="product in favorites" :key="product.id" class="product-card" @click="$router.push(`/product/${product.id}`)">
              <img :src="getFirstImage(product.images)" />
              <div class="product-info">
                <h3>{{ product.title }}</h3>
                <p class="price">¥{{ product.price }}</p>
              </div>
            </div>
            <el-empty v-if="!favoritesLoading && favorites.length === 0" description="暂无收藏" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 评价对话框 -->
    <el-dialog v-model="evaluateDialogVisible" title="评价订单" width="500px">
      <el-form :model="evaluateForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="evaluateForm.starRating" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="evaluateForm.comment"
            type="textarea"
            :rows="4"
            placeholder="说说你的购买体验吧"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEvaluation">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserProducts, deleteProduct, getFavorites } from '@/api'
import axios from 'axios'

const store = useStore()
const router = useRouter()
const user = ref(store.state.user)
const activeTab = ref('published')
const myProducts = ref([])
const loading = ref(false)
const orders = ref([])
const ordersLoading = ref(false)
const favorites = ref([])
const favoritesLoading = ref(false)
const evaluateDialogVisible = ref(false)
const evaluateForm = ref({
  orderId: null,
  starRating: 5,
  comment: ''
})
const currentOrder = ref(null)

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
})

const userAvatar = computed(() => {
  const avatar = user.value?.avatar
  console.log('My.vue - user.value:', user.value)
  console.log('My.vue - avatar:', avatar)

  if (!avatar) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/uploads/')) {
    return `http://localhost:8080${avatar}`
  }
  return avatar
})

const getFirstImage = (images) => {
  try {
    const arr = JSON.parse(images)
    const img = arr[0] || 'https://via.placeholder.com/400x400?text=No+Image'
    if (img.startsWith('/uploads/')) {
      return `http://localhost:8080${img}`
    }
    return img
  } catch {
    return 'https://via.placeholder.com/400x400?text=No+Image'
  }
}

// 计算在售商品
const onSaleProducts = computed(() => {
  return myProducts.value.filter(p => p.status === 'ON_SALE')
})

// 计算已售出商品
const soldProducts = computed(() => {
  return myProducts.value.filter(p => p.status === 'SOLD')
})

const loadMyProducts = async () => {
  if (!user.value?.id) return
  loading.value = true
  try {
    const res = await getUserProducts(user.value.id, { page: 1, size: 100 })
    myProducts.value = res.data.records || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadOrders = async () => {
  ordersLoading.value = true
  try {
    const res = await api.get('/order/buyer')
    const orderList = res.data.data || []

    // 加载每个订单的商品信息
    for (let order of orderList) {
      const productRes = await api.get(`/product/${order.productId}`)
      order.product = productRes.data.data

      // 检查是否已评价
      try {
        const evalRes = await api.get(`/evaluation/order/${order.id}`)
        order.evaluated = !!evalRes.data.data
      } catch {
        order.evaluated = false
      }
    }

    orders.value = orderList
  } catch (error) {
    console.error(error)
  } finally {
    ordersLoading.value = false
  }
}

const loadFavorites = async () => {
  favoritesLoading.value = true
  try {
    const res = await getFavorites({ page: 1, size: 100 })
    favorites.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    favoritesLoading.value = false
  }
}

const completeOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('确认已收到商品？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await api.put(`/order/${orderId}/complete`)
    ElMessage.success('确认收货成功')
    loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const showEvaluateDialog = (order) => {
  currentOrder.value = order
  evaluateForm.value = {
    orderId: order.id,
    starRating: 5,
    comment: ''
  }
  evaluateDialogVisible.value = true
}

const submitEvaluation = async () => {
  if (!evaluateForm.value.comment.trim()) {
    ElMessage.warning('请填写评价内容')
    return
  }

  try {
    await api.post('/evaluation/create', {
      orderId: evaluateForm.value.orderId,
      evaluatedId: currentOrder.value.sellerId,
      starRating: evaluateForm.value.starRating,
      comment: evaluateForm.value.comment
    })
    ElMessage.success('评价成功')
    evaluateDialogVisible.value = false
    loadOrders()
  } catch (error) {
    ElMessage.error('评价失败')
  }
}

const getOrderStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'COMPLETED': 'success',
    'CANCELLED': 'info'
  }
  return map[status] || 'info'
}

const getOrderStatusText = (status) => {
  const map = {
    'PENDING': '待交易',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const editProduct = (id) => {
  router.push(`/publish/${id}`)
}

const viewProduct = (id) => {
  router.push(`/product/${id}`)
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteProduct(id)
    ElMessage.success('删除成功')
    loadMyProducts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    store.dispatch('logout')
    ElMessage.success('已退出登录')
    router.push('/')
  } catch {
    // 用户取消
  }
}

watch(activeTab, (newVal) => {
  if (newVal === 'orders') {
    loadOrders()
  } else if (newVal === 'favorites') {
    loadFavorites()
  }
})

watch(() => store.state.user, (newUser) => {
  user.value = newUser
}, { deep: true })

onMounted(() => {
  loadMyProducts()
})
</script>

<style scoped>
.my-page {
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

.my-container {
  max-width: 1200px;
  margin: 0 auto;
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 40px;
  padding-bottom: 24px;
  border-bottom: 1px solid #e2e8f0;
}

.user-info {
  flex: 1;
}

.user-info h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
}

.user-info p {
  margin: 0;
  color: #64748b;
  font-size: 14px;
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
  margin-bottom: 12px;
}

.product-actions {
  display: flex;
  gap: 8px;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  border-radius: 12px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e2e8f0;
}

.order-id {
  font-size: 14px;
  color: #64748b;
}

.order-content {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.order-info {
  flex: 1;
}

.order-info h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #1e293b;
}

.order-price {
  font-size: 18px;
  font-weight: 700;
  color: #f5576c;
  margin: 8px 0;
}

.order-time {
  font-size: 12px;
  color: #94a3b8;
  margin: 0;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
