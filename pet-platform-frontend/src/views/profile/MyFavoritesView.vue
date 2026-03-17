<template>
  <div class="favorites-page page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <el-button text @click="router.back()" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="page-title">我的收藏</h2>
    </div>

    <!-- 收藏内容 -->
    <div class="favorites-card">
      <el-tabs v-model="activeTab" class="favorites-tabs" @tab-change="handleTabChange">
        <el-tab-pane label="服务" name="service">
          <template #label>
            <span class="tab-label">
              <el-icon><Service /></el-icon>
              服务
            </span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="商品" name="product">
          <template #label>
            <span class="tab-label">
              <el-icon><ShoppingBag /></el-icon>
              商品
            </span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="帖子" name="post">
          <template #label>
            <span class="tab-label">
              <el-icon><Document /></el-icon>
              帖子
            </span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="领养" name="adoption">
          <template #label>
            <span class="tab-label">
              <el-icon><MagicStick /></el-icon>
              领养
            </span>
          </template>
        </el-tab-pane>
      </el-tabs>

      <div v-loading="loading" class="favorites-content">
        <!-- 服务收藏 -->
        <template v-if="activeTab === 'service'">
          <div v-if="list.length" class="card-grid service-grid">
            <ServiceCard
              v-for="item in list"
              :key="item.id"
              :service="item"
              @click="router.push(`/service/${item.id}`)"
            />
          </div>
          <EmptyState v-else-if="!loading" description="暂无收藏的服务" />
        </template>

        <!-- 商品收藏 -->
        <template v-if="activeTab === 'product'">
          <div v-if="list.length" class="card-grid product-grid">
            <ProductCard
              v-for="item in list"
              :key="item.id"
              :product="item"
              @click="router.push(`/product/${item.id}`)"
            />
          </div>
          <EmptyState v-else-if="!loading" description="暂无收藏的商品" />
        </template>

        <!-- 帖子收藏 -->
        <template v-if="activeTab === 'post'">
          <div v-if="list.length" class="card-grid post-grid">
            <PostCard
              v-for="item in list"
              :key="item.id"
              :post="item"
              @click="router.push(`/community/post/${item.id}`)"
            />
          </div>
          <EmptyState v-else-if="!loading" description="暂无收藏的帖子" />
        </template>

        <!-- 领养收藏 -->
        <template v-if="activeTab === 'adoption'">
          <div v-if="list.length" class="card-grid adoption-grid">
            <div
              v-for="item in list"
              :key="item.id"
              class="adoption-fav-card"
              @click="router.push(`/adoption/${item.id}`)"
            >
              <div class="adoption-fav-cover">
                <img :src="item.coverImage || item.images?.[0] || defaultCover" :alt="item.petName" />
              </div>
              <div class="adoption-fav-info">
                <h4 class="adoption-fav-name">{{ item.petName || '待领养宠物' }}</h4>
                <p class="adoption-fav-desc">{{ item.description?.substring(0, 40) || '暂无描述' }}</p>
              </div>
            </div>
          </div>
          <EmptyState v-else-if="!loading" description="暂无收藏的领养信息" />
        </template>
      </div>

      <!-- 分页 -->
      <div v-if="total > pageSize" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          background
          @current-change="loadFavorites"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/api/index'
import ServiceCard from '@/components/business/ServiceCard.vue'
import ProductCard from '@/components/business/ProductCard.vue'
import PostCard from '@/components/business/PostCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()

const activeTab = ref('service')
const list = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI0MDAiIGhlaWdodD0iMzAwIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjMwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBkb21pbmFudC1iYXNlbGluZT0ibWlkZGxlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjMGMwIiBmb250LXNpemU9IjMwIj7mlLbol488L3RleHQ+PC9zdmc+'

// 切换tab时重置页码并加载
const handleTabChange = () => {
  currentPage.value = 1
  loadFavorites()
}

// 加载收藏列表
const loadFavorites = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/community/favorite/my', {
      params: {
        type: activeTab.value,
        page: currentPage.value,
        size: pageSize.value
      }
    })
    const data = res.data || {}
    list.value = data.records || data.list || data || []
    total.value = data.total || 0
  } catch (e) {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadFavorites()
})
</script>

<style scoped>
.favorites-page {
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

/* 收藏卡片 */
.favorites-card {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);
  padding: 24px;
}

/* Tabs样式 */
.favorites-tabs :deep(.el-tabs__header) {
  margin-bottom: 24px;
}

.favorites-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
}

.favorites-tabs :deep(.el-tabs__item.is-active) {
  color: #667eea;
}

.favorites-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  height: 3px;
  border-radius: 2px;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 内容区域 */
.favorites-content {
  min-height: 300px;
}

/* 网格布局 */
.card-grid {
  display: grid;
  gap: 20px;
}

.service-grid {
  grid-template-columns: repeat(3, 1fr);
}

.product-grid {
  grid-template-columns: repeat(4, 1fr);
}

.post-grid {
  grid-template-columns: repeat(2, 1fr);
}

.adoption-grid {
  grid-template-columns: repeat(3, 1fr);
}

/* 领养收藏卡片 */
.adoption-fav-card {
  display: flex;
  gap: 14px;
  padding: 14px;
  border-radius: 14px;
  background: #f8f9fd;
  cursor: pointer;
  transition: all 0.3s ease;
}

.adoption-fav-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.12);
  background: #fff;
}

.adoption-fav-cover {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
}

.adoption-fav-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.adoption-fav-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.adoption-fav-name {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 6px;
}

.adoption-fav-desc {
  font-size: 13px;
  color: #a0aec0;
  margin: 0;
  line-height: 1.5;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 24px;
}

/* 响应式 */
@media (max-width: 1024px) {
  .service-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .product-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .service-grid,
  .adoption-grid {
    grid-template-columns: 1fr;
  }
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .post-grid {
    grid-template-columns: 1fr;
  }
  .favorites-card {
    padding: 16px;
  }
}
</style>
