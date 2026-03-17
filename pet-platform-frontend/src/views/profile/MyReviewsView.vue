<template>
  <div class="reviews-page page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <el-button text @click="router.back()" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="page-title">我的评价</h2>
      <span class="review-count" v-if="total > 0">共 {{ total }} 条评价</span>
    </div>

    <!-- 评价列表 -->
    <div class="reviews-card" v-loading="loading">
      <template v-if="reviewList.length">
        <div class="review-list">
          <div
            v-for="item in reviewList"
            :key="item.id"
            class="review-item-wrapper"
          >
            <!-- 评价关联的服务/商品信息 -->
            <div v-if="item.targetName || item.targetTitle" class="review-target">
              <el-icon class="target-icon"><Link /></el-icon>
              <span
                class="target-link"
                @click="goTarget(item)"
              >
                {{ item.targetName || item.targetTitle || '已评价的项目' }}
              </span>
              <el-tag size="small" effect="plain" round class="target-type-tag">
                {{ targetTypeLabel(item.targetType) }}
              </el-tag>
            </div>

            <!-- 评价内容 -->
            <ReviewItem :review="item" />

            <!-- 删除按钮 -->
            <div class="review-actions">
              <el-button
                text
                type="danger"
                size="small"
                @click="handleDelete(item.id)"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
        </div>
      </template>

      <EmptyState v-else-if="!loading" description="暂无评价记录">
        <el-button type="primary" round @click="router.push('/order')">
          去订单里评价
        </el-button>
      </EmptyState>
    </div>

    <!-- 分页 -->
    <div v-if="total > pageSize" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        background
        @current-change="loadReviews"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyReviews, deleteReview } from '@/api/review'
import ReviewItem from '@/components/business/ReviewItem.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()

const reviewList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 评价目标类型文字
const targetTypeLabel = (type) => {
  const map = {
    service: '服务',
    product: '商品',
    order: '订单'
  }
  return map[type] || '其他'
}

// 跳转到评价目标
const goTarget = (item) => {
  if (item.targetType === 'service' && item.targetId) {
    router.push(`/service/${item.targetId}`)
  } else if (item.targetType === 'product' && item.targetId) {
    router.push(`/product/${item.targetId}`)
  } else if (item.targetType === 'order' && item.targetId) {
    router.push(`/order/${item.targetId}`)
  }
}

// 删除评价
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteReview(id)
    ElMessage.success('删除成功')
    loadReviews()
  } catch (e) {
    // 取消或错误
  }
}

// 加载评价列表
const loadReviews = async () => {
  loading.value = true
  try {
    const res = await getMyReviews({
      page: currentPage.value,
      pageSize: pageSize.value
    })
    const data = res.data || {}
    reviewList.value = data.records || data.list || data || []
    total.value = data.total || 0
  } catch (e) {
    reviewList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadReviews()
})
</script>

<style scoped>
.reviews-page {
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

.review-count {
  font-size: 14px;
  color: #a0aec0;
  margin-left: auto;
}

/* 评价列表卡片 */
.reviews-card {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);
  padding: 24px;
  min-height: 400px;
}

/* 评价列表 */
.review-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.review-item-wrapper {
  padding: 20px;
  border-radius: 16px;
  background: #f8f9fd;
  transition: all 0.3s ease;
}

.review-item-wrapper:hover {
  background: #fff;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
}

/* 评价关联目标 */
.review-target {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid #edf2f7;
}

.target-icon {
  color: #667eea;
  font-size: 16px;
}

.target-link {
  font-size: 14px;
  font-weight: 600;
  color: #667eea;
  cursor: pointer;
  transition: color 0.3s ease;
}

.target-link:hover {
  color: #764ba2;
  text-decoration: underline;
}

.target-type-tag {
  border-color: rgba(102, 126, 234, 0.2);
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

/* 评价组件样式覆盖 */
.review-item-wrapper :deep(.review-item) {
  padding: 0;
  background: transparent;
  border: none;
  box-shadow: none;
}

.review-item-wrapper :deep(.review-item:hover) {
  background: transparent;
  box-shadow: none;
}

/* 操作按钮 */
.review-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #edf2f7;
}

.review-actions :deep(.el-button) {
  font-size: 13px;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 24px;
}

/* 响应式 */
@media (max-width: 768px) {
  .reviews-card {
    padding: 16px;
  }

  .review-item-wrapper {
    padding: 14px;
  }
}
</style>
