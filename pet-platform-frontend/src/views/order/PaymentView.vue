<template>
  <div class="payment-page">
    <!-- Success State -->
    <div v-if="paySuccess" class="success-container">
      <div class="success-card">
        <div class="success-animation">
          <div class="check-circle">
            <svg viewBox="0 0 52 52" class="check-svg">
              <circle cx="26" cy="26" r="25" fill="none" class="check-circle-bg" />
              <path fill="none" d="M14.1 27.2l7.1 7.2 16.7-16.8" class="check-path" />
            </svg>
          </div>
        </div>
        <h2 class="success-title">支付成功</h2>
        <p class="success-desc">订单号：{{ orderInfo.orderNo || orderInfo.id }}</p>
        <p class="success-amount">&yen;{{ orderInfo.totalAmount || orderInfo.actualAmount || 0 }}</p>
        <div class="success-actions">
          <el-button size="large" @click="$router.push('/order')">返回订单列表</el-button>
          <el-button size="large" type="primary" class="gradient-btn" @click="$router.push(`/order/${orderId}`)">
            查看订单
          </el-button>
        </div>
      </div>
    </div>

    <!-- Payment State -->
    <div v-else class="payment-container">
      <!-- Page Header -->
      <div class="page-header">
        <div class="header-content">
          <el-button class="back-btn" text @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
          <h1 class="page-title">订单支付</h1>
        </div>
      </div>

      <div v-loading="loading" class="container">
        <!-- Order Summary -->
        <GlassCard class="section-card" :hoverable="false">
          <div class="section-title">订单信息</div>
          <div class="order-summary">
            <div class="summary-row">
              <span class="summary-label">订单编号</span>
              <span class="summary-value mono">{{ orderInfo.orderNo || orderInfo.id || '-' }}</span>
            </div>
            <div class="summary-row">
              <span class="summary-label">商品/服务</span>
              <span class="summary-value">{{ orderInfo.title || orderInfo.name || '-' }}</span>
            </div>
            <div class="summary-row">
              <span class="summary-label">下单时间</span>
              <span class="summary-value">{{ orderInfo.createTime || '-' }}</span>
            </div>
          </div>
        </GlassCard>

        <!-- Payment Amount -->
        <GlassCard class="section-card amount-card" :hoverable="false">
          <div class="pay-amount-display">
            <span class="pay-label">支付金额</span>
            <div class="pay-amount">
              <span class="currency">&yen;</span>
              <span class="amount-num">{{ orderInfo.actualAmount || orderInfo.totalAmount || 0 }}</span>
            </div>
          </div>
        </GlassCard>

        <!-- Payment Methods -->
        <GlassCard class="section-card" :hoverable="false">
          <div class="section-title">选择支付方式</div>
          <el-radio-group v-model="payMethod" class="pay-methods">
            <label
              v-for="method in payMethods"
              :key="method.value"
              class="pay-method-card"
              :class="{ active: payMethod === method.value }"
              @click="payMethod = method.value"
            >
              <div class="method-icon" :style="{ background: method.bg }">
                <el-icon :size="24" :color="method.color"><component :is="method.icon" /></el-icon>
              </div>
              <div class="method-info">
                <span class="method-name">{{ method.label }}</span>
                <span class="method-desc">{{ method.desc }}</span>
              </div>
              <el-radio :value="method.value" class="method-radio" />
            </label>
          </el-radio-group>
        </GlassCard>

        <!-- Pay Button -->
        <div class="pay-action">
          <el-button
            type="primary"
            size="large"
            class="pay-btn gradient-btn"
            :loading="paying"
            :disabled="!payMethod"
            @click="handlePay"
          >
            {{ paying ? '支付处理中...' : '确认支付' }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- Paying Overlay -->
    <transition name="fade">
      <div v-if="paying" class="paying-overlay">
        <div class="paying-content">
          <div class="paying-spinner"></div>
          <p class="paying-text">正在处理支付...</p>
          <p class="paying-hint">请勿关闭页面</p>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, CreditCard, Wallet, Money } from '@element-plus/icons-vue'
import { getOrderDetail, payOrder } from '@/api/order'
import GlassCard from '@/components/common/GlassCard.vue'

const route = useRoute()
const router = useRouter()

const orderId = route.params.id
const loading = ref(false)
const paying = ref(false)
const paySuccess = ref(false)
const orderInfo = ref({})
const payMethod = ref('wechat')

const payMethods = [
  {
    value: 'wechat',
    label: '微信支付',
    desc: '推荐使用微信支付',
    icon: Wallet,
    color: '#07c160',
    bg: 'rgba(7, 193, 96, 0.1)'
  },
  {
    value: 'alipay',
    label: '支付宝',
    desc: '支付宝快捷支付',
    icon: CreditCard,
    color: '#1677ff',
    bg: 'rgba(22, 119, 255, 0.1)'
  },
  {
    value: 'bank',
    label: '银行卡支付',
    desc: '储蓄卡/信用卡',
    icon: Money,
    color: '#667eea',
    bg: 'rgba(102, 126, 234, 0.1)'
  }
]

const loadOrder = async () => {
  loading.value = true
  try {
    const res = await getOrderDetail(orderId)
    orderInfo.value = res.data || {}
  } catch (err) {
    ElMessage.error('加载订单信息失败')
  } finally {
    loading.value = false
  }
}

const handlePay = async () => {
  if (!payMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }
  paying.value = true
  try {
    // Simulate 3s delay for payment processing
    await new Promise((resolve) => setTimeout(resolve, 3000))
    await payOrder(orderId, { payMethod: payMethod.value })
    paySuccess.value = true
    ElMessage.success('支付成功！')
  } catch (err) {
    ElMessage.error('支付失败，请重试')
  } finally {
    paying.value = false
  }
}

onMounted(() => {
  loadOrder()
})
</script>

<style scoped>
.payment-page {
  min-height: calc(100vh - 70px);
  background: linear-gradient(135deg, #f5f7fa 0%, #f0f2f5 100%);
}

/* Page Header */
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
  max-width: 800px;
  margin: 0 auto;
  padding: 0 24px;
}

.back-btn {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
  margin-bottom: 8px;
}

.back-btn:hover {
  color: #fff;
}

.page-title {
  font-size: 26px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.container {
  max-width: 800px;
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

/* Order Summary */
.order-summary {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.summary-label {
  font-size: 14px;
  color: #a0aec0;
}

.summary-value {
  font-size: 14px;
  color: #2d3748;
  font-weight: 500;
}

.summary-value.mono {
  font-family: 'Courier New', monospace;
}

/* Amount Display */
.amount-card {
  text-align: center;
}

.pay-amount-display {
  padding: 20px 0;
}

.pay-label {
  font-size: 14px;
  color: #a0aec0;
  display: block;
  margin-bottom: 12px;
}

.pay-amount {
  display: inline-flex;
  align-items: baseline;
}

.currency {
  font-size: 24px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.amount-num {
  font-size: 48px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1;
}

/* Pay Methods */
.pay-methods {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
}

.pay-method-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  border-radius: 12px;
  border: 2px solid #f0f0f5;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fff;
}

.pay-method-card:hover {
  border-color: rgba(102, 126, 234, 0.3);
}

.pay-method-card.active {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.03);
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.08);
}

.method-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.method-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.method-name {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
}

.method-desc {
  font-size: 12px;
  color: #a0aec0;
  margin-top: 2px;
}

.method-radio {
  flex-shrink: 0;
}

/* Pay Button */
.pay-action {
  padding: 20px 0;
}

.pay-btn {
  width: 100%;
  height: 52px;
  font-size: 17px;
  font-weight: 600;
  border-radius: 14px;
}

.gradient-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.gradient-btn:hover {
  opacity: 0.9;
}

/* Paying Overlay */
.paying-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.paying-content {
  text-align: center;
  color: #fff;
}

.paying-spinner {
  width: 60px;
  height: 60px;
  border: 4px solid rgba(255, 255, 255, 0.2);
  border-top-color: #fff;
  border-radius: 50%;
  margin: 0 auto 20px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.paying-text {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 8px;
}

.paying-hint {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* Success State */
.success-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: calc(100vh - 70px);
  padding: 40px 24px;
}

.success-card {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.08);
  padding: 60px 48px;
  text-align: center;
  max-width: 480px;
  width: 100%;
}

.success-animation {
  margin-bottom: 24px;
}

.check-circle {
  width: 80px;
  height: 80px;
  margin: 0 auto;
}

.check-svg {
  width: 80px;
  height: 80px;
}

.check-circle-bg {
  stroke: #667eea;
  stroke-width: 2;
  stroke-dasharray: 166;
  stroke-dashoffset: 166;
  animation: stroke-anim 0.6s cubic-bezier(0.65, 0, 0.45, 1) forwards;
}

.check-path {
  stroke: #667eea;
  stroke-width: 3;
  stroke-linecap: round;
  stroke-linejoin: round;
  stroke-dasharray: 48;
  stroke-dashoffset: 48;
  animation: stroke-anim 0.3s cubic-bezier(0.65, 0, 0.45, 1) 0.4s forwards;
}

@keyframes stroke-anim {
  100% { stroke-dashoffset: 0; }
}

.success-title {
  font-size: 24px;
  font-weight: 700;
  color: #2d3748;
  margin: 0 0 8px;
}

.success-desc {
  font-size: 14px;
  color: #a0aec0;
  margin: 0 0 12px;
  font-family: 'Courier New', monospace;
}

.success-amount {
  font-size: 36px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 32px;
}

.success-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}
</style>
