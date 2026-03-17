<template>
  <div class="home-page">
    <!-- ==================== Hero区域 ==================== -->
    <section class="hero-section">
      <div class="hero-bg-effects">
        <div class="hero-orb hero-orb-1"></div>
        <div class="hero-orb hero-orb-2"></div>
        <div class="hero-orb hero-orb-3"></div>
        <div class="hero-particles">
          <span v-for="i in 20" :key="i" class="particle" :style="particleStyle(i)"></span>
        </div>
      </div>
      <div class="hero-content">
        <h1 class="hero-title">
          <span class="title-line">城市宠物服务</span>
          <span class="title-line title-highlight">生态平台</span>
        </h1>
        <p class="hero-subtitle">为您的爱宠提供一站式服务 — 洗护美容 / 寄养训练 / 医疗健康 / 领养社区</p>
        <div class="hero-search">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索服务、商品..."
            size="large"
            class="hero-search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button :icon="Search" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
        <div class="hero-actions">
          <el-button type="primary" size="large" class="cta-btn" @click="router.push('/service')">
            <el-icon class="cta-icon"><Compass /></el-icon>
            立即探索
          </el-button>
          <el-button size="large" class="cta-btn-outline" @click="router.push('/community')">
            <el-icon class="cta-icon"><ChatDotSquare /></el-icon>
            进入社区
          </el-button>
        </div>
        <!-- 统计数据 -->
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-num">1000+</span>
            <span class="stat-label">优质服务</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-num">500+</span>
            <span class="stat-label">认证服务商</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-num">10000+</span>
            <span class="stat-label">宠物主信赖</span>
          </div>
        </div>
      </div>
    </section>

    <!-- ==================== 服务分类入口 ==================== -->
    <section class="section category-section">
      <div class="section-container">
        <div class="section-header">
          <h2 class="section-title">
            <el-icon class="title-icon"><Grid /></el-icon>
            服务分类
          </h2>
          <p class="section-desc">选择您需要的宠物服务类型</p>
        </div>
        <div class="category-grid">
          <div
            v-for="cat in categories"
            :key="cat.type"
            class="category-item"
            @click="goServiceList(cat.type)"
          >
            <div class="category-icon-wrapper" :style="{ background: cat.gradient }">
              <el-icon :size="32"><component :is="cat.icon" /></el-icon>
            </div>
            <span class="category-name">{{ cat.name }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- ==================== 热门服务推荐 ==================== -->
    <section class="section service-section">
      <div class="section-container">
        <div class="section-header">
          <div>
            <h2 class="section-title">
              <el-icon class="title-icon"><Star /></el-icon>
              热门服务推荐
            </h2>
            <p class="section-desc">精选优质宠物服务，品质有保障</p>
          </div>
          <router-link to="/service" class="view-more-btn">
            查看更多
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <div v-loading="serviceLoading" class="service-scroll">
          <div v-if="serviceList.length" class="service-grid">
            <ServiceCard
              v-for="item in serviceList"
              :key="item.id"
              :service="item"
              @click="router.push(`/service/${item.id}`)"
            />
          </div>
          <EmptyState v-else-if="!serviceLoading" description="暂无推荐服务" />
        </div>
      </div>
    </section>

    <!-- ==================== 最新领养 ==================== -->
    <section class="section adoption-section">
      <div class="section-container">
        <div class="section-header">
          <div>
            <h2 class="section-title">
              <el-icon class="title-icon"><MagicStick /></el-icon>
              最新领养
            </h2>
            <p class="section-desc">给流浪毛孩子一个温暖的家</p>
          </div>
          <router-link to="/adoption" class="view-more-btn">
            查看更多
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <div v-loading="adoptionLoading" class="adoption-content">
          <div v-if="adoptionList.length" class="adoption-grid">
            <div
              v-for="item in adoptionList"
              :key="item.id"
              class="adoption-card"
              @click="router.push(`/adoption/${item.id}`)"
            >
              <div class="adoption-cover">
                <img :src="item.coverImage || item.images?.[0] || defaultPetCover" :alt="item.petName" />
                <div class="adoption-status-tag" :class="item.status">
                  {{ adoptionStatusText(item.status) }}
                </div>
              </div>
              <div class="adoption-info">
                <h4 class="adoption-pet-name">{{ item.petName || '待领养宠物' }}</h4>
                <div class="adoption-meta">
                  <el-tag size="small" effect="plain" round>{{ item.petType || '未知' }}</el-tag>
                  <el-tag v-if="item.petAge" size="small" effect="plain" round type="info">{{ item.petAge }}</el-tag>
                  <el-tag v-if="item.petGender" size="small" effect="plain" round type="warning">
                    {{ item.petGender === 'male' ? '公' : '母' }}
                  </el-tag>
                </div>
                <p class="adoption-desc">{{ item.description?.substring(0, 60) || '暂无描述' }}{{ item.description?.length > 60 ? '...' : '' }}</p>
              </div>
            </div>
          </div>
          <EmptyState v-else-if="!adoptionLoading" description="暂无领养信息" />
        </div>
      </div>
    </section>

    <!-- ==================== 社区精选 ==================== -->
    <section class="section community-section">
      <div class="section-container">
        <div class="section-header">
          <div>
            <h2 class="section-title">
              <el-icon class="title-icon"><ChatDotSquare /></el-icon>
              社区精选
            </h2>
            <p class="section-desc">和万千宠物主分享养宠趣事</p>
          </div>
          <router-link to="/community" class="view-more-btn">
            查看更多
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <div v-loading="postLoading" class="community-content">
          <div v-if="postList.length" class="post-grid">
            <PostCard
              v-for="item in postList"
              :key="item.id"
              :post="item"
              @click="router.push(`/community/post/${item.id}`)"
            />
          </div>
          <EmptyState v-else-if="!postLoading" description="暂无社区内容" />
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getServiceList } from '@/api/service'
import { getAdoptionList } from '@/api/adoption'
import { getPostList } from '@/api/community'
import ServiceCard from '@/components/business/ServiceCard.vue'
import PostCard from '@/components/business/PostCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()

// 搜索
const searchKeyword = ref('')

// 数据
const serviceList = ref([])
const adoptionList = ref([])
const postList = ref([])

// 加载状态
const serviceLoading = ref(false)
const adoptionLoading = ref(false)
const postLoading = ref(false)

// 默认封面
const defaultPetCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI0MDAiIGhlaWdodD0iMzAwIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjMwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBkb21pbmFudC1iYXNlbGluZT0ibWlkZGxlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjMGMwIiBmb250LXNpemU9IjMwIj7lrr3niak8L3RleHQ+PC9zdmc+'

// 服务分类
const categories = [
  { name: '洗澡', type: 'grooming', icon: 'Brush', gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { name: '美容', type: 'grooming', icon: 'MagicStick', gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { name: '寄养', type: 'boarding', icon: 'House', gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { name: '训练', type: 'training', icon: 'Trophy', gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
  { name: '医疗', type: 'medical', icon: 'FirstAidKit', gradient: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
  { name: '遛狗', type: 'walking', icon: 'Sunrise', gradient: 'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)' }
]

// 粒子样式生成
const particleStyle = (i) => ({
  left: `${Math.random() * 100}%`,
  top: `${Math.random() * 100}%`,
  animationDelay: `${Math.random() * 6}s`,
  animationDuration: `${4 + Math.random() * 4}s`,
  width: `${2 + Math.random() * 4}px`,
  height: `${2 + Math.random() * 4}px`
})

// 领养状态文字
const adoptionStatusText = (status) => {
  const map = {
    available: '待领养',
    pending: '审核中',
    adopted: '已领养',
    closed: '已关闭'
  }
  return map[status] || '待领养'
}

// 搜索处理
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/service', query: { keyword: searchKeyword.value.trim() } })
  }
}

// 跳转服务列表
const goServiceList = (type) => {
  router.push({ path: '/service', query: { serviceType: type } })
}

// 加载数据
const loadServices = async () => {
  serviceLoading.value = true
  try {
    const res = await getServiceList({ page: 1, pageSize: 8 })
    serviceList.value = res.data?.records || res.data?.list || res.data || []
  } catch (e) {
    // ignore
  } finally {
    serviceLoading.value = false
  }
}

const loadAdoptions = async () => {
  adoptionLoading.value = true
  try {
    const res = await getAdoptionList({ page: 1, pageSize: 4 })
    adoptionList.value = res.data?.records || res.data?.list || res.data || []
  } catch (e) {
    // ignore
  } finally {
    adoptionLoading.value = false
  }
}

const loadPosts = async () => {
  postLoading.value = true
  try {
    const res = await getPostList({ page: 1, pageSize: 6 })
    postList.value = res.data?.records || res.data?.list || res.data || []
  } catch (e) {
    // ignore
  } finally {
    postLoading.value = false
  }
}

onMounted(() => {
  loadServices()
  loadAdoptions()
  loadPosts()
})
</script>

<style scoped>
/* ==================== Hero区域 ==================== */
.hero-section {
  position: relative;
  min-height: 560px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  overflow: hidden;
  padding: 80px 20px 60px;
}

.hero-bg-effects {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.hero-orb {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
  animation: orbFloat 10s ease-in-out infinite;
}

.hero-orb-1 {
  width: 500px;
  height: 500px;
  top: -150px;
  right: -100px;
  animation-delay: 0s;
}

.hero-orb-2 {
  width: 350px;
  height: 350px;
  bottom: -100px;
  left: -80px;
  animation-delay: 3s;
}

.hero-orb-3 {
  width: 200px;
  height: 200px;
  top: 30%;
  left: 10%;
  animation-delay: 5s;
  background: rgba(255, 255, 255, 0.04);
}

@keyframes orbFloat {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-30px) rotate(10deg); }
}

.hero-particles {
  position: absolute;
  inset: 0;
}

.particle {
  position: absolute;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  animation: particleFloat 6s ease-in-out infinite;
}

@keyframes particleFloat {
  0%, 100% { transform: translateY(0) scale(1); opacity: 0.3; }
  50% { transform: translateY(-40px) scale(1.5); opacity: 0.8; }
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 700px;
}

.hero-title {
  margin: 0 0 20px;
}

.title-line {
  display: block;
  font-size: 48px;
  font-weight: 800;
  color: #fff;
  letter-spacing: 6px;
  line-height: 1.3;
}

.title-highlight {
  background: linear-gradient(90deg, #fff 0%, rgba(255, 255, 255, 0.7) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.75);
  margin: 0 0 32px;
  letter-spacing: 2px;
  line-height: 1.8;
}

/* 搜索框 */
.hero-search {
  max-width: 520px;
  margin: 0 auto 28px;
}

.hero-search-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(12px);
  border-radius: 16px;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.25) inset !important;
  height: 52px;
}

.hero-search-input :deep(.el-input__inner) {
  color: #fff;
  font-size: 15px;
}

.hero-search-input :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.5);
}

.hero-search-input :deep(.el-input__prefix .el-icon) {
  color: rgba(255, 255, 255, 0.6);
  font-size: 18px;
}

.hero-search-input :deep(.el-input-group__append) {
  background: rgba(255, 255, 255, 0.25);
  border: none;
  box-shadow: none;
  color: #fff;
  border-radius: 0 16px 16px 0;
}

.hero-search-input :deep(.el-input-group__append .el-button) {
  color: #fff;
}

.hero-search-input :deep(.el-input-group__append .el-button:hover) {
  color: #fff;
}

/* CTA按钮 */
.hero-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 40px;
}

.cta-btn {
  height: 48px;
  padding: 0 32px;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  background: rgba(255, 255, 255, 0.2) !important;
  border: 1px solid rgba(255, 255, 255, 0.35) !important;
  color: #fff !important;
  transition: all 0.3s ease;
}

.cta-btn:hover {
  background: rgba(255, 255, 255, 0.3) !important;
  transform: translateY(-3px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
}

.cta-btn-outline {
  height: 48px;
  padding: 0 32px;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  background: transparent !important;
  border: 1px solid rgba(255, 255, 255, 0.35) !important;
  color: #fff !important;
  transition: all 0.3s ease;
}

.cta-btn-outline:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  transform: translateY(-3px);
}

.cta-icon {
  margin-right: 6px;
}

/* 统计数据 */
.hero-stats {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 32px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-num {
  font-size: 26px;
  font-weight: 800;
  color: #fff;
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.65);
  margin-top: 4px;
}

.stat-divider {
  width: 1px;
  height: 36px;
  background: rgba(255, 255, 255, 0.2);
}

/* ==================== 通用Section ==================== */
.section {
  padding: 60px 0;
}

.section-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.section-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 32px;
}

.section-title {
  font-size: 26px;
  font-weight: 700;
  color: #2d3748;
  margin: 0 0 6px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-size: 28px;
}

.section-desc {
  font-size: 14px;
  color: #a0aec0;
  margin: 0;
}

.view-more-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  font-weight: 500;
  color: #667eea;
  padding: 8px 16px;
  border-radius: 10px;
  transition: all 0.3s ease;
  white-space: nowrap;
}

.view-more-btn:hover {
  background: rgba(102, 126, 234, 0.08);
  color: #764ba2;
}

/* ==================== 服务分类 ==================== */
.category-section {
  background: #fff;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 28px 16px;
  border-radius: 18px;
  background: #f8f9fd;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.category-item:hover {
  transform: translateY(-6px);
  background: #fff;
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
}

.category-icon-wrapper {
  width: 64px;
  height: 64px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  transition: transform 0.3s ease;
}

.category-item:hover .category-icon-wrapper {
  transform: scale(1.1);
}

.category-name {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
}

/* ==================== 热门服务 ==================== */
.service-section {
  background: #f8f9fd;
}

.service-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

/* ==================== 领养区域 ==================== */
.adoption-section {
  background: #fff;
}

.adoption-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.adoption-card {
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.adoption-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 48px rgba(102, 126, 234, 0.18);
}

.adoption-cover {
  position: relative;
  width: 100%;
  padding-top: 75%;
  overflow: hidden;
}

.adoption-cover img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.adoption-card:hover .adoption-cover img {
  transform: scale(1.08);
}

.adoption-status-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  backdrop-filter: blur(8px);
}

.adoption-status-tag.available {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.adoption-status-tag.pending {
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
}

.adoption-status-tag.adopted {
  background: linear-gradient(135deg, #a0aec0 0%, #cbd5e0 100%);
}

.adoption-status-tag.closed {
  background: linear-gradient(135deg, #a0aec0 0%, #718096 100%);
}

.adoption-info {
  padding: 16px;
}

.adoption-pet-name {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 10px;
}

.adoption-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 10px;
}

.adoption-meta :deep(.el-tag) {
  border-color: rgba(102, 126, 234, 0.2);
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

.adoption-desc {
  font-size: 13px;
  color: #718096;
  margin: 0;
  line-height: 1.6;
}

/* ==================== 社区精选 ==================== */
.community-section {
  background: #f8f9fd;
  padding-bottom: 80px;
}

.post-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

/* ==================== 响应式 ==================== */
@media (max-width: 1024px) {
  .category-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  .service-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  .adoption-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .title-line {
    font-size: 32px;
  }

  .hero-section {
    min-height: 480px;
    padding: 60px 16px 40px;
  }

  .hero-actions {
    flex-direction: column;
    align-items: center;
  }

  .hero-stats {
    gap: 20px;
  }

  .stat-num {
    font-size: 20px;
  }

  .category-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
  }

  .service-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .adoption-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .post-grid {
    grid-template-columns: 1fr;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}

@media (max-width: 480px) {
  .category-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
  }

  .category-item {
    padding: 18px 10px;
  }

  .category-icon-wrapper {
    width: 48px;
    height: 48px;
    border-radius: 14px;
  }

  .service-grid,
  .adoption-grid {
    grid-template-columns: 1fr;
  }
}
</style>
