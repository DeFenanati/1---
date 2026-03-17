<template>
  <div class="review-item">
    <!-- User Info -->
    <div class="review-header">
      <el-avatar :size="36" :src="review.userAvatar || ''">
        <el-icon :size="18"><UserFilled /></el-icon>
      </el-avatar>
      <div class="review-user-info">
        <span class="review-username">{{ review.userName || '匿名用户' }}</span>
        <div class="review-meta">
          <el-rate
            :model-value="review.rating || 0"
            disabled
            :colors="['#667eea', '#764ba2', '#764ba2']"
            allow-half
            size="small"
          />
          <span class="review-time">{{ review.createTime || '' }}</span>
        </div>
      </div>
    </div>

    <!-- Content -->
    <div class="review-content">
      <p class="review-text">{{ review.content }}</p>
    </div>

    <!-- Images -->
    <div v-if="review.images && review.images.length > 0" class="review-images">
      <div
        v-for="(img, index) in review.images"
        :key="index"
        class="review-image-item"
        @click="handlePreview(img)"
      >
        <img :src="img" class="review-img" />
      </div>
    </div>

    <!-- Merchant Reply -->
    <div v-if="review.reply" class="review-reply">
      <div class="reply-label">
        <el-icon :size="14"><Service /></el-icon>
        商家回复
      </div>
      <p class="reply-content">{{ review.reply }}</p>
    </div>

    <!-- Preview -->
    <el-dialog v-model="previewVisible" title="图片预览" width="600px">
      <img :src="previewUrl" style="width: 100%; border-radius: 8px" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { UserFilled, Service } from '@element-plus/icons-vue'

defineProps({
  review: {
    type: Object,
    required: true,
    default: () => ({
      id: 0,
      userName: '',
      userAvatar: '',
      rating: 0,
      content: '',
      images: [],
      reply: '',
      createTime: '',
    }),
  },
})

const previewVisible = ref(false)
const previewUrl = ref('')

const handlePreview = (url) => {
  previewUrl.value = url
  previewVisible.value = true
}
</script>

<style scoped>
.review-item {
  padding: 20px;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
}

.review-item:hover {
  background: rgba(255, 255, 255, 0.8);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
}

/* Header */
.review-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.review-user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.review-username {
  font-size: 14px;
  font-weight: 600;
  color: #2d3748;
}

.review-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-time {
  font-size: 12px;
  color: #a0aec0;
}

/* Content */
.review-content {
  margin-bottom: 12px;
}

.review-text {
  font-size: 14px;
  line-height: 1.7;
  color: #4a5568;
  margin: 0;
}

/* Images */
.review-images {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.review-image-item {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.review-image-item:hover {
  transform: scale(1.05);
}

.review-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* Reply */
.review-reply {
  background: #f7fafc;
  border-radius: 10px;
  padding: 14px 16px;
  border-left: 3px solid;
  border-image: linear-gradient(180deg, #667eea, #764ba2) 1;
}

.reply-label {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  font-weight: 600;
  color: #667eea;
  margin-bottom: 6px;
}

.reply-content {
  font-size: 13px;
  line-height: 1.7;
  color: #718096;
  margin: 0;
}
</style>
