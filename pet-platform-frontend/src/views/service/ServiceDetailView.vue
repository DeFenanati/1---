<template>
  <div class="service-detail-page">
    <!-- Loading -->
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="10" animated />
    </div>

    <template v-else-if="service">
      <!-- Main Content -->
      <div class="detail-main">
        <!-- Left: Images -->
        <div class="detail-left">
          <div class="main-image-wrapper">
            <img :src="currentImage || service.coverImage || defaultCover" class="main-image" />
          </div>
          <div v-if="allImages.length > 1" class="image-carousel-wrapper">
            <el-carousel height="80px" :autoplay="false" indicator-position="none" arrow="always">
              <el-carousel-item v-for="(group, gi) in imageGroups" :key="gi">
                <div class="thumb-group">
                  <div
                    v-for="(img, index) in group"
                    :key="index"
                    class="thumb-item"
                    :class="{ active: currentImage === img }"
                    @click="currentImage = img"
                  >
                    <img :src="img" class="thumb-img" />
                  </div>
                </div>
              </el-carousel-item>
            </el-carousel>
          </div>
        </div>

        <!-- Right: Info -->
        <div class="detail-right">
          <h1 class="service-title">{{ service.title }}</h1>

          <!-- Price -->
          <div class="price-section">
            <span class="price-symbol">¥</span>
            <span class="price-value">{{ service.price || 0 }}</span>
            <span class="price-unit">{{ service.priceUnit || '/次' }}</span>
          </div>

          <!-- Provider -->
          <div class="provider-info" @click="goToProvider">
            <el-avatar :size="40" :src="service.providerAvatar || ''">
              <el-icon :size="20"><UserFilled /></el-icon>
            </el-avatar>
            <div class="provider-detail">
              <span class="provider-name">{{ service.providerName || '服务商' }}</span>
              <span class="provider-label">服务商</span>
            </div>
            <el-icon class="provider-arrow"><ArrowRight /></el-icon>
          </div>

          <!-- Tags & Info -->
          <div class="info-tags">
            <el-tag v-if="service.serviceType" effect="dark" round class="type-tag">
              {{ serviceTypeLabel }}
            </el-tag>
            <el-tag v-if="service.area" effect="plain" round>
              <el-icon><Location /></el-icon>
              {{ service.area }}
            </el-tag>
            <el-tag v-if="service.duration" effect="plain" round>
              <el-icon><Timer /></el-icon>
              {{ service.duration }}分钟
            </el-tag>
          </div>

          <!-- Rating -->
          <div class="rating-section">
            <StarRating :model-value="service.ratingAvg || 0" :readonly="true" :show-score="true" />
            <span class="review-count">{{ service.ratingCount || 0 }}条评价</span>
          </div>

          <!-- Action Buttons -->
          <div class="action-buttons">
            <el-button type="primary" size="large" class="book-btn" @click="goToBooking">
              <el-icon><Calendar /></el-icon>
              立即预约
            </el-button>
            <el-button size="large" class="fav-btn" :class="{ 'is-fav': isFavorite }" @click="toggleFavorite">
              <el-icon>
                <StarFilled v-if="isFavorite" />
                <Star v-else />
              </el-icon>
              {{ isFavorite ? '已收藏' : '收藏' }}
            </el-button>
          </div>
        </div>
      </div>

      <!-- Description -->
      <GlassCard title="服务详情" class="description-section">
        <div class="description-content" v-html="formattedDescription"></div>
      </GlassCard>

      <!-- Reviews Section -->
      <GlassCard title="用户评价" class="review-section">
        <template #header>
          <div class="review-header">
            <h3 class="glass-card-title">用户评价</h3>
            <span class="review-total">共 {{ reviews.length }} 条</span>
          </div>
        </template>
        <div v-if="reviews.length > 0" class="review-list">
          <ReviewItem
            v-for="review in reviews"
            :key="review.id"
            :review="review"
          />
        </div>
        <EmptyState v-else description="暂无评价" />
      </GlassCard>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  UserFilled, ArrowRight, Location, Timer, Calendar,
  Star, StarFilled
} from '@element-plus/icons-vue'
import { getServiceDetail } from '@/api/service'
import { getReviews } from '@/api/review'
import GlassCard from '@/components/common/GlassCard.vue'
import StarRating from '@/components/common/StarRating.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ReviewItem from '@/components/business/ReviewItem.vue'

const route = useRoute()
const router = useRouter()

const service = ref(null)
const loading = ref(false)
const currentImage = ref('')
const reviews = ref([])
const isFavorite = ref(false)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI2MDAiIGhlaWdodD0iNDAwIj48cmVjdCB3aWR0aD0iNjAwIiBoZWlnaHQ9IjQwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBkb21pbmFudC1iYXNlbGluZT0ibWlkZGxlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjMGMwIiBmb250LXNpemU9IjMwIj7mnI3liqE8L3RleHQ+PC9zdmc+'

const serviceTypeLabel = computed(() => {
  const map = {
    bath: '洗澡', grooming: '美容', boarding: '寄养',
    training: '训练', medical: '医疗', walking: '遛狗',
  }
  return map[service.value?.serviceType] || service.value?.serviceType || '服务'
})

const allImages = computed(() => {
  if (!service.value) return []
  const imgs = []
  if (service.value.coverImage) imgs.push(service.value.coverImage)
  if (service.value.images?.length) {
    service.value.images.forEach(img => {
      if (!imgs.includes(img)) imgs.push(img)
    })
  }
  return imgs
})

const imageGroups = computed(() => {
  const groups = []
  const size = 5
  for (let i = 0; i < allImages.value.length; i += size) {
    groups.push(allImages.value.slice(i, i + size))
  }
  return groups
})

const formattedDescription = computed(() => {
  if (!service.value?.description) return '<p style="color: #a0aec0">暂无详细描述</p>'
  return service.value.description.replace(/\n/g, '<br />')
})

const fetchDetail = async () => {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const res = await getServiceDetail(id)
    service.value = res.data || null
    if (allImages.value.length > 0) {
      currentImage.value = allImages.value[0]
    }
    isFavorite.value = service.value?.isFavorite || false
  } catch (error) {
    ElMessage.error('获取服务详情失败')
  } finally {
    loading.value = false
  }
}

const fetchReviews = async () => {
  try {
    const res = await getReviews({
      targetType: 'service',
      targetId: route.params.id,
    })
    reviews.value = res.data?.records || res.data?.list || res.data || []
  } catch (error) {
    console.error('获取评价失败', error)
  }
}

const goToBooking = () => {
  router.push({ name: 'AppointmentCreate', params: { serviceId: route.params.id } })
}

const goToProvider = () => {
  if (service.value?.providerId) {
    // Navigate to provider profile if route exists
    ElMessage.info('查看服务商主页')
  }
}

const toggleFavorite = () => {
  isFavorite.value = !isFavorite.value
  ElMessage.success(isFavorite.value ? '收藏成功' : '已取消收藏')
}

onMounted(() => {
  fetchDetail()
  fetchReviews()
})
</script>

<style scoped>
.service-detail-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  min-height: calc(100vh - 120px);
}

/* Main Layout */
.detail-main {
  display: flex;
  gap: 32px;
  margin-bottom: 28px;
  padding: 32px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

/* Left: Images */
.detail-left {
  flex: 0 0 480px;
  max-width: 480px;
}

.main-image-wrapper {
  width: 100%;
  padding-top: 66.67%;
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 12px;
}

.main-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-carousel-wrapper {
  margin-top: 4px;
}

.thumb-group {
  display: flex;
  gap: 8px;
  padding: 4px 0;
}

.thumb-item {
  width: 72px;
  height: 72px;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.thumb-item.active {
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.thumb-item:hover {
  border-color: #667eea;
}

.thumb-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* Right: Info */
.detail-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.service-title {
  font-size: 28px;
  font-weight: 700;
  color: #2d3748;
  margin: 0;
  line-height: 1.3;
}

/* Price */
.price-section {
  display: flex;
  align-items: baseline;
  padding: 16px 20px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.08), rgba(118, 75, 162, 0.08));
  border-radius: 12px;
}

.price-symbol {
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.price-value {
  font-size: 36px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1;
}

.price-unit {
  font-size: 14px;
  color: #a0aec0;
  margin-left: 4px;
}

/* Provider */
.provider-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: rgba(248, 250, 252, 0.8);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.provider-info:hover {
  background: rgba(102, 126, 234, 0.06);
}

.provider-detail {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.provider-name {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
}

.provider-label {
  font-size: 12px;
  color: #a0aec0;
}

.provider-arrow {
  color: #cbd5e0;
}

/* Tags */
.info-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.type-tag {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  border: none !important;
}

/* Rating */
.rating-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.review-count {
  font-size: 13px;
  color: #a0aec0;
}

/* Action Buttons */
.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: auto;
}

.book-btn {
  flex: 1;
  height: 48px;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.book-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.fav-btn {
  height: 48px;
  padding: 0 24px;
  border-radius: 24px;
  font-size: 14px;
  font-weight: 500;
  border: 2px solid #e2e8f0;
  color: #718096;
}

.fav-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.fav-btn.is-fav {
  border-color: #f56c6c;
  color: #f56c6c;
  background: rgba(245, 108, 108, 0.05);
}

/* Description */
.description-section {
  margin-bottom: 24px;
}

.description-content {
  font-size: 15px;
  line-height: 1.8;
  color: #4a5568;
}

/* Reviews */
.review-section {
  margin-bottom: 24px;
}

.review-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.review-header .glass-card-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.review-total {
  font-size: 13px;
  color: #a0aec0;
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* Loading */
.loading-wrapper {
  padding: 60px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  border-radius: 16px;
}

/* Responsive */
@media (max-width: 900px) {
  .detail-main {
    flex-direction: column;
  }

  .detail-left {
    flex: none;
    max-width: 100%;
  }
}
</style>
