<template>
  <div class="profile-page page-container">
    <!-- 用户信息卡片 -->
    <div class="profile-header-card">
      <div class="profile-bg-pattern"></div>
      <div class="profile-header-content">
        <div class="avatar-section">
          <el-avatar :size="90" :src="profile.avatar || ''" class="user-avatar">
            <el-icon :size="40"><UserFilled /></el-icon>
          </el-avatar>
          <div class="avatar-decoration"></div>
        </div>
        <div class="user-info">
          <div class="user-name-row">
            <h2 class="user-nickname">{{ profile.nickname || profile.username || '用户' }}</h2>
            <el-tag
              :type="roleTagType"
              effect="dark"
              round
              size="small"
              class="role-tag"
            >
              {{ roleLabel }}
            </el-tag>
          </div>
          <p class="user-bio">{{ profile.bio || '这个人很懒，什么也没留下~' }}</p>
          <div class="user-meta">
            <span class="meta-item">
              <el-icon><Calendar /></el-icon>
              注册于 {{ profile.createTime || '未知' }}
            </span>
            <span v-if="profile.phone" class="meta-item">
              <el-icon><Phone /></el-icon>
              {{ maskPhone(profile.phone) }}
            </span>
            <span v-if="profile.email" class="meta-item">
              <el-icon><Message /></el-icon>
              {{ profile.email }}
            </span>
          </div>
        </div>
        <div class="profile-actions">
          <el-button type="primary" round @click="router.push('/profile/edit')">
            <el-icon><Edit /></el-icon>
            编辑资料
          </el-button>
        </div>
      </div>
    </div>

    <!-- 功能入口网格 -->
    <div class="menu-section">
      <h3 class="menu-section-title">常用功能</h3>
      <div class="menu-grid">
        <div
          v-for="item in menuItems"
          :key="item.path"
          class="menu-card"
          @click="router.push(item.path)"
        >
          <div class="menu-icon-wrapper" :style="{ background: item.gradient }">
            <el-icon :size="26"><component :is="item.icon" /></el-icon>
          </div>
          <div class="menu-info">
            <span class="menu-name">{{ item.name }}</span>
            <span class="menu-desc">{{ item.desc }}</span>
          </div>
          <el-icon class="menu-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div class="quick-section">
      <h3 class="menu-section-title">账号设置</h3>
      <div class="quick-grid">
        <div class="quick-card" @click="router.push('/profile/edit')">
          <el-icon :size="22" class="quick-icon"><Edit /></el-icon>
          <span>编辑资料</span>
        </div>
        <div class="quick-card" @click="router.push('/profile/favorites')">
          <el-icon :size="22" class="quick-icon"><Star /></el-icon>
          <span>我的收藏</span>
        </div>
        <div class="quick-card" @click="router.push('/profile/posts')">
          <el-icon :size="22" class="quick-icon"><ChatDotRound /></el-icon>
          <span>我的帖子</span>
        </div>
        <div class="quick-card" @click="router.push('/profile/reviews')">
          <el-icon :size="22" class="quick-icon"><ChatDotRound /></el-icon>
          <span>我的评价</span>
        </div>
        <div class="quick-card" @click="handleLogout">
          <el-icon :size="22" class="quick-icon logout-icon"><SwitchButton /></el-icon>
          <span>退出登录</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UserFilled } from '@element-plus/icons-vue'
import { getProfile } from '@/api/user'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const profile = ref({})
const loading = ref(false)

// 角色标签
const roleLabel = computed(() => {
  const map = {
    pet_owner: '宠物主',
    service_provider: '服务商',
    admin: '管理员'
  }
  return map[profile.value.role || userStore.role] || '用户'
})

const roleTagType = computed(() => {
  const map = {
    pet_owner: '',
    service_provider: 'success',
    admin: 'danger'
  }
  return map[profile.value.role || userStore.role] || 'info'
})

// 根据角色生成菜单
const menuItems = computed(() => {
  const common = []
  const role = profile.value.role || userStore.role

  if (role === 'pet_owner') {
    common.push(
      {
        name: '我的宠物',
        desc: '管理您的宠物信息',
        icon: 'Chicken',
        path: '/pet/my',
        gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
      },
      {
        name: '我的订单',
        desc: '查看所有订单',
        icon: 'List',
        path: '/order',
        gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
      },
      {
        name: '我的预约',
        desc: '查看预约记录',
        icon: 'Clock',
        path: '/appointment',
        gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
      },
      {
        name: '我的领养',
        desc: '领养申请记录',
        icon: 'MagicStick',
        path: '/adoption/my',
        gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
      }
    )
  }

  if (role === 'service_provider') {
    common.push(
      {
        name: '我的服务',
        desc: '管理发布的服务',
        icon: 'Service',
        path: '/service/my',
        gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
      },
      {
        name: '我的商品',
        desc: '管理发布的商品',
        icon: 'ShoppingBag',
        path: '/product/my',
        gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
      },
      {
        name: '订单管理',
        desc: '处理客户订单',
        icon: 'List',
        path: '/order',
        gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
      },
      {
        name: '预约管理',
        desc: '处理客户预约',
        icon: 'Clock',
        path: '/appointment',
        gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
      }
    )
  }

  if (role === 'admin') {
    common.push(
      {
        name: '管理后台',
        desc: '进入管理面板',
        icon: 'Setting',
        path: '/admin',
        gradient: 'linear-gradient(135deg, #f5576c 0%, #ff6b6b 100%)'
      },
      {
        name: '我的宠物',
        desc: '管理宠物信息',
        icon: 'Chicken',
        path: '/pet/my',
        gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
      },
      {
        name: '我的领养',
        desc: '领养申请记录',
        icon: 'MagicStick',
        path: '/adoption/my',
        gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
      }
    )
  }

  return common
})

// 手机号脱敏
const maskPhone = (phone) => {
  if (!phone || phone.length < 7) return phone
  return phone.replace(/(\d{3})\d{4}(\d+)/, '$1****$2')
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    userStore.logout()
    ElMessage.success('已退出登录')
  } catch {
    // 取消
  }
}

// 加载数据
const loadProfile = async () => {
  loading.value = true
  try {
    const res = await getProfile()
    profile.value = res.data || {}
  } catch (e) {
    // 使用store中的基本信息
    if (userStore.userInfo) {
      profile.value = { ...userStore.userInfo }
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.profile-page {
  padding-bottom: 40px;
}

/* ==================== 顶部用户信息卡片 ==================== */
.profile-header-card {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);
  margin-bottom: 24px;
}

.profile-bg-pattern {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 120px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  opacity: 0.9;
}

.profile-bg-pattern::after {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at 80% 20%, rgba(255,255,255,0.12) 0%, transparent 60%),
              radial-gradient(circle at 20% 80%, rgba(255,255,255,0.08) 0%, transparent 60%);
}

.profile-header-content {
  position: relative;
  display: flex;
  align-items: flex-end;
  gap: 24px;
  padding: 0 32px 28px;
  padding-top: 70px;
}

.avatar-section {
  position: relative;
  flex-shrink: 0;
}

.user-avatar {
  border: 4px solid #fff;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.user-avatar :deep(.el-icon) {
  color: #fff;
}

.avatar-decoration {
  position: absolute;
  bottom: -4px;
  right: -4px;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  border: 3px solid #fff;
}

.user-info {
  flex: 1;
  min-width: 0;
}

.user-name-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.user-nickname {
  font-size: 22px;
  font-weight: 700;
  color: #2d3748;
  margin: 0;
}

.role-tag {
  font-weight: 600;
}

.user-bio {
  font-size: 14px;
  color: #718096;
  margin: 0 0 10px;
  line-height: 1.6;
}

.user-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #a0aec0;
}

.meta-item .el-icon {
  font-size: 15px;
}

.profile-actions {
  flex-shrink: 0;
}

.profile-actions :deep(.el-button) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

/* ==================== 功能入口 ==================== */
.menu-section {
  margin-bottom: 24px;
}

.menu-section-title {
  font-size: 18px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 16px;
  padding-left: 12px;
  border-left: 3px solid;
  border-image: linear-gradient(180deg, #667eea, #764ba2) 1;
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.menu-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.menu-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.2);
}

.menu-icon-wrapper {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.menu-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.menu-name {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
}

.menu-desc {
  font-size: 12px;
  color: #a0aec0;
}

.menu-arrow {
  color: #cbd5e0;
  font-size: 16px;
  transition: all 0.3s ease;
}

.menu-card:hover .menu-arrow {
  color: #667eea;
  transform: translateX(4px);
}

/* ==================== 快捷操作 ==================== */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.quick-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 24px 16px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  color: #4a5568;
}

.quick-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 28px rgba(102, 126, 234, 0.12);
  border-color: rgba(102, 126, 234, 0.15);
}

.quick-icon {
  color: #667eea;
}

.logout-icon {
  color: #f56c6c;
}

/* ==================== 响应式 ==================== */
@media (max-width: 768px) {
  .profile-header-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 60px 20px 24px;
  }

  .user-meta {
    justify-content: center;
  }

  .user-name-row {
    justify-content: center;
  }

  .menu-grid {
    grid-template-columns: 1fr;
  }

  .quick-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
