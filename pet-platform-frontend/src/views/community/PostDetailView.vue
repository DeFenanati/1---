<template>
  <div class="post-detail-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <el-button class="back-btn" text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回社区
        </el-button>
      </div>
    </div>

    <div v-loading="loading" class="container">
      <!-- Post Content -->
      <GlassCard v-if="post.id" class="post-card" :hoverable="false">
        <!-- Author -->
        <div class="post-author">
          <el-avatar :size="48" :src="post.userAvatar || ''">
            <el-icon :size="24"><UserFilled /></el-icon>
          </el-avatar>
          <div class="author-info">
            <span class="author-name">{{ post.userName || '匿名用户' }}</span>
            <span class="post-time">{{ post.createTime || '' }}</span>
          </div>
        </div>

        <!-- Title -->
        <h1 v-if="post.title" class="post-title">{{ post.title }}</h1>

        <!-- Content -->
        <div class="post-content">
          <p class="content-text">{{ post.content }}</p>
        </div>

        <!-- Images Grid -->
        <div v-if="post.images && post.images.length > 0" class="post-images">
          <div
            v-for="(img, index) in post.images"
            :key="index"
            class="image-item"
            :class="imageGridClass"
            @click="previewImage(index)"
          >
            <img :src="img" />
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

        <!-- Action Bar -->
        <div class="action-bar">
          <button class="action-item" :class="{ active: post.isLiked }" @click="handleLike">
            <el-icon :size="20">
              <component :is="post.isLiked ? StarFilled : Star" />
            </el-icon>
            <span>{{ post.likeCount || 0 }} 赞</span>
          </button>
          <button class="action-item" :class="{ active: post.isFavorited }" @click="handleFavorite">
            <el-icon :size="20">
              <component :is="post.isFavorited ? CollectionTag : Collection" />
            </el-icon>
            <span>{{ post.favoriteCount || 0 }} 收藏</span>
          </button>
          <div class="action-item no-click">
            <el-icon :size="20"><ChatDotRound /></el-icon>
            <span>{{ commentTotal }} 评论</span>
          </div>
        </div>
      </GlassCard>

      <!-- Comment Section -->
      <GlassCard class="comment-section" :hoverable="false">
        <div class="section-title">评论区</div>

        <!-- Comment Input -->
        <div class="comment-input-area">
          <el-avatar :size="36" :src="userStore.userInfo?.avatar || ''">
            <el-icon :size="18"><UserFilled /></el-icon>
          </el-avatar>
          <div class="input-wrapper">
            <el-input
              v-model="commentContent"
              type="textarea"
              :rows="2"
              :placeholder="replyTo ? `回复 @${replyTo.userName}` : '写下你的评论...'"
              maxlength="500"
              resize="none"
            />
            <div class="input-actions">
              <el-button v-if="replyTo" size="small" text @click="cancelReply">取消回复</el-button>
              <el-button
                type="primary"
                size="small"
                class="gradient-btn-sm"
                :loading="commentLoading"
                :disabled="!commentContent.trim()"
                @click="submitComment"
              >
                发送
              </el-button>
            </div>
          </div>
        </div>

        <!-- Comments List -->
        <div v-loading="commentsLoading" class="comments-list">
          <template v-if="comments.length > 0">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <el-avatar :size="36" :src="comment.userAvatar || ''">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <div class="comment-body">
                <div class="comment-header">
                  <span class="comment-name">{{ comment.userName || '匿名用户' }}</span>
                  <span class="comment-time">{{ comment.createTime || '' }}</span>
                </div>
                <p v-if="comment.replyToUserName" class="reply-hint">
                  回复 <span class="reply-target">@{{ comment.replyToUserName }}</span>
                </p>
                <p class="comment-text">{{ comment.content }}</p>
                <button class="reply-btn" @click="setReply(comment)">
                  <el-icon><ChatRound /></el-icon> 回复
                </button>

                <!-- Sub replies -->
                <div v-if="comment.children && comment.children.length > 0" class="sub-comments">
                  <div v-for="sub in comment.children" :key="sub.id" class="comment-item sub">
                    <el-avatar :size="28" :src="sub.userAvatar || ''">
                      <el-icon :size="14"><UserFilled /></el-icon>
                    </el-avatar>
                    <div class="comment-body">
                      <div class="comment-header">
                        <span class="comment-name">{{ sub.userName || '匿名用户' }}</span>
                        <span class="comment-time">{{ sub.createTime || '' }}</span>
                      </div>
                      <p v-if="sub.replyToUserName" class="reply-hint">
                        回复 <span class="reply-target">@{{ sub.replyToUserName }}</span>
                      </p>
                      <p class="comment-text">{{ sub.content }}</p>
                      <button class="reply-btn" @click="setReply(sub)">
                        <el-icon><ChatRound /></el-icon> 回复
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </template>
          <EmptyState v-else-if="!commentsLoading" description="暂无评论，快来发表第一条吧" />
        </div>
      </GlassCard>
    </div>

    <!-- Image Preview -->
    <el-image-viewer
      v-if="previewVisible"
      :url-list="post.images || []"
      :initial-index="previewIndex"
      @close="previewVisible = false"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  UserFilled,
  Star,
  StarFilled,
  ChatDotRound,
  Collection,
  CollectionTag,
  ChatRound
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getPostDetail, likePost, addComment, getComments, toggleFavorite } from '@/api/community'
import GlassCard from '@/components/common/GlassCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const post = ref({})
const comments = ref([])
const commentTotal = ref(0)
const commentsLoading = ref(false)
const commentContent = ref('')
const commentLoading = ref(false)
const replyTo = ref(null)
const previewVisible = ref(false)
const previewIndex = ref(0)

const imageGridClass = computed(() => {
  const len = post.value.images?.length || 0
  if (len === 1) return 'single'
  if (len === 2) return 'double'
  return 'triple'
})

const loadPost = async () => {
  loading.value = true
  try {
    const res = await getPostDetail(route.params.id)
    const data = res.data || {}
    if (data.images && typeof data.images === 'string') {
      data.images = data.images.split(',').filter(s => s.trim())
    }
    post.value = data
  } catch (err) {
    ElMessage.error('加载帖子失败')
  } finally {
    loading.value = false
  }
}

const loadComments = async () => {
  commentsLoading.value = true
  try {
    const res = await getComments(route.params.id, { page: 1, size: 100 })
    comments.value = res.data?.records || res.data?.list || res.data || []
    commentTotal.value = res.data?.total || comments.value.length
  } catch (err) {
    console.error('加载评论失败:', err)
  } finally {
    commentsLoading.value = false
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) return

  commentLoading.value = true
  try {
    const data = {
      content: commentContent.value,
      parentId: replyTo.value?.id || null,
      replyUserId: replyTo.value?.userId || null
    }
    await addComment(route.params.id, data)
    ElMessage.success('评论成功')
    commentContent.value = ''
    replyTo.value = null
    loadComments()
  } catch (err) {
    ElMessage.error('评论失败')
  } finally {
    commentLoading.value = false
  }
}

const setReply = (comment) => {
  replyTo.value = comment
  commentContent.value = ''
}

const cancelReply = () => {
  replyTo.value = null
}

const handleLike = async () => {
  try {
    await likePost(route.params.id)
    post.value.isLiked = !post.value.isLiked
    post.value.likeCount = post.value.isLiked
      ? (post.value.likeCount || 0) + 1
      : Math.max((post.value.likeCount || 0) - 1, 0)
  } catch (err) {
    ElMessage.error('操作失败')
  }
}

const handleFavorite = async () => {
  try {
    await toggleFavorite('post', route.params.id)
    post.value.isFavorited = !post.value.isFavorited
    post.value.favoriteCount = post.value.isFavorited
      ? (post.value.favoriteCount || 0) + 1
      : Math.max((post.value.favoriteCount || 0) - 1, 0)
  } catch (err) {
    ElMessage.error('操作失败')
  }
}

const previewImage = (index) => {
  previewIndex.value = index
  previewVisible.value = true
}

onMounted(() => {
  loadPost()
  loadComments()
})
</script>

<style scoped>
.post-detail-page {
  min-height: calc(100vh - 70px);
  background: linear-gradient(135deg, #f5f7fa 0%, #f0f2f5 100%);
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px 0 40px;
  margin-bottom: -16px;
  position: relative;
}

.page-header::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 32px;
  background: linear-gradient(135deg, #f5f7fa 0%, #f0f2f5 100%);
  border-radius: 24px 24px 0 0;
}

.header-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 24px;
}

.back-btn {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
}

.back-btn:hover {
  color: #fff;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 24px 40px;
  position: relative;
  z-index: 1;
}

.post-card {
  margin-bottom: 20px;
}

/* Author */
.post-author {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 20px;
}

.author-info {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
}

.post-time {
  font-size: 12px;
  color: #a0aec0;
  margin-top: 2px;
}

/* Title & Content */
.post-title {
  font-size: 22px;
  font-weight: 700;
  color: #2d3748;
  margin: 0 0 14px;
  line-height: 1.4;
}

.post-content {
  margin-bottom: 20px;
}

.content-text {
  font-size: 15px;
  line-height: 1.8;
  color: #4a5568;
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
}

/* Images */
.post-images {
  display: grid;
  gap: 8px;
  margin-bottom: 20px;
}

.post-images:has(.single) {
  grid-template-columns: 1fr;
}

.post-images:has(.double) {
  grid-template-columns: 1fr 1fr;
}

.post-images:has(.triple) {
  grid-template-columns: 1fr 1fr 1fr;
}

.image-item {
  border-radius: 12px;
  overflow: hidden;
  cursor: zoom-in;
}

.image-item.single {
  max-width: 500px;
}

.image-item.single img {
  width: 100%;
  max-height: 400px;
  object-fit: cover;
}

.image-item.double img,
.image-item.triple img {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
}

.image-item img {
  transition: transform 0.3s ease;
  display: block;
}

.image-item:hover img {
  transform: scale(1.03);
}

/* Tags */
.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 20px;
}

.post-tag {
  border-color: rgba(102, 126, 234, 0.2);
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

/* Action Bar */
.action-bar {
  display: flex;
  align-items: center;
  gap: 32px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f5;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #a0aec0;
  background: none;
  border: none;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.action-item.no-click {
  cursor: default;
}

.action-item:not(.no-click):hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

.action-item.active {
  color: #667eea;
}

/* Comment Section */
.comment-section {
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 20px;
  padding-left: 12px;
  border-left: 3px solid;
  border-image: linear-gradient(135deg, #667eea, #764ba2) 1;
}

/* Comment Input */
.comment-input-area {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f0f0f5;
}

.input-wrapper {
  flex: 1;
}

.input-wrapper :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 10px 14px;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}

.gradient-btn-sm {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.gradient-btn-sm:hover {
  opacity: 0.9;
}

/* Comments List */
.comments-list {
  min-height: 100px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f7f7fa;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-item.sub {
  padding: 10px 0;
  border-bottom: none;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 4px;
}

.comment-name {
  font-size: 14px;
  font-weight: 600;
  color: #2d3748;
}

.comment-time {
  font-size: 12px;
  color: #a0aec0;
}

.reply-hint {
  font-size: 12px;
  color: #a0aec0;
  margin: 0 0 4px;
}

.reply-target {
  color: #667eea;
  font-weight: 500;
}

.comment-text {
  font-size: 14px;
  line-height: 1.6;
  color: #4a5568;
  margin: 0 0 6px;
  word-break: break-all;
}

.reply-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #a0aec0;
  background: none;
  border: none;
  cursor: pointer;
  padding: 2px 6px;
  border-radius: 4px;
  transition: all 0.2s;
}

.reply-btn:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

/* Sub comments */
.sub-comments {
  margin-top: 8px;
  padding-left: 8px;
  border-left: 2px solid rgba(102, 126, 234, 0.1);
}

.gradient-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  font-weight: 500;
}

.gradient-btn:hover {
  opacity: 0.9;
}
</style>
