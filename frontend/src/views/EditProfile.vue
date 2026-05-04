<template>
  <div class="edit-profile-page">
    <div class="page-header">
      <el-button icon="ArrowLeft" @click="$router.back()">返回</el-button>
      <h1>编辑个人资料</h1>
      <div></div>
    </div>

    <div class="edit-container">
      <el-form :model="form" label-width="100px" class="profile-form">
        <el-form-item label="头像">
          <div class="avatar-upload">
            <el-avatar :size="100" :src="avatarUrl" />
            <el-upload
              action="http://localhost:8080/api/upload/image"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              accept="image/*"
            >
              <el-button size="small" type="primary" style="margin-left: 20px;">更换头像</el-button>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>

        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>

        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>

        <el-form-item label="个人简介">
          <el-input
            v-model="form.intro"
            type="textarea"
            :rows="4"
            placeholder="介绍一下自己吧"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSave">保存修改</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { updateUser } from '@/api'

const store = useStore()
const router = useRouter()

const form = ref({
  nickname: '',
  phone: '',
  email: '',
  intro: '',
  avatar: ''
})

const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

const avatarUrl = computed(() => {
  const avatar = form.value.avatar
  console.log('EditProfile.vue - form.value:', form.value)
  console.log('EditProfile.vue - avatar:', avatar)

  if (!avatar) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/uploads/')) {
    return `http://localhost:8080${avatar}`
  }
  return avatar
})

const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    form.value.avatar = response.data
    ElMessage.success('头像上传成功')
  }
}

const handleSave = async () => {
  try {
    const res = await updateUser(form.value)
    // 使用后端返回的完整用户信息更新store
    if (res.data) {
      store.commit('SET_USER', res.data)
    }
    ElMessage.success('保存成功')
    router.back()
  } catch (error) {
    ElMessage.error(error.message || '保存失败')
  }
}

onMounted(() => {
  const user = store.state.user
  if (user) {
    form.value = {
      nickname: user.nickname || '',
      phone: user.phone || '',
      email: user.email || '',
      intro: user.intro || '',
      avatar: user.avatar || '/uploads/default-avatar.png'
    }
  }
})
</script>

<style scoped>
.edit-profile-page {
  min-height: 100vh;
  background: #f8f9fa;
  padding: 24px;
}

.page-header {
  max-width: 800px;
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

.edit-container {
  max-width: 800px;
  margin: 0 auto;
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.profile-form {
  max-width: 600px;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 20px;
}
</style>
