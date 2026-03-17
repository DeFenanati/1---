<template>
  <div class="my-product-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">我的商品</h1>
        <p class="page-subtitle">管理您发布的宠物商品</p>
      </div>
      <el-button type="primary" class="add-btn" @click="goPublish">
        <el-icon><Plus /></el-icon>
        发布新商品
      </el-button>
    </div>

    <!-- Tabs & Content -->
    <GlassCard :hoverable="false" padding="24px">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="status-tabs">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待审核" name="pending" />
        <el-tab-pane label="已上架" name="approved" />
        <el-tab-pane label="已下架" name="offline" />
        <el-tab-pane label="已驳回" name="rejected" />
      </el-tabs>

      <!-- Loading -->
      <div v-if="loading" class="loading-wrapper">
        <el-skeleton :rows="4" animated />
      </div>

      <!-- Product List -->
      <div v-else-if="productList.length > 0">
        <div class="product-table">
          <div v-for="item in productList" :key="item.id" class="product-row">
            <div class="product-row-cover">
              <img :src="item.coverImage || item.image || defaultCover" class="row-cover-img" />
            </div>
            <div class="product-row-info">
              <h3 class="row-title">{{ item.name }}</h3>
              <div class="row-meta">
                <span class="row-price">¥{{ item.price || 0 }}</span>
                <span class="row-stock">库存: {{ item.stock ?? '-' }}</span>
                <span class="row-sales">销量: {{ item.salesCount || 0 }}</span>
                <el-tag :type="statusTagType(item.status)" size="small" effect="light" round>
                  {{ statusLabel(item.status) }}
                </el-tag>
              </div>
            </div>
            <div class="product-row-actions">
              <el-button size="small" class="action-edit-btn" @click="goEdit(item)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button size="small" type="danger" plain @click="handleDelete(item)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
        </div>

        <!-- Pagination -->
        <div v-if="total > pageSize" class="pagination-wrapper">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            background
            @current-change="fetchList"
          />
        </div>
      </div>

      <!-- Empty -->
      <EmptyState v-else description="还没有发布任何商品">
        <el-button type="primary" class="empty-add-btn" @click="goPublish">
          <el-icon><Plus /></el-icon>
          发布商品
        </el-button>
      </EmptyState>
    </GlassCard>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getMyProducts, deleteProduct } from '@/api/product'
import GlassCard from '@/components/common/GlassCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()

const activeTab = ref('')
const productList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMjAiIGhlaWdodD0iMTIwIj48cmVjdCB3aWR0aD0iMTIwIiBoZWlnaHQ9IjEyMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBkb21pbmFudC1iYXNlbGluZT0ibWlkZGxlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjMGMwIiBmb250LXNpemU9IjE0Ij7llYblk4E8L3RleHQ+PC9zdmc+'

const statusFromInt = (val) => {
  const map = { 0: 'pending', 1: 'approved', 2: 'rejected', 3: 'offline' }
  return map[val] ?? val
}

const statusLabel = (status) => {
  const s = typeof status === 'number' ? statusFromInt(status) : status
  const map = { pending: '待审核', approved: '已上架', offline: '已下架', rejected: '已驳回' }
  return map[s] || s || '未知'
}

const statusTagType = (status) => {
  const s = typeof status === 'number' ? statusFromInt(status) : status
  const map = { pending: 'warning', approved: 'success', offline: 'info', rejected: 'danger' }
  return map[s] || 'info'
}

const statusToInt = { pending: 0, approved: 1, rejected: 2, offline: 3 }

const fetchList = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
    }
    if (activeTab.value) {
      params.status = statusToInt[activeTab.value] ?? activeTab.value
    }
    const res = await getMyProducts(params)
    productList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('获取商品列表失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  currentPage.value = 1
  fetchList()
}

const goPublish = () => {
  router.push({ name: 'ProductPublish' })
}

const goEdit = (item) => {
  router.push({ name: 'ProductEdit', params: { id: item.id } })
}

const handleDelete = (item) => {
  ElMessageBox.confirm(`确定要删除商品「${item.name}」吗？`, '删除确认', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      await deleteProduct(item.id)
      ElMessage.success('删除成功')
      fetchList()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.my-product-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  min-height: calc(100vh - 120px);
}

/* Header */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding: 28px 32px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 6px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  font-size: 14px;
  color: #718096;
  margin: 0;
}

.add-btn {
  height: 44px;
  padding: 0 28px;
  border-radius: 22px;
  font-size: 15px;
  font-weight: 500;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: #fff;
}

.add-btn:hover {
  opacity: 0.9;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

/* Tabs */
.status-tabs :deep(.el-tabs__item.is-active) {
  color: #667eea;
}

.status-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* Product Rows */
.product-table {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.product-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(248, 250, 252, 0.6);
  border-radius: 12px;
  transition: all 0.3s ease;
}

.product-row:hover {
  background: rgba(102, 126, 234, 0.04);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.product-row-cover {
  width: 80px;
  height: 80px;
  border-radius: 10px;
  overflow: hidden;
  flex-shrink: 0;
}

.row-cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-row-info {
  flex: 1;
  min-width: 0;
}

.row-title {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.row-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.row-price {
  font-size: 16px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.row-stock,
.row-sales {
  font-size: 13px;
  color: #718096;
}

.product-row-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.action-edit-btn {
  border-radius: 16px;
  border-color: #667eea;
  color: #667eea;
}

.action-edit-btn:hover {
  background: rgba(102, 126, 234, 0.08);
}

/* Pagination */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.pagination-wrapper :deep(.el-pagination.is-background .el-pager li.is-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* Loading */
.loading-wrapper {
  padding: 40px 0;
}

/* Empty Button */
.empty-add-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 22px;
  padding: 0 28px;
  height: 40px;
  color: #fff;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .product-row {
    flex-direction: column;
    align-items: flex-start;
  }

  .product-row-cover {
    width: 100%;
    height: 160px;
  }

  .product-row-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
