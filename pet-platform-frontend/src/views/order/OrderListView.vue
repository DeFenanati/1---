<template>
  <div class="order-list-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">我的订单</h1>
        <p class="page-subtitle">查看和管理您的所有订单</p>
      </div>
    </div>

    <!-- Tabs Filter -->
    <div class="container">
      <div class="tabs-wrapper">
        <el-tabs v-model="activeTab" class="order-tabs" @tab-change="handleTabChange">
          <el-tab-pane
            v-for="tab in statusTabs"
            :key="tab.value"
            :label="tab.label"
            :name="tab.value"
          />
        </el-tabs>
      </div>

      <!-- Order List -->
      <div v-loading="loading" class="order-list">
        <template v-if="orderList.length > 0">
          <OrderCard
            v-for="order in orderList"
            :key="order.id"
            :order="order"
            @click="goDetail(order)"
            @pay="goPay(order)"
            @cancel="handleCancel(order)"
            @review="goReview(order)"
            @complete="handleComplete(order)"
          />
        </template>
        <EmptyState v-else-if="!loading" description="暂无相关订单">
          <el-button type="primary" class="gradient-btn" @click="$router.push('/service')">
            去逛逛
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
          @size-change="loadOrders"
          @current-change="loadOrders"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getMyOrders, getProviderOrders, cancelOrder, completeOrder } from '@/api/order'
import OrderCard from '@/components/business/OrderCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const activeTab = ref('')

const queryParams = reactive({
  page: 1,
  size: 10,
  status: ''
})

const statusTabs = [
  { label: '全部', value: '' },
  { label: '待支付', value: 'pending' },
  { label: '已支付', value: 'paid' },
  { label: '进行中', value: 'processing' },
  { label: '已完成', value: 'completed' },
  { label: '已取消', value: 'cancelled' }
]

const handleTabChange = (val) => {
  queryParams.status = val
  queryParams.page = 1
  loadOrders()
}

const loadOrders = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.status) delete params.status
    const apiFn = userStore.isProvider ? getProviderOrders : getMyOrders
    const res = await apiFn(params)
    orderList.value = res.data?.records || res.data?.list || res.data || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('加载订单失败:', err)
  } finally {
    loading.value = false
  }
}

const goDetail = (order) => {
  router.push(`/order/${order.id}`)
}

const goPay = (order) => {
  router.push(`/order/payment/${order.id}`)
}

const goReview = (order) => {
  router.push(`/order/${order.id}?action=review`)
}

const handleCancel = async (order) => {
  try {
    await ElMessageBox.confirm('确定要取消此订单吗？', '取消订单', {
      confirmButtonText: '确定',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    await cancelOrder(order.id)
    ElMessage.success('订单已取消')
    loadOrders()
  } catch (err) {
    if (err !== 'cancel') console.error(err)
  }
}

const handleComplete = async (order) => {
  try {
    await ElMessageBox.confirm('确认已收到商品/服务？', '确认收货', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    await completeOrder(order.id)
    ElMessage.success('已确认收货')
    loadOrders()
  } catch (err) {
    if (err !== 'cancel') console.error(err)
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.order-list-page {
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
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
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

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px 40px;
  position: relative;
  z-index: 1;
}

.tabs-wrapper {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  padding: 8px 20px 0;
  margin-bottom: 20px;
}

.order-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.order-tabs :deep(.el-tabs__item) {
  font-size: 14px;
  color: #718096;
  font-weight: 500;
}

.order-tabs :deep(.el-tabs__item.is-active) {
  color: #667eea;
  font-weight: 600;
}

.order-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  height: 3px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 200px;
}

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
