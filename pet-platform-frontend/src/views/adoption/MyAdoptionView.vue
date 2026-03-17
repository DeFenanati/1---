<template>
  <div class="my-adoption-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">我的领养</h1>
        <p class="page-subtitle">管理您的领养发布和申请记录</p>
      </div>
    </div>

    <div class="container">
      <!-- Tabs -->
      <div class="tabs-wrapper">
        <el-tabs v-model="activeTab" class="adoption-tabs" @tab-change="handleTabChange">
          <el-tab-pane label="我发布的" name="published" />
          <el-tab-pane label="我申请的" name="applied" />
        </el-tabs>
      </div>

      <!-- Published List -->
      <div v-if="activeTab === 'published'" v-loading="loading" class="content-area">
        <template v-if="publishedList.length > 0">
          <div v-for="item in publishedList" :key="item.id" class="adopt-item">
            <div class="item-inner">
              <div class="item-image" @click="$router.push(`/adoption/${item.id}`)">
                <img :src="item.coverImage || item.images?.[0] || defaultCover" />
              </div>
              <div class="item-body">
                <div class="item-header">
                  <h3 class="item-name" @click="$router.push(`/adoption/${item.id}`)">
                    {{ item.petName || item.name }}
                  </h3>
                  <el-tag :type="publishStatusType(item.status)" size="small" effect="light" round>
                    {{ publishStatusLabel(item.status) }}
                  </el-tag>
                </div>
                <p class="item-meta">
                  {{ item.species || '' }} &middot; {{ item.breed || '未知品种' }}
                  <span v-if="item.age"> &middot; {{ item.age }}</span>
                </p>
                <p class="item-desc">{{ item.adoptionDescription || item.description || '' }}</p>
                <div class="item-footer">
                  <span class="item-time">{{ item.createTime || '' }}</span>
                  <div class="item-actions">
                    <el-button size="small" @click="viewApplications(item)">
                      查看申请
                    </el-button>
                    <el-button size="small" type="primary" class="gradient-btn-sm" @click="$router.push(`/adoption/${item.id}`)">
                      查看详情
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </template>
        <EmptyState v-else-if="!loading" description="您还没有发布领养信息">
          <el-button type="primary" class="gradient-btn" @click="$router.push('/adoption/publish')">
            去发布
          </el-button>
        </EmptyState>

        <div v-if="publishedTotal > 0" class="pagination-wrapper">
          <el-pagination
            v-model:current-page="publishedParams.page"
            v-model:page-size="publishedParams.size"
            :total="publishedTotal"
            layout="prev, pager, next"
            background
            @current-change="loadPublished"
          />
        </div>
      </div>

      <!-- Applied List -->
      <div v-if="activeTab === 'applied'" v-loading="loading" class="content-area">
        <template v-if="appliedList.length > 0">
          <div v-for="item in appliedList" :key="item.id" class="adopt-item">
            <div class="item-inner">
              <div class="item-image" @click="$router.push(`/adoption/${item.adoptionId || item.id}`)">
                <img :src="item.coverImage || item.images?.[0] || defaultCover" />
              </div>
              <div class="item-body">
                <div class="item-header">
                  <h3 class="item-name" @click="$router.push(`/adoption/${item.adoptionId || item.id}`)">
                    {{ item.petName || item.name || '领养申请' }}
                  </h3>
                  <el-tag :type="applyStatusType(item.status)" size="small" effect="light" round>
                    {{ applyStatusLabel(item.status) }}
                  </el-tag>
                </div>
                <p class="item-meta">申请理由：{{ item.reason || '-' }}</p>
                <div class="item-footer">
                  <span class="item-time">{{ item.createTime || item.applyTime || '' }}</span>
                  <el-button size="small" @click="$router.push(`/adoption/${item.adoptionId || item.id}`)">
                    查看详情
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </template>
        <EmptyState v-else-if="!loading" description="您还没有申请过领养">
          <el-button type="primary" class="gradient-btn" @click="$router.push('/adoption')">
            去领养大厅
          </el-button>
        </EmptyState>

        <div v-if="appliedTotal > 0" class="pagination-wrapper">
          <el-pagination
            v-model:current-page="appliedParams.page"
            v-model:page-size="appliedParams.size"
            :total="appliedTotal"
            layout="prev, pager, next"
            background
            @current-change="loadApplied"
          />
        </div>
      </div>
    </div>

    <!-- Applications Dialog -->
    <el-dialog v-model="showAppDialog" title="申请列表" width="680px" class="app-dialog">
      <div v-loading="appDialogLoading" class="app-list">
        <template v-if="applicationsList.length > 0">
          <div v-for="app in applicationsList" :key="app.id" class="app-item">
            <div class="app-info">
              <div class="app-top">
                <span class="app-name">{{ app.realName || app.userName || '申请人' }}</span>
                <el-tag
                  :type="app.status === 'approved' ? 'success' : app.status === 'rejected' ? 'danger' : 'warning'"
                  size="small"
                >
                  {{ applyStatusLabel(app.status) }}
                </el-tag>
              </div>
              <p class="app-detail">电话：{{ app.phone || '-' }}</p>
              <p class="app-detail">理由：{{ app.reason || '-' }}</p>
              <p v-if="app.experience" class="app-detail">经验：{{ app.experience }}</p>
              <p v-if="app.livingCondition" class="app-detail">居住：{{ app.livingCondition }}</p>
            </div>
            <div v-if="app.status === 'pending'" class="app-actions">
              <el-button size="small" type="success" @click="handleDecision(app, 'approved')">通过</el-button>
              <el-button size="small" type="danger" @click="handleDecision(app, 'rejected')">拒绝</el-button>
            </div>
          </div>
        </template>
        <EmptyState v-else-if="!appDialogLoading" description="暂无申请" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyAdoptions, getAdoptionApplications, approveApplication, rejectApplication } from '@/api/adoption'
import EmptyState from '@/components/common/EmptyState.vue'

const loading = ref(false)
const activeTab = ref('published')

// Published
const publishedList = ref([])
const publishedTotal = ref(0)
const publishedParams = reactive({ page: 1, size: 10 })

// Applied
const appliedList = ref([])
const appliedTotal = ref(0)
const appliedParams = reactive({ page: 1, size: 10 })

// App dialog
const showAppDialog = ref(false)
const appDialogLoading = ref(false)
const applicationsList = ref([])
const currentAdoptionId = ref(null)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2YwZjBmMCIvPjwvc3ZnPg=='

const publishStatusLabel = (s) => {
  const map = { pending: '待审核', available: '发布中', adopted: '已领养', closed: '已关闭' }
  return map[s] || s || '未知'
}

const publishStatusType = (s) => {
  const map = { pending: 'warning', available: 'success', adopted: 'info', closed: 'info' }
  return map[s] || 'info'
}

const applyStatusLabel = (s) => {
  const map = { pending: '待处理', approved: '已通过', rejected: '已拒绝' }
  return map[s] || s || '未知'
}

const applyStatusType = (s) => {
  const map = { pending: 'warning', approved: 'success', rejected: 'danger' }
  return map[s] || 'info'
}

const handleTabChange = (val) => {
  if (val === 'published') loadPublished()
  else loadApplied()
}

const loadPublished = async () => {
  loading.value = true
  try {
    const res = await getMyAdoptions({ ...publishedParams, type: 'published' })
    publishedList.value = res.data?.records || res.data?.list || res.data || []
    publishedTotal.value = res.data?.total || 0
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const loadApplied = async () => {
  loading.value = true
  try {
    const res = await getMyAdoptions({ ...appliedParams, type: 'applied' })
    appliedList.value = res.data?.records || res.data?.list || res.data || []
    appliedTotal.value = res.data?.total || 0
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const viewApplications = async (item) => {
  currentAdoptionId.value = item.id
  showAppDialog.value = true
  appDialogLoading.value = true
  try {
    const res = await getAdoptionApplications(item.id)
    applicationsList.value = res.data || []
  } catch (err) {
    console.error(err)
  } finally {
    appDialogLoading.value = false
  }
}

const handleDecision = async (app, status) => {
  try {
    if (status === 'approved') {
      await approveApplication(app.id)
    } else {
      await rejectApplication(app.id)
    }
    ElMessage.success(status === 'approved' ? '已通过申请' : '已拒绝申请')
    // Reload applications
    const res = await getAdoptionApplications(currentAdoptionId.value)
    applicationsList.value = res.data || []
  } catch (err) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadPublished()
})
</script>

<style scoped>
.my-adoption-page {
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

.adoption-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.adoption-tabs :deep(.el-tabs__item) {
  font-size: 14px;
  color: #718096;
  font-weight: 500;
}

.adoption-tabs :deep(.el-tabs__item.is-active) {
  color: #667eea;
  font-weight: 600;
}

.adoption-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  height: 3px;
}

.content-area {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 200px;
}

/* Adopt Item */
.adopt-item {
  cursor: default;
}

.item-inner {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  padding: 20px;
  display: flex;
  gap: 20px;
  transition: all 0.3s ease;
}

.item-inner:hover {
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.1);
  border-color: rgba(102, 126, 234, 0.15);
}

.item-image {
  width: 100px;
  height: 100px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.item-image:hover img {
  transform: scale(1.05);
}

.item-body {
  flex: 1;
  min-width: 0;
}

.item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.item-name {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  margin: 0;
  cursor: pointer;
}

.item-name:hover {
  color: #667eea;
}

.item-meta {
  font-size: 13px;
  color: #a0aec0;
  margin: 0 0 6px;
}

.item-desc {
  font-size: 13px;
  color: #718096;
  margin: 0 0 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.item-time {
  font-size: 12px;
  color: #a0aec0;
}

.item-actions {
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
  margin-top: 24px;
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

/* Dialog */
.app-dialog :deep(.el-dialog) {
  border-radius: 16px;
}

.app-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0f0f5;
  padding-bottom: 16px;
}

.app-list {
  max-height: 500px;
  overflow-y: auto;
}

.app-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f5;
}

.app-item:last-child {
  border-bottom: none;
}

.app-info {
  flex: 1;
}

.app-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.app-name {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
}

.app-detail {
  font-size: 13px;
  color: #4a5568;
  margin: 4px 0;
  line-height: 1.6;
}

.app-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
  margin-left: 16px;
}
</style>
