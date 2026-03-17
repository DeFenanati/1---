<template>
  <header class="app-header">
    <div class="header-inner">
      <!-- Logo -->
      <div class="header-left" @click="router.push('/')">
        <div class="logo-icon">
          <el-icon :size="28"><Opportunity /></el-icon>
        </div>
        <span class="logo-text">PetPlanet</span>
      </div>

      <!-- Navigation Menu -->
      <nav class="header-nav">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: currentRoute === item.path }"
        >
          {{ item.label }}
        </router-link>
      </nav>

      <!-- Right Section -->
      <div class="header-right">
        <!-- Not Logged In -->
        <template v-if="!userStore.isLogin">
          <el-button class="btn-login" @click="router.push('/login')">
            登录
          </el-button>
          <el-button type="primary" class="btn-register" @click="router.push('/register')">
            注册
          </el-button>
        </template>

        <!-- Logged In -->
        <template v-else>
          <!-- Admin Entry -->
          <el-button
            v-if="userStore.role === 'admin'"
            type="warning"
            plain
            size="small"
            class="admin-btn"
            @click="router.push('/admin')"
          >
            <el-icon><Setting /></el-icon>
            管理后台
          </el-button>

          <!-- Service Provider Entry -->
          <el-button
            v-if="userStore.role === 'service_provider'"
            type="success"
            plain
            size="small"
            class="provider-btn"
            @click="router.push('/service/my')"
          >
            <el-icon><Shop /></el-icon>
            服务商中心
          </el-button>

          <!-- User Dropdown -->
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-avatar-wrapper">
              <el-avatar :size="36" :src="userStore.userInfo?.avatar || ''">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.userInfo?.nickname || '用户' }}</span>
              <el-icon class="arrow-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="orders">
                  <el-icon><List /></el-icon>我的订单
                </el-dropdown-item>
                <el-dropdown-item command="pets">
                  <el-icon><Opportunity /></el-icon>我的宠物
                </el-dropdown-item>
                <el-dropdown-item command="favorites">
                  <el-icon><Star /></el-icon>我的收藏
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Opportunity,
  Setting,
  Shop,
  UserFilled,
  ArrowDown,
  User,
  List,
  Star,
  SwitchButton,
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const currentRoute = computed(() => route.path)

const navItems = [
  { label: '首页', path: '/' },
  { label: '服务', path: '/service' },
  { label: '商品', path: '/product' },
  { label: '领养', path: '/adoption' },
  { label: '社区', path: '/community' },
]

const handleCommand = (command) => {
  const routes = {
    profile: '/profile',
    orders: '/order',
    pets: '/pet/my',
    favorites: '/profile/favorites',
  }
  if (command === 'logout') {
    userStore.logout()
    router.push('/')
  } else if (routes[command]) {
    router.push(routes[command])
  }
}
</script>

<style scoped>
.app-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 999;
  height: 70px;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  background: rgba(255, 255, 255, 0.85);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.header-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
}

/* Logo */
.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.header-left:hover {
  transform: scale(1.02);
}

.logo-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.logo-text {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 1px;
}

/* Navigation */
.header-nav {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-item {
  position: relative;
  padding: 8px 20px;
  font-size: 15px;
  font-weight: 500;
  color: #4a5568;
  text-decoration: none;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.nav-item::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 0;
  height: 2px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  transition: width 0.3s ease;
}

.nav-item:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

.nav-item:hover::after,
.nav-item.active::after {
  width: 60%;
}

.nav-item.active {
  color: #667eea;
  font-weight: 600;
}

/* Right Section */
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.btn-login {
  border-color: #667eea;
  color: #667eea;
  border-radius: 20px;
  padding: 8px 24px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.btn-login:hover {
  background: rgba(102, 126, 234, 0.08);
  border-color: #764ba2;
  color: #764ba2;
}

.btn-register {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 20px;
  padding: 8px 24px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.btn-register:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.admin-btn,
.provider-btn {
  border-radius: 20px;
  font-weight: 500;
}

/* User Avatar */
.user-avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px 4px 4px;
  border-radius: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.user-avatar-wrapper:hover {
  background: rgba(102, 126, 234, 0.06);
  border-color: rgba(102, 126, 234, 0.15);
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #4a5568;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.arrow-icon {
  font-size: 12px;
  color: #a0aec0;
  transition: transform 0.3s ease;
}

.user-avatar-wrapper:hover .arrow-icon {
  transform: rotate(180deg);
}

/* Responsive */
@media (max-width: 768px) {
  .header-inner {
    padding: 0 16px;
  }

  .header-nav {
    display: none;
  }

  .logo-text {
    font-size: 18px;
  }
}
</style>
