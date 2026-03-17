<template>
  <div class="dashboard-page">
    <h2 class="page-title">数据面板</h2>

    <!-- ========== 顶部统计卡片 ========== -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6" v-for="(card, idx) in statCards" :key="idx">
        <div class="stat-card" :style="{ background: card.gradient }">
          <div class="stat-card-icon">
            <el-icon :size="32"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-card-info">
            <span class="stat-card-value">{{ card.value }}</span>
            <span class="stat-card-label">{{ card.label }}</span>
          </div>
          <div class="stat-card-bg-icon">
            <el-icon :size="80"><component :is="card.icon" /></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- ========== 图表行 ========== -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="16">
        <div class="chart-card">
          <h3 class="chart-title">订单趋势（近7天）</h3>
          <div ref="orderChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <h3 class="chart-title">用户角色分布</h3>
          <div ref="roleChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- ========== 底部行 ========== -->
    <el-row :gutter="20" class="bottom-row">
      <!-- 待审核事项 -->
      <el-col :span="8">
        <div class="info-card">
          <h3 class="card-title">
            <el-icon><Bell /></el-icon>
            待审核事项
          </h3>
          <div class="pending-items">
            <div class="pending-item">
              <div class="pending-info">
                <el-icon class="pending-icon" color="#667eea"><Service /></el-icon>
                <span>服务待审核</span>
              </div>
              <div class="pending-right">
                <el-badge :value="dashData.pendingServices || 0" type="warning" />
                <el-button type="primary" text size="small" @click="$router.push('/admin/services')">
                  去处理
                  <el-icon class="el-icon--right"><ArrowRight /></el-icon>
                </el-button>
              </div>
            </div>
            <div class="pending-item">
              <div class="pending-info">
                <el-icon class="pending-icon" color="#764ba2"><House /></el-icon>
                <span>领养待审核</span>
              </div>
              <div class="pending-right">
                <el-badge :value="dashData.pendingAdoptions || 0" type="danger" />
                <el-button type="primary" text size="small" @click="$router.push('/admin/adoptions')">
                  去处理
                  <el-icon class="el-icon--right"><ArrowRight /></el-icon>
                </el-button>
              </div>
            </div>
            <div class="pending-item">
              <div class="pending-info">
                <el-icon class="pending-icon" color="#f093fb"><Goods /></el-icon>
                <span>商品待审核</span>
              </div>
              <div class="pending-right">
                <el-badge :value="dashData.pendingProducts || 0" type="info" />
                <el-button type="primary" text size="small" @click="$router.push('/admin/products')">
                  去处理
                  <el-icon class="el-icon--right"><ArrowRight /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 最近订单 -->
      <el-col :span="16">
        <div class="info-card">
          <h3 class="card-title">
            <el-icon><List /></el-icon>
            最近订单
          </h3>
          <el-table :data="recentOrders" stripe class="admin-table" size="small">
            <el-table-column prop="orderNo" label="订单号" min-width="160" />
            <el-table-column prop="username" label="用户" min-width="100" />
            <el-table-column prop="type" label="类型" width="90">
              <template #default="{ row }">
                <el-tag size="small" effect="plain" round>{{ row.type || '服务' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" width="100">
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
            <el-table-column prop="createTime" label="下单时间" min-width="160" />
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDashboard } from '@/api/admin'
import {
  User, ShoppingCart, Money, Service, Bell, House, Goods, List, ArrowRight
} from '@element-plus/icons-vue'

// ===== 数据 =====
const dashData = reactive({
  totalUsers: 0,
  totalOrders: 0,
  totalIncome: 0,
  totalServices: 0,
  pendingServices: 0,
  pendingAdoptions: 0,
  pendingProducts: 0,
  orderTrend: [],
  roleDist: [],
  recentOrders: []
})

const recentOrders = computed(() => dashData.recentOrders || [])

// ===== 统计卡片 =====
const statCards = computed(() => [
  {
    label: '用户总数',
    value: dashData.totalUsers,
    icon: 'User',
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    label: '订单总数',
    value: dashData.totalOrders,
    icon: 'ShoppingCart',
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  },
  {
    label: '总收入(元)',
    value: dashData.totalIncome?.toLocaleString?.() ?? dashData.totalIncome,
    icon: 'Money',
    gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
  },
  {
    label: '服务总数',
    value: dashData.totalServices,
    icon: 'Service',
    gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  }
])

// ===== 订单状态映射 =====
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

// ===== ECharts =====
const orderChartRef = ref(null)
const roleChartRef = ref(null)
let orderChart = null
let roleChart = null

const initOrderChart = (trendData) => {
  if (!orderChartRef.value) return
  orderChart = echarts.init(orderChartRef.value)
  const dates = trendData.map(i => i.date || i.day || '')
  const counts = trendData.map(i => i.count ?? i.orders ?? 0)
  orderChart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(26,26,46,0.9)', borderColor: '#667eea', textStyle: { color: '#fff' } },
    grid: { top: 30, right: 20, bottom: 30, left: 50 },
    xAxis: {
      type: 'category', data: dates, boundaryGap: false,
      axisLine: { lineStyle: { color: '#e2e8f0' } },
      axisLabel: { color: '#a0aec0', fontSize: 12 }
    },
    yAxis: {
      type: 'value', splitLine: { lineStyle: { color: '#edf2f7', type: 'dashed' } },
      axisLabel: { color: '#a0aec0', fontSize: 12 }
    },
    series: [{
      data: counts, type: 'line', smooth: true,
      symbol: 'circle', symbolSize: 8,
      lineStyle: { width: 3, color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
        { offset: 0, color: '#667eea' }, { offset: 1, color: '#764ba2' }
      ])},
      itemStyle: { color: '#667eea', borderColor: '#fff', borderWidth: 2 },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(102,126,234,0.35)' },
          { offset: 1, color: 'rgba(102,126,234,0.02)' }
        ])
      }
    }]
  })
}

const initRoleChart = (roleData) => {
  if (!roleChartRef.value) return
  roleChart = echarts.init(roleChartRef.value)
  const colorMap = {
    pet_owner: '#667eea', service_provider: '#f093fb', admin: '#43e97b'
  }
  const nameMap = {
    pet_owner: '宠物主', service_provider: '服务商', admin: '管理员'
  }
  const data = roleData.map(i => ({
    name: nameMap[i.role] || i.name || i.role,
    value: i.count ?? i.value ?? 0,
    itemStyle: { color: colorMap[i.role] || '#4facfe' }
  }))
  roleChart.setOption({
    tooltip: { trigger: 'item', backgroundColor: 'rgba(26,26,46,0.9)', borderColor: '#667eea', textStyle: { color: '#fff' } },
    legend: { bottom: 0, textStyle: { color: '#718096', fontSize: 12 } },
    series: [{
      type: 'pie', radius: ['45%', '72%'], center: ['50%', '45%'],
      avoidLabelOverlap: true,
      label: { show: true, formatter: '{b}\n{d}%', color: '#4a5568', fontSize: 12 },
      emphasis: { label: { fontSize: 14, fontWeight: 'bold' }, itemStyle: { shadowBlur: 20, shadowColor: 'rgba(0,0,0,0.15)' } },
      data
    }]
  })
}

const handleResize = () => {
  orderChart?.resize()
  roleChart?.resize()
}

// ===== 加载数据 =====
const loadDashboard = async () => {
  try {
    const res = await getDashboard()
    const d = res.data || {}
    dashData.totalUsers = d.totalUsers || 0
    dashData.totalOrders = d.totalOrders || 0
    dashData.totalIncome = d.totalRevenue || d.totalIncome || 0
    dashData.totalServices = d.totalServices || 0
    dashData.pendingServices = d.pendingServiceAudits || d.pendingServices || 0
    dashData.pendingAdoptions = d.pendingAdoptionAudits || d.pendingAdoptions || 0
    dashData.pendingProducts = d.pendingProductAudits || d.pendingProducts || 0
    dashData.orderTrend = d.orderTrend || []
    dashData.roleDist = d.userRoleDistribution || d.roleDist || []
    dashData.recentOrders = (d.recentOrders || []).map(o => ({
      orderNo: o.orderNo || '',
      username: o.userName || o.username || '',
      type: o.type || '服务',
      amount: o.totalAmount ?? o.amount ?? 0,
      status: o.status,
      createTime: o.createdTime || o.createTime || ''
    }))
    await nextTick()
    initOrderChart(dashData.orderTrend)
    initRoleChart(dashData.roleDist)
  } catch (e) {
    console.error('加载面板数据失败', e)
  }
}

onMounted(() => {
  loadDashboard()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  orderChart?.dispose()
  roleChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.dashboard-page {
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

/* ========== 统计卡片 ========== */
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  border-radius: 16px;
  padding: 24px;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 16px;
  overflow: hidden;
  transition: all 0.35s ease;
  cursor: default;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
}

.stat-card-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.22);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-card-info {
  display: flex;
  flex-direction: column;
  z-index: 1;
}

.stat-card-value {
  font-size: 28px;
  font-weight: 800;
  line-height: 1.2;
}

.stat-card-label {
  font-size: 13px;
  opacity: 0.85;
  margin-top: 4px;
}

.stat-card-bg-icon {
  position: absolute;
  right: -8px;
  bottom: -12px;
  opacity: 0.1;
}

/* ========== 图表卡片 ========== */
.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(102, 126, 234, 0.08);
}

.chart-title {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 16px;
}

.chart-container {
  width: 100%;
  height: 300px;
}

/* ========== 底部信息卡片 ========== */
.info-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(102, 126, 234, 0.08);
  height: 100%;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 待审核事项 */
.pending-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.pending-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-radius: 12px;
  background: #f8f9fd;
  transition: all 0.3s ease;
}

.pending-item:hover {
  background: rgba(102, 126, 234, 0.06);
}

.pending-info {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #4a5568;
  font-weight: 500;
}

.pending-icon {
  font-size: 20px;
}

.pending-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 价格文本 */
.text-price {
  color: #f5576c;
  font-weight: 600;
}

/* 表格 */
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
</style>
