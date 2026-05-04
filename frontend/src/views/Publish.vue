<template>
  <div class="publish-page">
    <div class="page-header">
      <el-button icon="ArrowLeft" @click="$router.back()">返回</el-button>
      <h1>{{ isEdit ? '编辑商品' : '发布闲置物品' }}</h1>
      <div></div>
    </div>

    <div class="publish-container">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="物品名称" prop="title">
          <el-input v-model="form.title" placeholder="给你的宝贝起个名字" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="物品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            >
              <span>{{ cat.icon }} {{ cat.name }}</span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="物品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="详细描述物品的状态、使用情况等"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="物品图片" prop="images">
          <el-upload
            v-model:file-list="fileList"
            action="http://localhost:8080/api/upload/image"
            list-type="picture-card"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :on-remove="handleRemove"
            :limit="6"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">最多上传6张图片，每张不超过10MB</div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="价格" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0"
            :max="99999"
            :precision="2"
            :step="1"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #64748b;">元</span>
        </el-form-item>

        <el-form-item label="是否砍价" prop="bargain">
          <el-switch v-model="form.bargain" active-text="支持砍价" inactive-text="不支持" />
        </el-form-item>

        <el-form-item label="交易方式">
          <el-tag type="info">校园内线下交易</el-tag>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" @click="handlePublish" :loading="loading">
            {{ isEdit ? '保存修改' : '立即发布' }}
          </el-button>
          <el-button size="large" @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { publishProduct, getCategories, getProductById, updateProduct } from '@/api'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const loading = ref(false)
const categories = ref([])
const fileList = ref([])
const uploadedImages = ref([])

// 判断是否是编辑模式
const isEdit = computed(() => !!route.params.id)
const productId = computed(() => route.params.id)

const form = ref({
  title: '',
  categoryId: null,
  description: '',
  price: 0,
  bargain: false,
  images: ''
})

const rules = {
  title: [{ required: true, message: '请输入物品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  description: [{ required: true, message: '请输入物品描述', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  images: [{ required: true, message: '请至少上传一张图片', trigger: 'change' }]
}

const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    uploadedImages.value.push(response.data)
    form.value.images = JSON.stringify(uploadedImages.value)
  }
}

const handleRemove = (file) => {
  const index = uploadedImages.value.indexOf(file.response?.data)
  if (index > -1) {
    uploadedImages.value.splice(index, 1)
    form.value.images = JSON.stringify(uploadedImages.value)
  }
}

const handlePublish = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (uploadedImages.value.length === 0) {
        ElMessage.error('请至少上传一张图片')
        return
      }

      loading.value = true
      try {
        if (isEdit.value) {
          // 编辑模式
          await updateProduct(productId.value, form.value)
          ElMessage.success('修改成功！')
        } else {
          // 发布模式
          await publishProduct(form.value)
          ElMessage.success('发布成功！')
        }
        router.push('/my')
      } catch (error) {
        ElMessage.error(error.message || (isEdit.value ? '修改失败' : '发布失败'))
      } finally {
        loading.value = false
      }
    }
  })
}

const loadCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch (error) {
    console.error(error)
  }
}

// 加载商品详情（编辑模式）
const loadProductDetail = async () => {
  if (!isEdit.value) return

  loading.value = true
  try {
    const res = await getProductById(productId.value)
    const product = res.data

    form.value = {
      title: product.title,
      categoryId: product.categoryId,
      description: product.description,
      price: product.price,
      bargain: product.bargain,
      images: product.images
    }

    // 解析已有图片
    try {
      const images = JSON.parse(product.images)
      uploadedImages.value = images

      // 构建文件列表用于显示
      fileList.value = images.map((url, index) => ({
        name: `image-${index}`,
        url: url.startsWith('/uploads/') ? `http://localhost:8080${url}` : url,
        response: { data: url }
      }))
    } catch (error) {
      console.error('解析图片失败', error)
    }
  } catch (error) {
    ElMessage.error('加载商品信息失败')
    router.back()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadProductDetail()
})
</script>

<style scoped>
.publish-page {
  min-height: 100vh;
  background: #f8f9fa;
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
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.page-header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #1e293b;
}

.publish-container {
  max-width: 900px;
  margin: 0 auto;
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

:deep(.el-upload--picture-card) {
  width: 120px;
  height: 120px;
  border-radius: 8px;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 120px;
  height: 120px;
  border-radius: 8px;
}
</style>
