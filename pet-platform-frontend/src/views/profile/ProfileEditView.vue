<template>
  <div class="profile-edit-page page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <el-button text @click="router.back()" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="page-title">编辑资料</h2>
    </div>

    <!-- 编辑表单卡片 -->
    <div class="edit-card" v-loading="loading">
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-position="top"
        class="edit-form"
      >
        <!-- 头像 -->
        <el-form-item label="头像" class="avatar-form-item">
          <ImageUpload v-model="form.avatar" :limit="1" />
        </el-form-item>

        <!-- 基础信息 -->
        <div class="form-section-title">基础信息</div>

        <div class="form-row">
          <el-form-item label="昵称" prop="nickname" class="form-col">
            <el-input
              v-model="form.nickname"
              placeholder="请输入昵称"
              maxlength="20"
              show-word-limit
              clearable
            />
          </el-form-item>

          <el-form-item label="性别" prop="gender" class="form-col">
            <el-radio-group v-model="form.gender" class="gender-radio">
              <el-radio-button value="male">
                <el-icon><Male /></el-icon> 男
              </el-radio-button>
              <el-radio-button value="female">
                <el-icon><Female /></el-icon> 女
              </el-radio-button>
              <el-radio-button value="unknown">
                保密
              </el-radio-button>
            </el-radio-group>
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item label="手机号" prop="phone" class="form-col">
            <el-input
              v-model="form.phone"
              placeholder="请输入手机号"
              maxlength="11"
              clearable
            >
              <template #prefix>
                <el-icon><Phone /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="邮箱" prop="email" class="form-col">
            <el-input
              v-model="form.email"
              placeholder="请输入邮箱"
              clearable
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>
        </div>

        <el-form-item label="地址" prop="address">
          <el-input
            v-model="form.address"
            placeholder="请输入地址"
            clearable
          >
            <template #prefix>
              <el-icon><Location /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="个人简介" prop="bio">
          <el-input
            v-model="form.bio"
            type="textarea"
            placeholder="介绍一下自己吧~"
            :rows="4"
            maxlength="200"
            show-word-limit
            resize="none"
          />
        </el-form-item>

        <!-- 操作按钮 -->
        <div class="form-actions">
          <el-button @click="router.back()" size="large" round>取消</el-button>
          <el-button
            type="primary"
            size="large"
            round
            :loading="saving"
            @click="handleSave"
          >
            {{ saving ? '保存中...' : '保存修改' }}
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile } from '@/api/user'
import ImageUpload from '@/components/common/ImageUpload.vue'

const router = useRouter()

const formRef = ref(null)
const loading = ref(false)
const saving = ref(false)

const form = reactive({
  avatar: '',
  nickname: '',
  gender: 'unknown',
  phone: '',
  email: '',
  address: '',
  bio: ''
})

const formRules = {
  nickname: [
    { max: 20, message: '昵称不超过20个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }
  ]
}

const genderIntToStr = (val) => {
  if (val === 1) return 'male'
  if (val === 2) return 'female'
  return 'unknown'
}
const genderStrToInt = (val) => {
  if (val === 'male') return 1
  if (val === 'female') return 2
  return 0
}

// 加载用户资料
const loadProfile = async () => {
  loading.value = true
  try {
    const res = await getProfile()
    const data = res.data || {}
    form.avatar = data.avatar || ''
    form.nickname = data.nickname || ''
    form.gender = genderIntToStr(data.gender)
    form.phone = data.phone || ''
    form.email = data.email || ''
    form.address = data.address || ''
    form.bio = data.bio || ''
  } catch (e) {
    // ignore
  } finally {
    loading.value = false
  }
}

// 保存修改
const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return

    saving.value = true
    try {
      await updateProfile({
        avatar: form.avatar,
        nickname: form.nickname,
        gender: genderStrToInt(form.gender),
        phone: form.phone || undefined,
        email: form.email || undefined,
        address: form.address || undefined,
        bio: form.bio || undefined
      })
      ElMessage.success('资料修改成功')
      router.push('/profile')
    } catch (e) {
      // 错误已由拦截器处理
    } finally {
      saving.value = false
    }
  })
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.profile-edit-page {
  padding-bottom: 40px;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}

.back-btn {
  color: #667eea;
  font-weight: 500;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #2d3748;
  margin: 0;
}

/* 编辑卡片 */
.edit-card {
  max-width: 720px;
  margin: 0 auto;
  padding: 36px 40px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);
}

/* 头像上传 */
.avatar-form-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32px;
}

.avatar-form-item :deep(.el-form-item__label) {
  justify-content: center;
}

/* 分区标题 */
.form-section-title {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f5;
  position: relative;
}

.form-section-title::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 60px;
  height: 2px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 1px;
}

/* 表单行 */
.form-row {
  display: flex;
  gap: 20px;
}

.form-col {
  flex: 1;
}

/* 性别单选 */
.gender-radio {
  width: 100%;
}

.gender-radio :deep(.el-radio-button__inner) {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

/* 表单标签 */
.edit-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #4a5568;
  font-size: 14px;
}

.edit-form :deep(.el-input__wrapper) {
  border-radius: 10px;
}

.edit-form :deep(.el-textarea__inner) {
  border-radius: 10px;
}

/* 操作按钮 */
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f5;
  margin-top: 8px;
}

.form-actions :deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  min-width: 140px;
}

/* 响应式 */
@media (max-width: 768px) {
  .edit-card {
    padding: 24px 20px;
  }

  .form-row {
    flex-direction: column;
    gap: 0;
  }
}
</style>
