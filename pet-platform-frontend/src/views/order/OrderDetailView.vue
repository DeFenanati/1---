<template>
  <div class="order-detail-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-top">
          <el-button class="back-btn" text @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
        </div>
        <div class="order-header-info">
          <div>
            <h1 class="page-title">订单详情</h1>
            <p class="order-no">订单编号：{{ orderDetail.orderNo || orderDetail.id }}</p>
          </div>
          <el-tag :type="statusTagType" size="large" effect="dark" round class="status-tag">
            {{ statusLabel }}
          </el-tag>
        </div>
      </div>
    </div>

    <div v-loading="loading" class="container">
      <!-- Order Progress Steps -->
      <GlassCard class="section-card" :hoverable="false">
        <div class="section-title">订单进度</div>
        <el-steps :active="currentStep" align-center finish-status="success" class="order-steps">
          <el-step title="待支付" :description="orderDetail.createTime || ''" />
          <el-step title="已支付" :description="orderDetail.payTime || ''" />
          <el-step title="进行中" :description="orderDetail.processTime || ''" />
          <el-step title="已完成" :description="orderDetail.completeTime || ''" />
        </el-steps>
      </GlassCard>

      <!-- Item Info -->
      <GlassCard class="section-card" :hoverable="false">
        <div class="section-title">商品/服务信息</div>
        <div class="item-info">
          <img
            :src="orderDetail.coverImage || orderDetail.image || defaultCover"
            class="item-image"
          />
          <div class="item-detail">
            <h3 class="item-name">{{ orderDetail.title || orderDetail.name || '商品/服务' }}</h3>
            <p class="item-desc">{{ orderDetail.description || '' }}</p>
            <div class="item-meta">
              <span v-if="orderDetail.spec" class="meta-tag">{{ orderDetail.spec }}</span>
              <span v-if="orderDetail.quantity" class="meta-tag">x{{ orderDetail.quantity }}</span>
            </div>
          </div>
          <div class="item-price">
            <span class="price-label">单价</span>
            <span class="price-value">&yen;{{ orderDetail.price || 0 }}</span>
          </div>
        </div>
      </GlassCard>

      <!-- Amount Info -->
      <GlassCard class="section-card" :hoverable="false">
        <div class="section-title">金额信息</div>
        <div class="amount-info">
          <div class="amount-row">
            <span class="amount-label">商品总额</span>
            <span class="amount-value">&yen;{{ orderDetail.totalAmount || orderDetail.price || 0 }}</span>
          </div>
          <div class="amount-row">
            <span class="amount-label">优惠减免</span>
            <span class="amount-value discount">-&yen;{{ orderDetail.discount || 0 }}</span>
          </div>
          <div class="amount-divider"></div>
          <div class="amount-row total">
            <span class="amount-label">实付款</span>
            <span class="amount-total">&yen;{{ orderDetail.actualAmount || orderDetail.totalAmount || 0 }}</span>
          </div>
        </div>
      </GlassCard>

      <!-- Contact Info -->
      <GlassCard class="section-card" :hoverable="false">
        <div class="section-title">联系信息</div>
        <div class="info-grid">
          <div class="info-item">
            <el-icon class="info-icon"><User /></el-icon>
            <div>
              <span class="info-label">联系人</span>
              <span class="info-value">{{ orderDetail.contactName || orderDetail.userName || '-' }}</span>
            </div>
          </div>
          <div class="info-item">
            <el-icon class="info-icon"><Phone /></el-icon>
            <div>
              <span class="info-label">联系电话</span>
              <span class="info-value">{{ orderDetail.contactPhone || orderDetail.phone || '-' }}</span>
            </div>
          </div>
          <div class="info-item">
            <el-icon class="info-icon"><Location /></el-icon>
            <div>
              <span class="info-label">地址</span>
              <span class="info-value">{{ orderDetail.address || '-' }}</span>
            </div>
          </div>
        </div>
      </GlassCard>

      <!-- Time Info -->
      <GlassCard class="section-card" :hoverable="false">
        <div class="section-title">时间信息</div>
        <div class="time-list">
          <div class="time-item">
            <span class="time-label">下单时间</span>
            <span class="time-value">{{ orderDetail.createTime || '-' }}</span>
          </div>
          <div class="time-item">
            <span class="time-label">支付时间</span>
            <span class="time-value">{{ orderDetail.payTime || '-' }}</span>
          </div>
          <div class="time-item">
            <span class="time-label">完成时间</span>
            <span class="time-value">{{ orderDetail.completeTime || '-' }}</span>
          </div>
        </div>
      </GlassCard>

      <!-- Actions -->
      <div class="action-bar">
        <!-- Pending: pay + cancel -->
        <template v-if="orderDetail.status === 'pending' || orderDetail.status === 'unpaid'">
          <el-button size="large" @click="handleCancel">取消订单</el-button>
          <el-button size="large" type="primary" class="gradient-btn" @click="goPay">
            去支付
          </el-button>
        </template>
        <!-- Paid / Processing -->
        <template v-if="orderDetail.status === 'paid' || orderDetail.status === 'processing'">
          <el-button size="large" disabled>等待服务中...</el-button>
        </template>
        <!-- Provider: accept order -->
        <template v-if="userStore.isProvider && orderDetail.status === 'paid'">
          <el-button size="large" type="primary" class="gradient-btn" @click="handleAccept">
            接单
          </el-button>
        </template>
        <!-- Completed & not reviewed -->
        <template v-if="orderDetail.status === 'completed' && !orderDetail.reviewed">
          <el-button size="large" type="primary" class="gradient-btn" @click="showReviewDialog = true">
            去评价
          </el-button>
        </template>
        <template v-if="orderDetail.status === 'completed' && orderDetail.reviewed">
          <el-tag type="success" size="large" effect="plain">已评价</el-tag>
        </template>
      </div>
    </div>

    <!-- Review Dialog -->
    <el-dialog v-model="showReviewDialog" title="评价订单" width="500px" class="review-dialog">
      <el-form :model="reviewForm" label-position="top">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" :colors="['#667eea', '#667eea', '#764ba2']" show-text />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入您的评价..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" class="gradient-btn" :loading="reviewLoading" @click="submitReview">
          提交评价
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, User, Phone, Location } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getOrderDetail, cancelOrder, acceptOrder } from '@/api/order'
import { addReview } from '@/api/review'
import GlassCard from '@/components/common/GlassCard.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const orderDetail = ref({})
const showReviewDialog = ref(false)
const reviewLoading = ref(false)
const reviewForm = reactive({
  rating: 5,
  content: ''
})

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2YwZjBmMCIvPjwvc3ZnPg=='

const statusMap = {
  pending: { label: '待支付', type: 'warning' },
  unpaid: { label: '待支付', type: 'warning' },
  paid: { label: '已支付', type: 'primary' },
  processing: { label: '进行中', type: '' },
  shipped: { label: '已发货', type: '' },
  completed: { label: '已完成', type: 'success' },
  cancelled: { label: '已取消', type: 'info' },
  refunded: { label: '已退款', type: 'info' }
}

const statusLabel = computed(() => statusMap[orderDetail.value.status]?.label || '未知')
const statusTagType = computed(() => statusMap[orderDetail.value.status]?.type || 'info')

const stepMap = { pending: 0, unpaid: 0, paid: 1, processing: 2, shipped: 2, completed: 3, cancelled: 0 }
const currentStep = computed(() => stepMap[orderDetail.value.status] ?? 0)

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await getOrderDetail(route.params.id)
    orderDetail.value = res.data || {}
  } catch (err) {
    ElMessage.error('加载订单详情失败')
  } finally {
    loading.value = false
  }
}

const goPay = () => {
  router.push(`/order/payment/${orderDetail.value.id}`)
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确定要取消此订单吗？', '取消订单', {
      confirmButtonText: '确定',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    await cancelOrder(orderDetail.value.id)
    ElMessage.success('订单已取消')
    loadDetail()
  } catch (err) {
    if (err !== 'cancel') console.error(err)
  }
}

const handleAccept = async () => {
  try {
    await ElMessageBox.confirm('确认接受此订单？', '接单确认', {
      confirmButtonText: '确认接单',
      cancelButtonText: '取消',
      type: 'info'
    })
    await acceptOrder(orderDetail.value.id)
    ElMessage.success('已成功接单')
    loadDetail()
  } catch (err) {
    if (err !== 'cancel') console.error(err)
  }
}

const submitReview = async () => {
  if (!reviewForm.content.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  reviewLoading.value = true
  try {
    await addReview({
      orderId: orderDetail.value.id,
      rating: reviewForm.rating,
      content: reviewForm.content
    })
    ElMessage.success('评价成功')
    showReviewDialog.value = false
    loadDetail()
  } catch (err) {
    ElMessage.error('评价失败，请重试')
  } finally {
    reviewLoading.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.order-detail-page {
  min-height: calc(100vh - 70px);
  background: linear-gradient(135deg, #f5f7fa 0%, #f0f2f5 100%);
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px 0 50px;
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

.back-btn {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
  margin-bottom: 12px;
}

.back-btn:hover {
  color: #fff;
}

.order-header-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.page-title {
  font-size: 26px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 6px;
}

.order-no {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
  margin: 0;
  font-family: 'Courier New', monospace;
}

.status-tag {
  font-size: 15px;
  padding: 8px 20px;
  font-weight: 600;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px 40px;
  position: relative;
  z-index: 1;
}

.section-card {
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

/* Steps */
.order-steps :deep(.el-step__head.is-finish) {
  color: #667eea;
  border-color: #667eea;
}

.order-steps :deep(.el-step__title.is-finish) {
  color: #667eea;
}

.order-steps :deep(.el-step__line) {
  background-color: #e0e0e0;
}

/* Item */
.item-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.item-image {
  width: 100px;
  height: 100px;
  border-radius: 12px;
  object-fit: cover;
  flex-shrink: 0;
}

.item-detail {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 6px;
}

.item-desc {
  font-size: 13px;
  color: #a0aec0;
  margin: 0 0 8px;
}

.item-meta {
  display: flex;
  gap: 8px;
}

.meta-tag {
  font-size: 12px;
  color: #718096;
  background: #f7fafc;
  padding: 2px 10px;
  border-radius: 6px;
}

.item-price {
  text-align: right;
  flex-shrink: 0;
}

.price-label {
  display: block;
  font-size: 12px;
  color: #a0aec0;
  margin-bottom: 4px;
}

.price-value {
  font-size: 18px;
  font-weight: 700;
  color: #2d3748;
}

/* Amount */
.amount-info {
  max-width: 400px;
  margin-left: auto;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.amount-label {
  font-size: 14px;
  color: #718096;
}

.amount-value {
  font-size: 14px;
  color: #2d3748;
  font-weight: 500;
}

.amount-value.discount {
  color: #f56c6c;
}

.amount-divider {
  height: 1px;
  background: #f0f0f5;
  margin: 8px 0;
}

.amount-row.total .amount-label {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
}

.amount-total {
  font-size: 24px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* Contact Info */
.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.info-icon {
  font-size: 24px;
  color: #667eea;
  background: rgba(102, 126, 234, 0.08);
  padding: 10px;
  border-radius: 12px;
  flex-shrink: 0;
}

.info-label {
  display: block;
  font-size: 12px;
  color: #a0aec0;
  margin-bottom: 2px;
}

.info-value {
  display: block;
  font-size: 14px;
  color: #2d3748;
  font-weight: 500;
}

/* Time */
.time-list {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
}

.time-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.time-label {
  font-size: 12px;
  color: #a0aec0;
}

.time-value {
  font-size: 14px;
  color: #4a5568;
  font-weight: 500;
}

/* Actions */
.action-bar {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px 0;
}

.gradient-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  font-weight: 500;
}

.gradient-btn:hover {
  opacity: 0.9;
}

/* Review Dialog */
.review-dialog :deep(.el-dialog) {
  border-radius: 16px;
}

.review-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0f0f5;
  padding-bottom: 16px;
}
</style>
