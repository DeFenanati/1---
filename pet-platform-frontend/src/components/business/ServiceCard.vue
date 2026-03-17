<template>
  <div class="service-card" @click="emit('click', service)">
    <div class="service-card-inner">
      <!-- Cover Image -->
      <div class="service-cover">
        <img
          :src="service.coverImage || defaultCover"
          :alt="service.title"
          class="cover-image"
        />
        <div class="service-type-badge">
          {{ serviceTypeLabel }}
        </div>
      </div>

      <!-- Content -->
      <div class="service-content">
        <h3 class="service-title">{{ service.title }}</h3>
        <p class="service-provider">
          <el-icon :size="14"><User /></el-icon>
          {{ service.providerName || '未知服务商' }}
        </p>

        <!-- Rating -->
        <div class="service-rating">
          <el-rate
            :model-value="service.ratingAvg || 0"
            disabled
            :colors="['#667eea', '#764ba2', '#764ba2']"
            allow-half
            size="small"
          />
          <span class="rating-count">({{ service.ratingCount || 0 }})</span>
        </div>

        <!-- Price -->
        <div class="service-price">
          <span class="price-symbol">¥</span>
          <span class="price-value">{{ service.price || 0 }}</span>
          <span class="price-unit">{{ service.priceUnit || '/次' }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { User } from '@element-plus/icons-vue'

const props = defineProps({
  service: {
    type: Object,
    required: true,
    default: () => ({
      id: 0,
      title: '',
      coverImage: '',
      price: 0,
      priceUnit: '/次',
      ratingAvg: 0,
      ratingCount: 0,
      serviceType: '',
      providerName: '',
    }),
  },
})

const emit = defineEmits(['click'])

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI0MDAiIGhlaWdodD0iMjUwIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjI1MCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBkb21pbmFudC1iYXNlbGluZT0ibWlkZGxlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjMGMwIiBmb250LXNpemU9IjMwIj7mnI3liqE8L3RleHQ+PC9zdmc+'

const serviceTypeLabel = computed(() => {
  const map = {
    grooming: '美容',
    medical: '医疗',
    boarding: '寄养',
    training: '训练',
    walking: '遛宠',
    photography: '摄影',
  }
  return map[props.service.serviceType] || props.service.serviceType || '服务'
})
</script>

<style scoped>
.service-card {
  cursor: pointer;
}

.service-card-inner {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.service-card-inner:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.2);
}

/* Cover */
.service-cover {
  position: relative;
  width: 100%;
  padding-top: 56.25%;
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

.service-card-inner:hover .cover-image {
  transform: scale(1.05);
}

.service-type-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 12px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  backdrop-filter: blur(8px);
}

/* Content */
.service-content {
  padding: 16px;
}

.service-title {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.service-provider {
  font-size: 13px;
  color: #718096;
  margin: 0 0 10px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.service-rating {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 12px;
}

.rating-count {
  font-size: 12px;
  color: #a0aec0;
}

/* Price */
.service-price {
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

.price-unit {
  font-size: 12px;
  color: #a0aec0;
  margin-left: 2px;
}
</style>
