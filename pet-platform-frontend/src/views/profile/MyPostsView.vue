<template>
  <div class="my-posts-page page-container">
    <div class="page-header">
      <el-button text @click="router.back()" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="page-title">我的帖子</h2>
    </div>

    <div class="posts-card">
      <div v-loading="loading" class="posts-content">
        <div v-if="list.length" class="card-grid">
          <PostCard
            v-for="item in list"
            :key="item.id"
            :post="item"
            @click="router.push(`/community/post/${item.id}`)"
          />
        </div>
        <EmptyState v-else-if="!loading" description="暂无发布的帖子" />
      </div>

      <div v-if="total > pageSize" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          background
          @current-change="loadPosts"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyPosts } from '@/api/community'
import PostCard from '@/components/business/PostCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()

const list = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const loadPosts = async () => {
  loading.value = true
  try {
    const res = await getMyPosts({ page: currentPage.value, size: pageSize.value })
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
  loadPosts()
})
</script>

<style scoped>
.my-posts-page {
  padding-bottom: 40px;
}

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

.posts-card {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);
  padding: 24px;
}

.posts-content {
  min-height: 300px;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 24px;
}

@media (max-width: 768px) {
  .card-grid {
    grid-template-columns: 1fr;
  }
  .posts-card {
    padding: 16px;
  }
}
</style>
