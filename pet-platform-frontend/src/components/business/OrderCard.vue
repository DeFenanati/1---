<template>
  <div class="order-card" @click="emit('click', order)">
    <div class="order-card-inner">
      <!-- Header -->
      <div class="order-header">
        <div class="order-no">
          <span class="label">订单号：</span>
          <span class="value">{{ order.orderNo || order.id }}</span>
        </div>
        <el-tag
          :type="statusTagType"
          size="small"
          effect="light"
          round
        >
          {{ statusLabel }}
        </el-tag>
      </div>

      <!-- Content -->
      <div class="order-body">
        <div class="order-item">
          <img
            :src="order.coverImage || order.image || defaultCover"
            class="order-item-image"
          />
          <div class="order-item-info">
            <h4 class="order-item-title">{{ order.title || order.name || '商品/服务' }}</h4>
            <p class="order-item-desc">{{ order.description || '' }}</p>
            <div class="order-item-meta">
              <span v-if="order.quantity" class="meta-quantity">x{{ order.quantity }}</span>
              <span v-if="order.spec" class="meta-spec">{{ order.spec }}</span>
            </div>
          </div>
          <div class="order-amount">
            <span class="amount-symbol">¥</span>
            <span class="amount-value">{{ order.totalAmount || order.price || 0 }}</span>
          </div>
        </div>
      </div>

      <!-- Footer -->
      <div class="order-footer">
        <div class="order-time">
          {{ order.createTime || '' }}
        </div>
        <div class="order-actions">
          <!-- Pending Payment -->
          <template v-if="order.status === 'pending' || order.status === 'unpaid'">
            <el-button size="small" @click.stop="emit('cancel', order)">
              取消订单
            </el-button>
            <el-button
              size="small"
              type="primary"
              class="action-btn-primary"
              @click.stop="emit('pay', order)"
            >
              立即支付
            </el-button>
          </template>

          <!-- In Progress -->
          <template v-if="order.status === 'paid' || order.status === 'processing'">
            <el-button size="small" disabled>处理中</el-button>
          </template>

          <!-- Completed - can review -->
          <template v-if="order.status === 'completed'">
            <el-button
              v-if="!order.reviewed"
              size="small"
              type="primary"
              class="action-btn-primary"
              @click.stop="emit('review', order)"
            >
              去评价
            </el-button>
            <el-tag v-else type="info" size="small" effect="plain">已评价</el-tag>
          </template>

          <!-- Shipped -->
          <template v-if="order.status === 'shipped'">
            <el-button
              size="small"
              type="primary"
              class="action-btn-primary"
              @click.stop="emit('complete', order)"
            >
              确认收货
            </el-button>
          </template>

          <!-- Cancelled / Refunded -->
          <template v-if="order.status === 'cancelled' || order.status === 'refunded'">
            <el-button size="small" text type="info">
              {{ order.status === 'cancelled' ? '已取消' : '已退款' }}
            </el-button>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  order: {
    type: Object,
    required: true,
    default: () => ({}),
  },
})

const emit = defineEmits(['click', 'pay', 'cancel', 'complete', 'review'])

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2YwZjBmMCIvPjwvc3ZnPg=='

const statusMap = {
  pending: { label: '待支付', type: 'warning' },
  unpaid: { label: '待支付', type: 'warning' },
  paid: { label: '已支付', type: 'primary' },
  processing: { label: '处理中', type: 'primary' },
  shipped: { label: '已发货', type: '' },
  completed: { label: '已完成', type: 'success' },
  cancelled: { label: '已取消', type: 'info' },
  refunded: { label: '已退款', type: 'info' },
}

const statusLabel = computed(() => {
  return statusMap[props.order.status]?.label || props.order.status || '未知'
})

const statusTagType = computed(() => {
  return statusMap[props.order.status]?.type || 'info'
})
</script>

<style scoped>
.order-card {
  cursor: pointer;
}

.order-card-inner {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  padding: 20px;
  transition: all 0.3s ease;
}

.order-card-inner:hover {
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.1);
  border-color: rgba(102, 126, 234, 0.15);
}

/* Header */
.order-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f5;
}

.order-no .label {
  font-size: 13px;
  color: #a0aec0;
}

.order-no .value {
  font-size: 13px;
  color: #4a5568;
  font-weight: 500;
  font-family: 'Courier New', monospace;
}

/* Body */
.order-body {
  margin-bottom: 16px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.order-item-image {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  object-fit: cover;
  flex-shrink: 0;
}

.order-item-info {
  flex: 1;
  min-width: 0;
}

.order-item-title {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-item-desc {
  font-size: 13px;
  color: #a0aec0;
  margin: 0 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-item-meta {
  display: flex;
  gap: 8px;
}

.meta-quantity,
.meta-spec {
  font-size: 12px;
  color: #718096;
  background: #f7fafc;
  padding: 2px 8px;
  border-radius: 4px;
}

.order-amount {
  display: flex;
  align-items: baseline;
  flex-shrink: 0;
}

.amount-symbol {
  font-size: 14px;
  font-weight: 600;
  color: #2d3748;
}

.amount-value {
  font-size: 20px;
  font-weight: 700;
  color: #2d3748;
}

/* Footer */
.order-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 12px;
  border-top: 1px solid #f0f0f5;
}

.order-time {
  font-size: 12px;
  color: #a0aec0;
}

.order-actions {
  display: flex;
  gap: 8px;
}

.action-btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.action-btn-primary:hover {
  opacity: 0.9;
}
</style>
