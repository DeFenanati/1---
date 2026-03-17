<template>
  <div class="order-manage-page">
    <h2 class="page-title">订单管理</h2>

    <!-- ========== 搜索栏 ========== -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索订单号"
        clearable
        prefix-icon="Search"
        class="search-input"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.status" placeholder="订单状态" clearable class="search-select">
        <el-option label="全部状态" value="" />
        <el-option label="待支付" value="pending" />
        <el-option label="已支付" value="paid" />
        <el-option label="进行中" value="processing" />
        <el-option label="已完成" value="completed" />
        <el-option label="已取消" value="cancelled" />
        <el-option label="已退款" value="refunded" />
      </el-select>
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
        class="search-date"
        @change="handleDateChange"
      />
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- ========== 订单表格 ========== -->
    <div class="table-card">
      <el-table :data="orderList" v-loading="loading" stripe class="admin-table">
        <el-table-column prop="orderNo" label="订单号" min-width="180">
          <template #default="{ row }">
            <span class="text-mono">{{ row.orderNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户" min-width="110">
          <template #default="{ row }">
            {{ row.username || row.userName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="providerName" label="服务商" min-width="110">
          <template #default="{ row }">
            {{ row.providerName || row.provider || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="90">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" round>{{ orderTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="110">
          <template #default="{ row }">
            <span class="text-price">¥{{ row.amount?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="orderStatusType(row.status)" size="small" effect="light" round>
              {{ orderStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" min-width="170" />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text size="small" @click="handleViewDetail(row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadOrders"
          @current-change="loadOrders"
        />
      </div>
    </div>

    <!-- ========== 订单详情弹窗 ========== -->
    <el-dialog v-model="detailVisible" title="订单详情" width="560px" class="detail-dialog">
      <div v-if="currentOrder" class="detail-content">
        <div class="detail-row">
          <span class="detail-label">订单号</span>
          <span class="detail-value text-mono">{{ currentOrder.orderNo }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">用户</span>
          <span class="detail-value">{{ currentOrder.username || currentOrder.userName }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">服务商</span>
          <span class="detail-value">{{ currentOrder.providerName || currentOrder.provider || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">类型</span>
          <span class="detail-value">{{ orderTypeText(currentOrder.type) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">金额</span>
          <span class="detail-value text-price">¥{{ currentOrder.amount?.toFixed(2) || '0.00' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">状态</span>
          <el-tag :type="orderStatusType(currentOrder.status)" size="small" effect="light" round>
            {{ orderStatusText(currentOrder.status) }}
          </el-tag>
        </div>
        <div class="detail-row">
          <span class="detail-label">下单时间</span>
          <span class="detail-value">{{ currentOrder.createTime }}</span>
        </div>
        <div v-if="currentOrder.remark" class="detail-row">
          <span class="detail-label">备注</span>
          <span class="detail-value">{{ currentOrder.remark }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getAdminOrderList } from '@/api/admin'

const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const dateRange = ref(null)
const detailVisible = ref(false)
const currentOrder = ref(null)

const queryParams = reactive({
  keyword: '',
  status: '',
  startDate: '',
  endDate: '',
  page: 1,
  pageSize: 10
})

const orderTypeText = (type) => {
  const map = { service: '服务', product: '商品', appointment: '预约' }
  return map[type] || type || '服务'
}

const orderStatusText = (status) => {
  const map = {
    pending: '待支付', paid: '已支付', processing: '进行中',
    completed: '已完成', cancelled: '已取消', refunded: '已退款'
  }
  return map[status] || status || '未知'
}

const orderStatusType = (status) => {
  const map = {
    pending: 'warning', paid: 'primary', processing: '',
    completed: 'success', cancelled: 'info', refunded: 'danger'
  }
  return map[status] || 'info'
}

const handleDateChange = (val) => {
  if (val && val.length === 2) {
    queryParams.startDate = val[0]
    queryParams.endDate = val[1]
  } else {
    queryParams.startDate = ''
    queryParams.endDate = ''
  }
}

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await getAdminOrderList(queryParams)
    const d = res.data || {}
    orderList.value = d.records || d.list || d.rows || []
    total.value = d.total || 0
  } catch (e) {
    console.error('加载订单列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  loadOrders()
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.status = ''
  queryParams.startDate = ''
  queryParams.endDate = ''
  dateRange.value = null
  queryParams.page = 1
  loadOrders()
}

const handleViewDetail = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.order-manage-page {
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

/* 搜索栏 */
.search-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(102, 126, 234, 0.08);
}

.search-input {
  width: 220px;
}

.search-select {
  width: 150px;
}

.search-date {
  width: 260px;
}

/* 表格卡片 */
.table-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(102, 126, 234, 0.08);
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

.text-mono {
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 12px;
  color: #667eea;
}

.text-price {
  color: #f5576c;
  font-weight: 600;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

/* 详情弹窗 */
.detail-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-label {
  width: 80px;
  flex-shrink: 0;
  font-size: 13px;
  color: #a0aec0;
  font-weight: 500;
}

.detail-value {
  font-size: 14px;
  color: #2d3748;
}
</style>
