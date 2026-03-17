<template>
  <div class="product-manage-page">
    <h2 class="page-title">商品审核管理</h2>

    <!-- ========== 状态标签页 ========== -->
    <div class="table-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待审核" name="pending" />
        <el-tab-pane label="已上架" name="approved" />
        <el-tab-pane label="已下架" name="offline" />
        <el-tab-pane label="已驳回" name="rejected" />
      </el-tabs>

      <!-- 商品表格 -->
      <el-table :data="productList" v-loading="loading" stripe class="admin-table">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="名称" min-width="180">
          <template #default="{ row }">
            <span class="text-title">{{ row.name || row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="providerName" label="服务商" min-width="120">
          <template #default="{ row }">
            {{ row.providerName || row.provider || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            {{ row.categoryName || row.category || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">
            <span class="text-price">¥{{ row.price?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.stock <= 0 }">{{ row.stock ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small" effect="light" round>
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0 || row.status === 'pending'">
              <el-button type="success" text size="small" @click="handleAudit(row, 'approved')">
                通过
              </el-button>
              <el-button type="danger" text size="small" @click="handleReject(row)">
                驳回
              </el-button>
            </template>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadProducts"
          @current-change="loadProducts"
        />
      </div>
    </div>

    <!-- ========== 驳回原因弹窗 ========== -->
    <el-dialog v-model="rejectVisible" title="驳回原因" width="440px">
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="4"
        placeholder="请输入驳回原因..."
        maxlength="200"
        show-word-limit
      />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="auditLoading" @click="confirmReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminProductList, auditProduct } from '@/api/admin'

const loading = ref(false)
const auditLoading = ref(false)
const productList = ref([])
const total = ref(0)
const activeTab = ref('')
const rejectVisible = ref(false)
const rejectReason = ref('')
const currentRow = ref(null)

const queryParams = reactive({
  status: '',
  page: 1,
  size: 10
})

const statusMap = { pending: 0, approved: 1, rejected: 2, offline: 3 }
const statusFromInt = (val) => {
  const map = { 0: 'pending', 1: 'approved', 2: 'rejected', 3: 'offline' }
  return map[val] ?? val
}

const statusText = (status) => {
  const s = typeof status === 'number' ? statusFromInt(status) : status
  const map = { pending: '待审核', approved: '已上架', offline: '已下架', rejected: '已驳回' }
  return map[s] || s || '未知'
}

const statusTagType = (status) => {
  const s = typeof status === 'number' ? statusFromInt(status) : status
  const map = { pending: 'warning', approved: 'success', offline: 'info', rejected: 'danger' }
  return map[s] || 'info'
}

const handleTabChange = (tab) => {
  queryParams.status = tab === '' ? '' : (statusMap[tab] ?? '')
  queryParams.page = 1
  loadProducts()
}

const loadProducts = async () => {
  loading.value = true
  try {
    const params = { page: queryParams.page, size: queryParams.size }
    if (queryParams.status !== '') params.status = queryParams.status
    const res = await getAdminProductList(params)
    const d = res.data || {}
    productList.value = d.records || d.list || d.rows || []
    total.value = d.total || 0
  } catch (e) {
    console.error('加载商品列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleAudit = async (row, status) => {
  auditLoading.value = true
  try {
    await auditProduct(row.id, { status: statusMap[status] ?? 1, rejectReason: '' })
    ElMessage.success('审核通过')
    loadProducts()
  } catch (e) {
    console.error('审核失败', e)
  } finally {
    auditLoading.value = false
  }
}

const handleReject = (row) => {
  currentRow.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

const confirmReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }
  auditLoading.value = true
  try {
    await auditProduct(currentRow.value.id, { status: 2, rejectReason: rejectReason.value })
    ElMessage.success('已驳回')
    rejectVisible.value = false
    loadProducts()
  } catch (e) {
    console.error('驳回失败', e)
  } finally {
    auditLoading.value = false
  }
}

onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.product-manage-page {
  animation: fadeIn 0.4s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(16px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #2d3748;
  margin: 0 0 24px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-title::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 22px;
  border-radius: 2px;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
}

/* 表格卡片 */
.table-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(102, 126, 234, 0.08);
}

.table-card :deep(.el-tabs__item) {
  font-size: 14px;
  font-weight: 500;
}

.table-card :deep(.el-tabs__active-bar) {
  background: linear-gradient(90deg, #667eea, #764ba2);
}

.admin-table {
  border-radius: 10px;
  overflow: hidden;
}

.admin-table :deep(.el-table__header th) {
  background: #f8f9fd !important;
  color: #4a5568;
  font-weight: 600;
  font-size: 13px;
}

.admin-table :deep(.el-table__row) {
  font-size: 13px;
}

.text-title {
  font-weight: 500;
  color: #2d3748;
}

.text-price {
  color: #f5576c;
  font-weight: 600;
}

.text-danger {
  color: #f56c6c;
  font-weight: 600;
}

.text-muted {
  color: #cbd5e0;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
