<template>
  <div class="register-page">
    <!-- 动态背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <!-- 注册卡片 -->
    <div class="register-card">
      <!-- Logo区域 -->
      <div class="register-header">
        <div class="logo-wrapper">
          <div class="logo-icon">
            <el-icon :size="36"><Promotion /></el-icon>
          </div>
        </div>
        <h1 class="platform-title">创建账号</h1>
        <p class="platform-subtitle">加入城市宠物服务生态平台</p>
      </div>

      <!-- 角色选择 -->
      <div class="role-selection">
        <div
          v-for="item in roleOptions"
          :key="item.value"
          class="role-card"
          :class="{ active: registerForm.role === item.value }"
          @click="registerForm.role = item.value"
        >
          <el-icon :size="28" class="role-icon">
            <component :is="item.icon" />
          </el-icon>
          <span class="role-name">{{ item.label }}</span>
          <span class="role-desc">{{ item.desc }}</span>
        </div>
      </div>

      <!-- 注册表单 -->
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        class="register-form"
        @keyup.enter="handleRegister"
      >
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            size="large"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请确认密码"
            size="large"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>

        <div class="form-row">
          <el-form-item prop="nickname" class="form-col">
            <el-input
              v-model="registerForm.nickname"
              placeholder="昵称（可选）"
              size="large"
              :prefix-icon="UserFilled"
              clearable
            />
          </el-form-item>

          <el-form-item prop="phone" class="form-col">
            <el-input
              v-model="registerForm.phone"
              placeholder="手机号（可选）"
              size="large"
              :prefix-icon="Phone"
              clearable
            />
          </el-form-item>
        </div>

        <el-form-item prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="邮箱（可选）"
            size="large"
            :prefix-icon="Message"
            clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="register-btn"
            :loading="loading"
            @click="handleRegister"
          >
            {{ loading ? '注册中...' : '立即注册' }}
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 底部链接 -->
      <div class="register-footer">
        <span class="footer-text">已有账号？</span>
        <router-link to="/login" class="login-link">去登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, Phone, Message } from '@element-plus/icons-vue'
import { register } from '@/api/auth'

const router = useRouter()

const registerFormRef = ref(null)
const loading = ref(false)

const roleOptions = [
  {
    value: 'pet_owner',
    label: '宠物主',
    desc: '寻找优质宠物服务',
    icon: 'House'
  },
  {
    value: 'service_provider',
    label: '服务商',
    desc: '提供专业宠物服务',
    icon: 'Shop'
  }
]

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: '',
  email: '',
  role: 'pet_owner'
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      await register({
        username: registerForm.username,
        password: registerForm.password,
        nickname: registerForm.nickname || undefined,
        phone: registerForm.phone || undefined,
        email: registerForm.email || undefined,
        role: registerForm.role
      })

      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (error) {
      // 错误已由拦截器处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
  padding: 40px 20px;
}

/* 动态背景装饰 */
.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
  animation: float 8s ease-in-out infinite;
}

.circle-1 {
  width: 400px;
  height: 400px;
  top: -100px;
  left: -100px;
  animation-delay: 0s;
}

.circle-2 {
  width: 300px;
  height: 300px;
  bottom: -80px;
  right: -80px;
  animation-delay: 2s;
}

.circle-3 {
  width: 200px;
  height: 200px;
  top: 40%;
  right: 20%;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) scale(1);
  }
  50% {
    transform: translateY(-30px) scale(1.05);
  }
}

/* 注册卡片 */
.register-card {
  width: 480px;
  padding: 40px 36px 32px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  z-index: 1;
  animation: slideUp 0.6s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(40px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Logo区域 */
.register-header {
  text-align: center;
  margin-bottom: 28px;
}

.logo-wrapper {
  display: flex;
  justify-content: center;
  margin-bottom: 14px;
}

.logo-icon {
  width: 64px;
  height: 64px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
}

.platform-title {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 6px;
  letter-spacing: 2px;
}

.platform-subtitle {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.65);
  margin: 0;
}

/* 角色选择 */
.role-selection {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.role-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 16px 12px;
  border-radius: 16px;
  border: 2px solid rgba(255, 255, 255, 0.15);
  background: rgba(255, 255, 255, 0.06);
  cursor: pointer;
  transition: all 0.3s ease;
}

.role-card:hover {
  border-color: rgba(255, 255, 255, 0.3);
  background: rgba(255, 255, 255, 0.12);
}

.role-card.active {
  border-color: #fff;
  background: rgba(255, 255, 255, 0.2);
  box-shadow: 0 4px 20px rgba(255, 255, 255, 0.15);
}

.role-icon {
  color: rgba(255, 255, 255, 0.7);
  transition: color 0.3s ease;
}

.role-card.active .role-icon {
  color: #fff;
}

.role-name {
  font-size: 15px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.85);
}

.role-card.active .role-name {
  color: #fff;
}

.role-desc {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
}

.role-card.active .role-desc {
  color: rgba(255, 255, 255, 0.7);
}

/* 表单样式 */
.register-form {
  margin-bottom: 8px;
}

.form-row {
  display: flex;
  gap: 12px;
}

.form-col {
  flex: 1;
}

.register-form :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.2) inset !important;
  height: 46px;
  transition: all 0.3s ease;
}

.register-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.4) inset !important;
}

.register-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.6) inset !important;
  background: rgba(255, 255, 255, 0.2);
}

.register-form :deep(.el-input__inner) {
  color: #fff;
  font-size: 14px;
}

.register-form :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.5);
}

.register-form :deep(.el-input__prefix .el-icon) {
  color: rgba(255, 255, 255, 0.6);
  font-size: 16px;
}

.register-form :deep(.el-input__suffix .el-icon) {
  color: rgba(255, 255, 255, 0.6);
}

.register-form :deep(.el-form-item__error) {
  color: #ffd0d0;
}

/* 注册按钮 */
.register-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  background: rgba(255, 255, 255, 0.2) !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  color: #fff !important;
  transition: all 0.3s ease;
}

.register-btn:hover {
  background: rgba(255, 255, 255, 0.3) !important;
  border-color: rgba(255, 255, 255, 0.5) !important;
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.register-btn:active {
  transform: translateY(0);
}

/* 底部链接 */
.register-footer {
  text-align: center;
  padding-top: 8px;
}

.footer-text {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.login-link {
  font-size: 14px;
  color: #fff;
  font-weight: 600;
  margin-left: 4px;
  transition: opacity 0.3s ease;
}

.login-link:hover {
  opacity: 0.8;
  text-decoration: underline;
}
</style>
