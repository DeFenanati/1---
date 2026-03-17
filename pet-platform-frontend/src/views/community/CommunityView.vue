<template>
  <div class="community-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-top">
          <div>
            <h1 class="page-title">宠物社区</h1>
            <p class="page-subtitle">分享萌宠日常，交流养护经验</p>
          </div>
          <el-button type="primary" size="large" class="publish-btn" @click="$router.push('/community/publish')">
            <el-icon><Edit /></el-icon> 发布动态
          </el-button>
        </div>
      </div>
    </div>

    <div class="container">
      <!-- Topic Tags Filter -->
      <div class="tags-scroll-wrapper">
        <div class="tags-scroll">
          <span
            v-for="tag in topicTags"
            :key="tag.value"
            class="topic-tag"
            :class="{ active: currentTag === tag.value }"
            @click="handleTagChange(tag.value)"
          >
            {{ tag.label }}
          </span>
        </div>
      </div>

      <!-- Posts List -->
      <div v-loading="loading" class="posts-list">
        <template v-if="postList.length > 0">
          <PostCard
            v-for="post in postList"
            :key="post.id"
            :post="post"
            @click="goDetail(post)"
            @like="handleLike(post)"
            @favorite="handleFavorite(post)"
          />
        </template>
        <EmptyState v-else-if="!loading" description="暂无动态，快来发布第一条吧">
          <el-button type="primary" class="gradient-btn" @click="$router.push('/community/publish')">
            发布动态
          </el-button>
        </EmptyState>
      </div>

      <!-- Pagination -->
      <div v-if="total > 0" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :total="total"
          :page-sizes="[10, 20, 30]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadPosts"
          @current-change="loadPosts"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'
import { getPostList, likePost } from '@/api/community'
import PostCard from '@/components/business/PostCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()

const loading = ref(false)
const postList = ref([])
const total = ref(0)
const currentTag = ref('')

const queryParams = reactive({
  page: 1,
  size: 10,
  tag: ''
})

const topicTags = [
  { label: '全部', value: '' },
  { label: '日常', value: '日常' },
  { label: '萌宠', value: '萌宠' },
  { label: '养护知识', value: '养护知识' },
  { label: '求助', value: '求助' },
  { label: '分享', value: '分享' },
  { label: '晒图', value: '晒图' },
  { label: '新手必看', value: '新手必看' }
]

const handleTagChange = (val) => {
  currentTag.value = val
  queryParams.tag = val
  queryParams.page = 1
  loadPosts()
}

const loadPosts = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.tag) delete params.tag
    const res = await getPostList(params)
    postList.value = res.data?.records || res.data?.list || res.data || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('加载帖子失败:', err)
  } finally {
    loading.value = false
  }
}

const goDetail = (post) => {
  router.push(`/community/post/${post.id}`)
}

const handleLike = async (post) => {
  try {
    await likePost(post.id)
    post.isLiked = !post.isLiked
    post.likeCount = post.isLiked ? (post.likeCount || 0) + 1 : Math.max((post.likeCount || 0) - 1, 0)
  } catch (err) {
    ElMessage.error('操作失败')
  }
}

const handleFavorite = async (post) => {
  // Toggle favorite state locally (API may not have separate favorite endpoint)
  post.isFavorited = !post.isFavorited
  post.favoriteCount = post.isFavorited ? (post.favoriteCount || 0) + 1 : Math.max((post.favoriteCount || 0) - 1, 0)
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.community-page {
  min-height: calc(100vh - 70px);
  background: linear-gradient(135deg, #f5f7fa 0%, #f0f2f5 100%);
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 0 50px;
  margin-bottom: -20px;
  position: relative;
}

.page-header::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 40px;
  background: linear-gradient(135deg, #f5f7fa 0%, #f0f2f5 100%);
  border-radius: 24px 24px 0 0;
}

.header-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 24px;
}

.header-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 8px;
}

.page-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
}

.publish-btn {
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
  font-weight: 600;
  border-radius: 12px;
}

.publish-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 24px 40px;
  position: relative;
  z-index: 1;
}

/* Tags */
.tags-scroll-wrapper {
  margin-bottom: 20px;
  overflow: hidden;
}

.tags-scroll {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding: 4px 0;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.tags-scroll::-webkit-scrollbar {
  display: none;
}

.topic-tag {
  padding: 8px 20px;
  border-radius: 24px;
  font-size: 13px;
  font-weight: 500;
  color: #718096;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.topic-tag:hover {
  color: #667eea;
  border-color: rgba(102, 126, 234, 0.3);
}

.topic-tag.active {
  color: #fff;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
}

/* Posts */
.posts-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 200px;
}

/* Pagination */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.pagination-wrapper :deep(.el-pagination.is-background .el-pager li.is-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
