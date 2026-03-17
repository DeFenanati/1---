<template>
  <div class="adoption-detail-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <el-button class="back-btn" text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
        <h1 class="page-title">领养详情</h1>
      </div>
    </div>

    <div v-loading="loading" class="container">
      <div class="detail-layout">
        <!-- Left: Images -->
        <div class="detail-left">
          <GlassCard class="image-card" :hoverable="false" padding="0">
            <el-carousel
              v-if="images.length > 0"
              :autoplay="false"
              height="420px"
              indicator-position="outside"
              class="image-carousel"
            >
              <el-carousel-item v-for="(img, index) in images" :key="index">
                <img :src="img" class="carousel-img" @click="previewImage(index)" />
              </el-carousel-item>
            </el-carousel>
            <div v-else class="no-image">
              <el-icon :size="48" color="#d1d5db"><PictureFilled /></el-icon>
              <span>暂无图片</span>
            </div>
          </GlassCard>
        </div>

        <!-- Right: Info -->
        <div class="detail-right">
          <!-- Basic Info -->
          <GlassCard class="info-card" :hoverable="false">
            <div class="pet-name-row">
              <h2 class="pet-name">{{ detail.petName || detail.name }}</h2>
              <span v-if="detail.gender" class="gender-badge" :class="detail.gender">
                {{ detail.gender === 'male' ? '\u2642 \u516c' : '\u2640 \u6bcd' }}
              </span>
            </div>
            <div class="info-tags">
              <el-tag effect="plain" round size="small">{{ detail.species || '未知' }}</el-tag>
              <el-tag effect="plain" round size="small">{{ detail.breed || '未知品种' }}</el-tag>
              <el-tag v-if="detail.age" effect="plain" round size="small">{{ detail.age }}</el-tag>
            </div>

            <!-- Health Info -->
            <div class="sub-section">
              <h4 class="sub-title">健康信息</h4>
              <div class="health-grid">
                <div class="health-item">
                  <span class="health-label">健康状况</span>
                  <span class="health-value">{{ detail.healthDescription || detail.health || '良好' }}</span>
                </div>
                <div class="health-item">
                  <span class="health-label">是否绝育</span>
                  <el-tag :type="detail.neutered ? 'success' : 'warning'" size="small" effect="light">
                    {{ detail.neutered ? '已绝育' : '未绝育' }}
                  </el-tag>
                </div>
                <div class="health-item">
                  <span class="health-label">是否接种</span>
                  <el-tag :type="detail.vaccinated ? 'success' : 'warning'" size="small" effect="light">
                    {{ detail.vaccinated ? '已接种' : '未接种' }}
                  </el-tag>
                </div>
              </div>
            </div>

            <!-- Adoption Description -->
            <div v-if="detail.adoptionDescription || detail.description" class="sub-section">
              <h4 class="sub-title">领养说明</h4>
              <p class="desc-text">{{ detail.adoptionDescription || detail.description }}</p>
            </div>

            <!-- Requirements -->
            <div v-if="detail.requirements" class="sub-section">
              <h4 class="sub-title">领养要求</h4>
              <p class="desc-text">{{ detail.requirements }}</p>
            </div>

            <!-- Publisher Info -->
            <div class="sub-section">
              <h4 class="sub-title">发布者信息</h4>
              <div class="publisher-info">
                <el-avatar :size="40" :src="detail.publisherAvatar || ''">
                  <el-icon :size="20"><UserFilled /></el-icon>
                </el-avatar>
                <div class="publisher-detail">
                  <span class="publisher-name">{{ detail.publisherName || detail.userName || '匿名用户' }}</span>
                  <span class="publisher-meta">
                    <el-icon><Phone /></el-icon> {{ detail.contactPhone || detail.phone || '未提供' }}
                  </span>
                  <span v-if="detail.location || detail.city" class="publisher-meta">
                    <el-icon><Location /></el-icon> {{ detail.location || detail.city }}
                  </span>
                </div>
              </div>
            </div>

            <!-- Actions -->
            <div class="action-area">
              <template v-if="isPublisher">
                <el-button size="large" type="primary" class="gradient-btn action-btn" @click="showApplications = true">
                  查看申请列表
                </el-button>
              </template>
              <template v-else>
                <el-button
                  v-if="detail.hasApplied"
                  size="large"
                  disabled
                  class="action-btn"
                >
                  已提交申请
                </el-button>
                <el-button
                  v-else
                  size="large"
                  type="primary"
                  class="gradient-btn action-btn"
                  :disabled="detail.status !== 'available'"
                  @click="showApplyDialog = true"
                >
                  申请领养
                </el-button>
              </template>
            </div>
          </GlassCard>
        </div>
      </div>
    </div>

    <!-- Apply Dialog -->
    <el-dialog v-model="showApplyDialog" title="申请领养" width="520px" class="apply-dialog">
      <el-form ref="applyFormRef" :model="applyForm" :rules="applyRules" label-position="top">
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="applyForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="applyForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="申请理由" prop="reason">
          <el-input v-model="applyForm.reason" type="textarea" :rows="3" placeholder="请说明您为什么想领养" />
        </el-form-item>
        <el-form-item label="养宠经验">
          <el-input v-model="applyForm.experience" type="textarea" :rows="2" placeholder="请描述您的养宠经验（选填）" />
        </el-form-item>
        <el-form-item label="居住条件">
          <el-input v-model="applyForm.livingCondition" placeholder="如：独居/家庭、住房类型等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showApplyDialog = false">取消</el-button>
        <el-button type="primary" class="gradient-btn" :loading="applyLoading" @click="handleApply">
          提交申请
        </el-button>
      </template>
    </el-dialog>

    <!-- Applications List Dialog -->
    <el-dialog v-model="showApplications" title="申请列表" width="680px" class="applications-dialog">
      <div v-loading="appsLoading" class="applications-list">
        <template v-if="applications.length > 0">
          <div v-for="app in applications" :key="app.id" class="application-item">
            <div class="app-info">
              <div class="app-header">
                <span class="app-name">{{ app.realName || app.userName }}</span>
                <el-tag :type="app.status === 'approved' ? 'success' : app.status === 'rejected' ? 'danger' : 'warning'" size="small">
                  {{ app.status === 'approved' ? '已通过' : app.status === 'rejected' ? '已拒绝' : '待处理' }}
                </el-tag>
              </div>
              <p class="app-detail"><strong>电话：</strong>{{ app.phone }}</p>
              <p class="app-detail"><strong>理由：</strong>{{ app.reason }}</p>
              <p v-if="app.experience" class="app-detail"><strong>经验：</strong>{{ app.experience }}</p>
              <p v-if="app.livingCondition" class="app-detail"><strong>住房：</strong>{{ app.livingCondition }}</p>
            </div>
            <div v-if="app.status === 'pending'" class="app-actions">
              <el-button size="small" type="success" @click="handleApplication(app, 'approved')">通过</el-button>
              <el-button size="small" type="danger" @click="handleApplication(app, 'rejected')">拒绝</el-button>
            </div>
          </div>
        </template>
        <EmptyState v-else-if="!appsLoading" description="暂无申请" />
      </div>
    </el-dialog>

    <!-- Image Preview -->
    <el-image-viewer
      v-if="previewVisible"
      :url-list="images"
      :initial-index="previewIndex"
      @close="previewVisible = false"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, UserFilled, Phone, Location, PictureFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getAdoptionDetail, applyAdoption, getAdoptionApplications, approveApplication, rejectApplication } from '@/api/adoption'
import GlassCard from '@/components/common/GlassCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const detail = ref({})
const showApplyDialog = ref(false)
const applyLoading = ref(false)
const applyFormRef = ref(null)
const showApplications = ref(false)
const appsLoading = ref(false)
const applications = ref([])
const previewVisible = ref(false)
const previewIndex = ref(0)

const images = computed(() => {
  if (detail.value.images && detail.value.images.length > 0) return detail.value.images
  if (detail.value.coverImage) return [detail.value.coverImage]
  return []
})

const isPublisher = computed(() => {
  return detail.value.userId === userStore.userInfo?.id || detail.value.publisherId === userStore.userInfo?.id
})

const applyForm = reactive({
  realName: '',
  phone: '',
  reason: '',
  experience: '',
  livingCondition: ''
})

const applyRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入申请理由', trigger: 'blur' }]
}

const previewImage = (index) => {
  previewIndex.value = index
  previewVisible.value = true
}

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await getAdoptionDetail(route.params.id)
    detail.value = res.data || {}
  } catch (err) {
    ElMessage.error('加载详情失败')
  } finally {
    loading.value = false
  }
}

const handleApply = async () => {
  const valid = await applyFormRef.value.validate().catch(() => false)
  if (!valid) return

  applyLoading.value = true
  try {
    await applyAdoption(route.params.id, { ...applyForm })
    ElMessage.success('申请提交成功')
    showApplyDialog.value = false
    detail.value.hasApplied = true
  } catch (err) {
    ElMessage.error('申请提交失败')
  } finally {
    applyLoading.value = false
  }
}

const loadApplications = async () => {
  appsLoading.value = true
  try {
    const res = await getAdoptionApplications(route.params.id)
    applications.value = res.data || []
  } catch (err) {
    console.error(err)
  } finally {
    appsLoading.value = false
  }
}

const handleApplication = async (app, status) => {
  try {
    if (status === 'approved') {
      await approveApplication(app.id)
    } else {
      await rejectApplication(app.id)
    }
    ElMessage.success(status === 'approved' ? '已通过申请' : '已拒绝申请')
    loadApplications()
  } catch (err) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadDetail()
})

// Watch dialog open to load applications
import { watch } from 'vue'
watch(showApplications, (val) => {
  if (val) loadApplications()
})
</script>

<style scoped>
.adoption-detail-page {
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
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px 40px;
  position: relative;
  z-index: 1;
}

.detail-layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

/* Image */
.image-card {
  overflow: hidden;
}

.image-carousel :deep(.el-carousel__container) {
  border-radius: 16px;
  overflow: hidden;
}

.carousel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  cursor: zoom-in;
}

.no-image {
  height: 420px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #d1d5db;
  font-size: 14px;
}

/* Info */
.pet-name-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.pet-name {
  font-size: 24px;
  font-weight: 700;
  color: #2d3748;
  margin: 0;
}

.gender-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
}

.gender-badge.male {
  background: rgba(54, 133, 255, 0.1);
  color: #3685ff;
}

.gender-badge.female {
  background: rgba(255, 107, 129, 0.1);
  color: #ff6b81;
}

.info-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 24px;
}

.info-tags :deep(.el-tag) {
  border-color: rgba(102, 126, 234, 0.2);
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

.sub-section {
  margin-bottom: 24px;
}

.sub-title {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 12px;
  padding-left: 10px;
  border-left: 3px solid;
  border-image: linear-gradient(135deg, #667eea, #764ba2) 1;
}

.health-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.health-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.health-label {
  font-size: 12px;
  color: #a0aec0;
}

.health-value {
  font-size: 14px;
  color: #2d3748;
  font-weight: 500;
}

.desc-text {
  font-size: 14px;
  line-height: 1.8;
  color: #4a5568;
  margin: 0;
  white-space: pre-wrap;
}

/* Publisher */
.publisher-info {
  display: flex;
  align-items: center;
  gap: 14px;
}

.publisher-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.publisher-name {
  font-size: 15px;
  font-weight: 600;
  color: #2d3748;
}

.publisher-meta {
  font-size: 13px;
  color: #718096;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

/* Actions */
.action-area {
  padding-top: 20px;
  border-top: 1px solid #f0f0f5;
}

.action-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
}

.gradient-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.gradient-btn:hover {
  opacity: 0.9;
}

/* Dialogs */
.apply-dialog :deep(.el-dialog),
.applications-dialog :deep(.el-dialog) {
  border-radius: 16px;
}

.apply-dialog :deep(.el-dialog__header),
.applications-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0f0f5;
  padding-bottom: 16px;
}

/* Applications */
.applications-list {
  max-height: 500px;
  overflow-y: auto;
}

.application-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f5;
}

.application-item:last-child {
  border-bottom: none;
}

.app-info {
  flex: 1;
}

.app-header {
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

.app-detail strong {
  color: #718096;
}

.app-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
  margin-left: 16px;
}

@media (max-width: 768px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .health-grid {
    grid-template-columns: 1fr;
  }
}
</style>
