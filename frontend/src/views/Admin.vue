<template>
  <div class="admin-page">
    <div class="admin-header">
      <h1>管理员后台</h1>
      <div class="header-actions">
        <el-button icon="HomeFilled" @click="$router.push('/')">返回首页</el-button>
        <el-button type="danger" icon="SwitchButton" @click="handleLogout">退出登录</el-button>
      </div>
    </div>

    <el-container class="admin-container">
      <el-aside width="220px" class="admin-aside">
        <el-menu :default-active="activeMenu" @select="handleMenuSelect" class="admin-menu">
          <el-menu-item index="dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据统计</span>
          </el-menu-item>
          <el-menu-item index="users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="products">
            <el-icon><Goods /></el-icon>
            <span>物品管理</span>
          </el-menu-item>
          <el-menu-item index="categories">
            <el-icon><Menu /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
          <el-menu-item index="carousels">
            <el-icon><Picture /></el-icon>
            <span>轮播图管理</span>
          </el-menu-item>
          <el-menu-item index="announcements">
            <el-icon><Bell /></el-icon>
            <span>公告管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-main class="admin-main">
        <!-- 数据统计 -->
        <div v-if="activeMenu === 'dashboard'" class="content-section">
          <h2 class="section-title">数据统计</h2>
          <el-row :gutter="20" style="margin-bottom: 20px;">
            <el-col :span="8">
              <el-card shadow="hover">
                <div class="stat-card">
                  <div class="stat-icon user-icon">👥</div>
                  <div class="stat-info">
                    <p class="stat-label">用户总数</p>
                    <p class="stat-value">{{ stats.userCount }}</p>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="hover">
                <div class="stat-card">
                  <div class="stat-icon product-icon">📦</div>
                  <div class="stat-info">
                    <p class="stat-label">商品总数</p>
                    <p class="stat-value">{{ stats.productCount }}</p>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-card shadow="hover">
            <h3>分类统计</h3>
            <div ref="chartRef" style="width: 100%; height: 400px;"></div>
          </el-card>
        </div>

        <!-- 用户管理 -->
        <div v-else-if="activeMenu === 'users'" class="content-section">
          <h2 class="section-title">用户管理</h2>
          <el-table :data="users" stripe style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="用户名" width="150" />
            <el-table-column prop="nickname" label="昵称" width="150" />
            <el-table-column prop="phone" label="手机号" width="150" />
            <el-table-column prop="role" label="角色" width="100">
              <template #default="{ row }">
                <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'">
                  {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'NORMAL' ? 'success' : 'danger'">
                  {{ row.status === 'NORMAL' ? '正常' : '已封禁' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="canPublish" label="发布权限" width="100">
              <template #default="{ row }">
                <el-tag :type="row.canPublish ? 'success' : 'info'">
                  {{ row.canPublish ? '允许' : '禁止' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="300">
              <template #default="{ row }">
                <el-button
                  v-if="row.status === 'NORMAL'"
                  size="small"
                  type="danger"
                  @click="banUser(row.id)"
                >
                  封号
                </el-button>
                <el-button
                  v-else
                  size="small"
                  type="success"
                  @click="unbanUser(row.id)"
                >
                  解封
                </el-button>
                <el-button
                  size="small"
                  :type="row.canPublish ? 'warning' : 'primary'"
                  @click="togglePublish(row.id, !row.canPublish)"
                >
                  {{ row.canPublish ? '禁止发布' : '允许发布' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 物品管理 -->
        <div v-else-if="activeMenu === 'products'" class="content-section">
          <h2 class="section-title">物品管理</h2>
          <el-table :data="products" stripe style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="title" label="物品名称" width="200" />
            <el-table-column prop="price" label="价格" width="100">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'ON_SALE' ? 'success' : 'info'">
                  {{ row.status === 'ON_SALE' ? '在售' : row.status === 'SOLD' ? '已售' : '下架' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="viewCount" label="浏览量" width="100" />
            <el-table-column prop="createTime" label="发布时间" width="180" />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button size="small" type="danger" @click="deleteProduct(row.id)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 分类管理 -->
        <div v-else-if="activeMenu === 'categories'" class="content-section">
          <div class="section-header">
            <h2 class="section-title">分类管理</h2>
            <el-button type="primary" icon="Plus" @click="showCategoryDialog()">添加分类</el-button>
          </div>
          <el-table :data="categories" stripe style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="icon" label="图标" width="100" />
            <el-table-column prop="name" label="分类名称" />
            <el-table-column prop="sort" label="排序" width="100" />
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="showCategoryDialog(row)">
                  编辑
                </el-button>
                <el-button size="small" type="danger" @click="deleteCategory(row.id)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 轮播图管理 -->
        <div v-else-if="activeMenu === 'carousels'" class="content-section">
          <div class="section-header">
            <h2 class="section-title">轮播图管理</h2>
            <el-button type="primary" icon="Plus" @click="showCarouselDialog()">添加轮播图</el-button>
          </div>
          <el-table :data="carousels" stripe style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column label="图片" width="150">
              <template #default="{ row }">
                <el-image :src="row.imageUrl" style="width: 120px; height: 60px;" fit="cover" />
              </template>
            </el-table-column>
            <el-table-column prop="linkUrl" label="跳转链接" />
            <el-table-column prop="sort" label="排序" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status ? 'success' : 'info'">
                  {{ row.status ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="showCarouselDialog(row)">
                  编辑
                </el-button>
                <el-button size="small" type="danger" @click="deleteCarousel(row.id)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 公告管理 -->
        <div v-else-if="activeMenu === 'announcements'" class="content-section">
          <div class="section-header">
            <h2 class="section-title">公告管理</h2>
            <el-button type="primary" icon="Plus" @click="showAnnouncementDialog()">发布公告</el-button>
          </div>
          <el-table :data="announcements" stripe style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="title" label="标题" width="250" />
            <el-table-column prop="content" label="内容" show-overflow-tooltip />
            <el-table-column prop="createTime" label="发布时间" width="180" />
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="showAnnouncementDialog(row)">
                  编辑
                </el-button>
                <el-button size="small" type="danger" @click="deleteAnnouncement(row.id)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-main>
    </el-container>

    <!-- 分类对话框 -->
    <el-dialog
      v-model="categoryDialogVisible"
      :title="categoryForm.id ? '编辑分类' : '添加分类'"
      width="500px"
    >
      <el-form :model="categoryForm" label-width="80px">
        <el-form-item label="分类名称">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="categoryForm.icon" placeholder="请输入图标（如：📱）" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sort" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">保存</el-button>
      </template>
    </el-dialog>

    <!-- 轮播图对话框 -->
    <el-dialog
      v-model="carouselDialogVisible"
      :title="carouselForm.id ? '编辑轮播图' : '添加轮播图'"
      width="500px"
    >
      <el-form :model="carouselForm" label-width="80px">
        <el-form-item label="图片">
          <el-upload
            action="http://localhost:8080/api/upload/image"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleCarouselUpload"
          >
            <el-button size="small" type="primary">点击上传</el-button>
          </el-upload>
          <el-image v-if="carouselForm.imageUrl" :src="carouselForm.imageUrl" style="width: 200px; margin-top: 10px;" />
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="carouselForm.linkUrl" placeholder="请输入跳转链接" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="carouselForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="carouselForm.status" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="carouselDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCarousel">保存</el-button>
      </template>
    </el-dialog>

    <!-- 公告对话框 -->
    <el-dialog
      v-model="announcementDialogVisible"
      :title="announcementForm.id ? '编辑公告' : '发布公告'"
      width="600px"
    >
      <el-form :model="announcementForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="announcementForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="announcementDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAnnouncement">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import axios from 'axios'

const router = useRouter()
const store = useStore()
const activeMenu = ref('dashboard')
const chartRef = ref(null)

// 数据
const stats = ref({ userCount: 0, productCount: 0, categoryStats: {} })
const users = ref([])
const products = ref([])
const categories = ref([])
const carousels = ref([])
const announcements = ref([])

// 对话框
const categoryDialogVisible = ref(false)
const carouselDialogVisible = ref(false)
const announcementDialogVisible = ref(false)

// 表单
const categoryForm = ref({ id: null, name: '', icon: '', sort: 0 })
const carouselForm = ref({ id: null, imageUrl: '', linkUrl: '', sort: 0, status: true })
const announcementForm = ref({ id: null, title: '', content: '' })

const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
})

// 菜单切换
const handleMenuSelect = (index) => {
  activeMenu.value = index
  loadData()
}

// 加载数据
const loadData = async () => {
  try {
    if (activeMenu.value === 'dashboard') {
      const res = await api.get('/admin/statistics')
      stats.value = res.data.data
      renderChart()
    } else if (activeMenu.value === 'users') {
      const res = await api.get('/admin/user/list')
      users.value = res.data.data
    } else if (activeMenu.value === 'products') {
      const res = await api.get('/product/list?page=1&size=100')
      products.value = res.data.data.records
    } else if (activeMenu.value === 'categories') {
      const res = await api.get('/admin/category/list')
      categories.value = res.data.data
    } else if (activeMenu.value === 'carousels') {
      const res = await api.get('/admin/carousel/list')
      carousels.value = res.data.data
    } else if (activeMenu.value === 'announcements') {
      const res = await api.get('/admin/announcement/list')
      announcements.value = res.data.data
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

// 渲染图表
const renderChart = () => {
  if (!chartRef.value) return
  const chart = echarts.init(chartRef.value)
  const data = Object.entries(stats.value.categoryStats || {}).map(([name, value]) => ({
    name,
    value
  }))

  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [
      {
        type: 'pie',
        radius: '60%',
        data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  })
}

// 用户管理
const banUser = async (id) => {
  try {
    await ElMessageBox.confirm('确定要封禁该用户吗？', '提示', { type: 'warning' })
    await api.put(`/admin/user/${id}/ban`)
    ElMessage.success('封禁成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

const unbanUser = async (id) => {
  try {
    await api.put(`/admin/user/${id}/unban`)
    ElMessage.success('解封成功')
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const togglePublish = async (id, canPublish) => {
  try {
    await api.put(`/admin/user/${id}/publish?canPublish=${canPublish}`)
    ElMessage.success('操作成功')
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 物品管理
const deleteProduct = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该物品吗？', '提示', { type: 'warning' })
    await api.delete(`/product/${id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

// 分类管理
const showCategoryDialog = (row) => {
  if (row) {
    categoryForm.value = { ...row }
  } else {
    categoryForm.value = { id: null, name: '', icon: '', sort: 0 }
  }
  categoryDialogVisible.value = true
}

const saveCategory = async () => {
  try {
    if (categoryForm.value.id) {
      await api.put(`/admin/category/${categoryForm.value.id}`, categoryForm.value)
    } else {
      await api.post('/admin/category', categoryForm.value)
    }
    ElMessage.success('保存成功')
    categoryDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteCategory = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该分类吗？', '提示', { type: 'warning' })
    await api.delete(`/admin/category/${id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

// 轮播图管理
const showCarouselDialog = (row) => {
  if (row) {
    carouselForm.value = { ...row }
  } else {
    carouselForm.value = { id: null, imageUrl: '', linkUrl: '', sort: 0, status: true }
  }
  carouselDialogVisible.value = true
}

const handleCarouselUpload = (response) => {
  if (response.code === 200) {
    carouselForm.value.imageUrl = response.data
  }
}

const saveCarousel = async () => {
  try {
    if (carouselForm.value.id) {
      await api.put(`/admin/carousel/${carouselForm.value.id}`, carouselForm.value)
    } else {
      await api.post('/admin/carousel', carouselForm.value)
    }
    ElMessage.success('保存成功')
    carouselDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteCarousel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该轮播图吗？', '提示', { type: 'warning' })
    await api.delete(`/admin/carousel/${id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

// 公告管理
const showAnnouncementDialog = (row) => {
  if (row) {
    announcementForm.value = { ...row }
  } else {
    announcementForm.value = { id: null, title: '', content: '' }
  }
  announcementDialogVisible.value = true
}

const saveAnnouncement = async () => {
  try {
    if (announcementForm.value.id) {
      await api.put(`/admin/announcement/${announcementForm.value.id}`, announcementForm.value)
    } else {
      await api.post('/admin/announcement', announcementForm.value)
    }
    ElMessage.success('保存成功')
    announcementDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteAnnouncement = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该公告吗？', '提示', { type: 'warning' })
    await api.delete(`/admin/announcement/${id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    store.dispatch('logout')
    ElMessage.success('已退出登录')
    router.push('/')
  } catch {}
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.admin-page {
  min-height: 100vh;
  background: #f0f2f5;
}

.admin-header {
  background: white;
  padding: 20px 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #1e293b;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.admin-container {
  height: calc(100vh - 80px);
}

.admin-aside {
  background: white;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
}

.admin-menu {
  border-right: none;
}

.admin-main {
  padding: 24px;
  overflow-y: auto;
}

.content-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.section-title {
  margin: 0 0 20px 0;
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  font-size: 48px;
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
}

.user-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.product-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-info {
  flex: 1;
}

.stat-label {
  margin: 0 0 8px 0;
  color: #64748b;
  font-size: 14px;
}

.stat-value {
  margin: 0;
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
}
</style>
