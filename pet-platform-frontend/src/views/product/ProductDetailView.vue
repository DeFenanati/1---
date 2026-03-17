<template>
  <div class="product-detail-page">
    <!-- Loading -->
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="10" animated />
    </div>

    <template v-else-if="product">
      <!-- Main Content -->
      <div class="detail-main">
        <!-- Left: Images -->
        <div class="detail-left">
          <div class="main-image-wrapper">
            <img :src="currentImage || product.coverImage || defaultCover" class="main-image" />
            <div v-if="product.discount" class="discount-badge">{{ product.discount }}折</div>
          </div>
          <div v-if="allImages.length > 1" class="image-thumbs">
            <div
              v-for="(img, index) in allImages"
              :key="index"
              class="thumb-item"
              :class="{ active: currentImage === img }"
              @click="currentImage = img"
            >
              <img :src="img" class="thumb-img" />
            </div>
          </div>
        </div>

        <!-- Right: Info -->
        <div class="detail-right">
          <h1 class="product-name">{{ product.name }}</h1>

          <!-- Price -->
          <div class="price-section">
            <div class="price-main">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ product.price || 0 }}</span>
            </div>
            <span
              v-if="product.originalPrice && product.originalPrice > product.price"
              class="original-price"
            >
              ¥{{ product.originalPrice }}
            </span>
          </div>

          <!-- Stats -->
          <div class="stats-row">
            <div class="stat-item">
              <span class="stat-label">库存</span>
              <span class="stat-value">{{ product.stock ?? '-' }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">销量</span>
              <span class="stat-value">{{ product.salesCount || 0 }}</span>
            </div>
          </div>

          <!-- Provider -->
          <div class="provider-info">
            <el-avatar :size="40" :src="product.providerAvatar || ''">
              <el-icon :size="20"><UserFilled /></el-icon>
            </el-avatar>
            <div class="provider-detail">
              <span class="provider-name">{{ product.providerName || '商家' }}</span>
              <span class="provider-label">商家</span>
            </div>
          </div>

          <!-- Rating -->
          <div class="rating-section">
            <StarRating :model-value="product.ratingAvg || 0" :readonly="true" :show-score="true" />
            <span class="review-count">{{ product.ratingCount || 0 }}条评价</span>
          </div>

          <!-- Quantity -->
          <div class="quantity-section">
            <span class="quantity-label">购买数量</span>
            <el-input-number
              v-model="quantity"
              :min="1"
              :max="product.stock || 999"
              size="default"
            />
          </div>

          <!-- Action Buttons -->
          <div class="action-buttons">
            <el-button type="primary" size="large" class="buy-btn" @click="handleBuy">
              <el-icon><ShoppingCart /></el-icon>
              立即购买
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
      <GlassCard title="商品详情" class="description-section">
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
import { UserFilled, ShoppingCart, Star, StarFilled } from '@element-plus/icons-vue'
import { getProductDetail } from '@/api/product'
import { getReviews } from '@/api/review'
import { createOrder } from '@/api/order'
import GlassCard from '@/components/common/GlassCard.vue'
import StarRating from '@/components/common/StarRating.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ReviewItem from '@/components/business/ReviewItem.vue'

const route = useRoute()
const router = useRouter()

const product = ref(null)
const loading = ref(false)
const currentImage = ref('')
const reviews = ref([])
const quantity = ref(1)
const isFavorite = ref(false)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI2MDAiIGhlaWdodD0iNjAwIj48cmVjdCB3aWR0aD0iNjAwIiBoZWlnaHQ9IjYwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBkb21pbmFudC1iYXNlbGluZT0ibWlkZGxlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjMGMwIiBmb250LXNpemU9IjMwIj7llYblk4E8L3RleHQ+PC9zdmc+'

const allImages = computed(() => {
  if (!product.value) return []
  const imgs = []
  if (product.value.coverImage) imgs.push(product.value.coverImage)
  if (product.value.images?.length) {
    product.value.images.forEach(img => {
      if (!imgs.includes(img)) imgs.push(img)
    })
  }
  return imgs
})

const formattedDescription = computed(() => {
  if (!product.value?.description) return '<p style="color: #a0aec0">暂无商品描述</p>'
  return product.value.description.replace(/\n/g, '<br />')
})

const fetchDetail = async () => {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const res = await getProductDetail(id)
    product.value = res.data || null
    if (allImages.value.length > 0) {
      currentImage.value = allImages.value[0]
    }
    isFavorite.value = product.value?.isFavorite || false
  } catch (error) {
    ElMessage.error('获取商品详情失败')
  } finally {
    loading.value = false
  }
}

const fetchReviews = async () => {
  try {
    const res = await getReviews({
      targetType: 'product',
      targetId: route.params.id,
    })
    reviews.value = res.data?.records || res.data?.list || res.data || []
  } catch (error) {
    console.error('获取评价失败', error)
  }
}

const handleBuy = async () => {
  try {
    const res = await createOrder({
      type: 'product',
      targetId: product.value.id,
      quantity: quantity.value,
    })
    ElMessage.success('订单创建成功')
    const orderId = res.data?.id || res.data?.orderId
    if (orderId) {
      router.push({ name: 'Payment', params: { id: orderId } })
    } else {
      router.push({ name: 'OrderList' })
    }
  } catch (error) {
    ElMessage.error('创建订单失败')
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
.product-detail-page {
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
  flex: 0 0 460px;
  max-width: 460px;
}

.main-image-wrapper {
  position: relative;
  width: 100%;
  padding-top: 100%;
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

.discount-badge {
  position: absolute;
  top: 16px;
  right: 16px;
  padding: 6px 14px;
  font-size: 14px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #f56c6c 0%, #e74c3c 100%);
  border-radius: 20px;
}

.image-thumbs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.thumb-item {
  width: 72px;
  height: 72px;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.3s ease;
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

.product-name {
  font-size: 26px;
  font-weight: 700;
  color: #2d3748;
  margin: 0;
  line-height: 1.3;
}

/* Price */
.price-section {
  display: flex;
  align-items: baseline;
  gap: 12px;
  padding: 16px 20px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.08), rgba(118, 75, 162, 0.08));
  border-radius: 12px;
}

.price-main {
  display: flex;
  align-items: baseline;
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

.original-price {
  font-size: 16px;
  color: #cbd5e0;
  text-decoration: line-through;
}

/* Stats */
.stats-row {
  display: flex;
  gap: 32px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-label {
  font-size: 12px;
  color: #a0aec0;
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
}

/* Provider */
.provider-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: rgba(248, 250, 252, 0.8);
  border-radius: 12px;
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

/* Quantity */
.quantity-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.quantity-label {
  font-size: 14px;
  font-weight: 500;
  color: #4a5568;
}

/* Action Buttons */
.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: auto;
}

.buy-btn {
  flex: 1;
  height: 48px;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.buy-btn:hover {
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
