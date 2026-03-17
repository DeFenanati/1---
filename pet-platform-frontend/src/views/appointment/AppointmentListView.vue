<template>
  <div class="appointment-list-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">我的预约</h1>
        <p class="page-subtitle">管理您的服务预约记录</p>
      </div>
    </div>

    <div class="container">
      <!-- Tabs Filter -->
      <div class="tabs-wrapper">
        <el-tabs v-model="activeTab" class="appt-tabs" @tab-change="handleTabChange">
          <el-tab-pane
            v-for="tab in statusTabs"
            :key="tab.value"
            :label="tab.label"
            :name="tab.value"
          />
        </el-tabs>
      </div>

      <!-- Appointment List -->
      <div v-loading="loading" class="appointment-list">
        <template v-if="list.length > 0">
          <div
            v-for="item in list"
            :key="item.id"
            class="appointment-card"
          >
            <div class="card-inner">
              <div class="card-header">
                <div class="service-name">{{ item.serviceName || item.title || '服务预约' }}</div>
                <el-tag :type="getStatusType(item.status)" size="small" effect="light" round>
                  {{ getStatusLabel(item.status) }}
                </el-tag>
              </div>
              <div class="card-body">
                <div class="info-row">
                  <el-icon class="info-icon"><Calendar /></el-icon>
                  <span>{{ item.appointmentDate || item.date || '-' }}</span>
                  <el-tag size="small" effect="plain" class="time-tag">
                    {{ item.timeSlot || item.time || '-' }}
                  </el-tag>
                </div>
                <div v-if="item.petName" class="info-row">
                  <el-icon class="info-icon"><Orange /></el-icon>
                  <span>宠物：{{ item.petName }}</span>
                </div>
                <div v-if="item.remark" class="info-row remark">
                  <el-icon class="info-icon"><ChatLineSquare /></el-icon>
                  <span>{{ item.remark }}</span>
                </div>
              </div>
              <div class="card-footer">
                <span class="create-time">{{ item.createTime || '' }}</span>
                <div class="card-actions">
                  <el-button
                    v-if="item.status === 'pending' || item.status === 'confirmed'"
                    size="small"
                    @click="handleCancel(item)"
                  >
                    取消预约
                  </el-button>
                  <!-- Provider actions -->
                  <template v-if="userStore.isProvider">
                    <el-button
                      v-if="item.status === 'pending'"
                      size="small"
                      type="primary"
                      class="gradient-btn-sm"
                      @click="handleConfirm(item)"
                    >
                      确认预约
                    </el-button>
                    <el-button
                      v-if="item.status === 'confirmed' || item.status === 'processing'"
                      size="small"
                      type="success"
                      @click="handleComplete(item)"
                    >
                      完成服务
                    </el-button>
                  </template>
                </div>
              </div>
            </div>
          </div>
        </template>
        <EmptyState v-else-if="!loading" description="暂无预约记录">
          <el-button type="primary" class="gradient-btn" @click="$router.push('/service')">
            去预约服务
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
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Orange, ChatLineSquare } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import {
  getMyAppointments,
  getProviderAppointments,
  cancelAppointment,
  confirmAppointment,
  completeAppointment
} from '@/api/appointment'
import EmptyState from '@/components/common/EmptyState.vue'

const userStore = useUserStore()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const activeTab = ref('')

const queryParams = reactive({
  page: 1,
  size: 10,
  status: ''
})

const statusTabs = [
  { label: '全部', value: '' },
  { label: '待确认', value: 'pending' },
  { label: '已确认', value: 'confirmed' },
  { label: '进行中', value: 'processing' },
  { label: '已完成', value: 'completed' },
  { label: '已取消', value: 'cancelled' }
]

const statusMap = {
  pending: { label: '待确认', type: 'warning' },
  confirmed: { label: '已确认', type: 'primary' },
  processing: { label: '进行中', type: '' },
  completed: { label: '已完成', type: 'success' },
  cancelled: { label: '已取消', type: 'info' }
}

const getStatusLabel = (status) => statusMap[status]?.label || status || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const handleTabChange = (val) => {
  queryParams.status = val
  queryParams.page = 1
  loadList()
}

const loadList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.status) delete params.status
    const apiFn = userStore.isProvider ? getProviderAppointments : getMyAppointments
    const res = await apiFn(params)
    list.value = res.data?.records || res.data?.list || res.data || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('加载预约列表失败:', err)
  } finally {
    loading.value = false
  }
}

const handleCancel = async (item) => {
  try {
    await ElMessageBox.confirm('确定要取消此预约吗？', '取消预约', {
      confirmButtonText: '确定',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    await cancelAppointment(item.id)
    ElMessage.success('预约已取消')
    loadList()
  } catch (err) {
    if (err !== 'cancel') console.error(err)
  }
}

const handleConfirm = async (item) => {
  try {
    await ElMessageBox.confirm('确认接受此预约？', '确认预约', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    await confirmAppointment(item.id)
    ElMessage.success('预约已确认')
    loadList()
  } catch (err) {
    if (err !== 'cancel') console.error(err)
  }
}

const handleComplete = async (item) => {
  try {
    await ElMessageBox.confirm('确认已完成此次服务？', '完成服务', {
      confirmButtonText: '确认完成',
      cancelButtonText: '取消',
      type: 'success'
    })
    await completeAppointment(item.id)
    ElMessage.success('服务已完成')
    loadList()
  } catch (err) {
    if (err !== 'cancel') console.error(err)
  }
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.appointment-list-page {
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

.appt-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.appt-tabs :deep(.el-tabs__item) {
  font-size: 14px;
  color: #718096;
  font-weight: 500;
}

.appt-tabs :deep(.el-tabs__item.is-active) {
  color: #667eea;
  font-weight: 600;
}

.appt-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  height: 3px;
}

.appointment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 200px;
}

.appointment-card {
  cursor: default;
}

.card-inner {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  padding: 20px;
  transition: all 0.3s ease;
}

.card-inner:hover {
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.1);
  border-color: rgba(102, 126, 234, 0.15);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.service-name {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
}

.card-body {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #4a5568;
}

.info-row.remark {
  color: #718096;
  font-size: 13px;
}

.info-icon {
  color: #667eea;
  font-size: 16px;
  flex-shrink: 0;
}

.time-tag {
  border-color: rgba(102, 126, 234, 0.2);
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 14px;
  border-top: 1px solid #f0f0f5;
}

.create-time {
  font-size: 12px;
  color: #a0aec0;
}

.card-actions {
  display: flex;
  gap: 8px;
}

.gradient-btn-sm {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.gradient-btn-sm:hover {
  opacity: 0.9;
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
