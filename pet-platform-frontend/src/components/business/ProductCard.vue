<template>
  <div class="product-card" @click="emit('click', product)">
    <div class="product-card-inner">
      <!-- Cover Image -->
      <div class="product-cover">
        <img
          :src="product.coverImage || product.image || defaultCover"
          :alt="product.name"
          class="cover-image"
        />
        <div v-if="product.discount" class="discount-badge">
          {{ product.discount }}折
        </div>
      </div>

      <!-- Content -->
      <div class="product-content">
        <h3 class="product-name">{{ product.name }}</h3>

        <!-- Price Row -->
        <div class="product-price-row">
          <div class="product-price">
            <span class="price-symbol">¥</span>
            <span class="price-value">{{ product.price || 0 }}</span>
          </div>
          <span v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
            ¥{{ product.originalPrice }}
          </span>
        </div>

        <!-- Stats -->
        <div class="product-stats">
          <div class="stat-item">
            <el-rate
              :model-value="product.ratingAvg || 0"
              disabled
              :colors="['#667eea', '#764ba2', '#764ba2']"
              allow-half
              size="small"
            />
          </div>
          <span class="sales-count">
            已售 {{ product.salesCount || 0 }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  product: {
    type: Object,
    required: true,
    default: () => ({
      id: 0,
      name: '',
      coverImage: '',
      price: 0,
      originalPrice: 0,
      salesCount: 0,
      ratingAvg: 0,
      discount: null,
    }),
  },
})

const emit = defineEmits(['click'])

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI0MDAiIGhlaWdodD0iNDAwIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjQwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBkb21pbmFudC1iYXNlbGluZT0ibWlkZGxlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjMGMwIiBmb250LXNpemU9IjMwIj7llYblk4E8L3RleHQ+PC9zdmc+'
</script>

<style scoped>
.product-card {
  cursor: pointer;
}

.product-card-inner {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.product-card-inner:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.2);
}

/* Cover */
.product-cover {
  position: relative;
  width: 100%;
  padding-top: 100%;
  overflow: hidden;
}

.cover-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.product-card-inner:hover .cover-image {
  transform: scale(1.05);
}

.discount-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 10px;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #f56c6c 0%, #e74c3c 100%);
  border-radius: 20px;
}

/* Content */
.product-content {
  padding: 16px;
}

.product-name {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* Price */
.product-price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 10px;
}

.product-price {
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 14px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.price-value {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1;
}

.original-price {
  font-size: 13px;
  color: #cbd5e0;
  text-decoration: line-through;
}

/* Stats */
.product-stats {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-item {
  display: flex;
  align-items: center;
}

.sales-count {
  font-size: 12px;
  color: #a0aec0;
}
</style>
