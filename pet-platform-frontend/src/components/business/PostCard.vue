<template>
  <div class="post-card" @click="emit('click', post)">
    <div class="post-card-inner">
      <!-- Author -->
      <div class="post-author">
        <el-avatar :size="40" :src="post.userAvatar || ''">
          <el-icon :size="20"><UserFilled /></el-icon>
        </el-avatar>
        <div class="author-info">
          <span class="author-name">{{ post.userName || '匿名用户' }}</span>
          <span class="post-time">{{ post.createTime || '' }}</span>
        </div>
      </div>

      <!-- Content -->
      <div class="post-content">
        <p class="post-text">{{ contentPreview }}</p>
      </div>

      <!-- Images -->
      <div v-if="displayImages.length > 0" class="post-images">
        <div
          v-for="(img, index) in displayImages"
          :key="index"
          class="post-image-item"
          :class="{ 'more-images': index === 2 && displayImages.length > 3 }"
        >
          <img :src="img" class="post-img" />
          <div
            v-if="index === 2 && displayImages.length > 3"
            class="more-overlay"
          >
            +{{ displayImages.length - 3 }}
          </div>
        </div>
      </div>

      <!-- Tags -->
      <div v-if="post.tags && post.tags.length > 0" class="post-tags">
        <el-tag
          v-for="tag in post.tags"
          :key="tag"
          size="small"
          effect="plain"
          round
          class="post-tag"
        >
          # {{ tag }}
        </el-tag>
      </div>

      <!-- Actions -->
      <div class="post-actions">
        <button
          class="action-item"
          :class="{ active: post.isLiked }"
          @click.stop="emit('like', post)"
        >
          <el-icon :size="18">
            <component :is="post.isLiked ? StarFilled : Star" />
          </el-icon>
          <span>{{ post.likeCount || 0 }}</span>
        </button>
        <button class="action-item" @click.stop="emit('click', post)">
          <el-icon :size="18"><ChatDotRound /></el-icon>
          <span>{{ post.commentCount || 0 }}</span>
        </button>
        <button
          class="action-item"
          :class="{ active: post.isFavorited }"
          @click.stop="emit('favorite', post)"
        >
          <el-icon :size="18">
            <component :is="post.isFavorited ? CollectionTag : Collection" />
          </el-icon>
          <span>{{ post.favoriteCount || 0 }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import {
  UserFilled,
  Star,
  StarFilled,
  ChatDotRound,
  Collection,
  CollectionTag,
} from '@element-plus/icons-vue'

const props = defineProps({
  post: {
    type: Object,
    required: true,
    default: () => ({
      id: 0,
      userName: '',
      userAvatar: '',
      content: '',
      images: [],
      tags: [],
      likeCount: 0,
      commentCount: 0,
      favoriteCount: 0,
      isLiked: false,
      isFavorited: false,
      createTime: '',
    }),
  },
})

const emit = defineEmits(['click', 'like', 'favorite'])

const contentPreview = computed(() => {
  const text = props.post.content || ''
  return text.length > 150 ? text.substring(0, 150) + '...' : text
})

const displayImages = computed(() => {
  let imgs = props.post.images || []
  if (typeof imgs === 'string') {
    imgs = imgs.split(',').filter(s => s.trim())
  }
  return imgs.slice(0, 3)
})
</script>

<style scoped>
.post-card {
  cursor: pointer;
}

.post-card-inner {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  padding: 20px;
  transition: all 0.3s ease;
}

.post-card-inner:hover {
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.1);
  border-color: rgba(102, 126, 234, 0.15);
}

/* Author */
.post-author {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.author-info {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
}

.post-time {
  font-size: 12px;
  color: #a0aec0;
  margin-top: 2px;
}

/* Content */
.post-content {
  margin-bottom: 14px;
}

.post-text {
  font-size: 14px;
  line-height: 1.7;
  color: #4a5568;
  margin: 0;
  word-break: break-all;
}

/* Images */
.post-images {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
}

.post-image-item {
  position: relative;
  flex: 1;
  max-width: 33.333%;
  border-radius: 10px;
  overflow: hidden;
  aspect-ratio: 1;
}

.post-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.post-image-item:hover .post-img {
  transform: scale(1.05);
}

.more-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
  font-size: 20px;
  font-weight: 600;
}

/* Tags */
.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 14px;
}

.post-tag {
  border-color: rgba(102, 126, 234, 0.2);
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

/* Actions */
.post-actions {
  display: flex;
  align-items: center;
  gap: 24px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f5;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #a0aec0;
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.action-item:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

.action-item.active {
  color: #667eea;
}

.action-item.active :deep(.el-icon) {
  color: #667eea;
}
</style>
