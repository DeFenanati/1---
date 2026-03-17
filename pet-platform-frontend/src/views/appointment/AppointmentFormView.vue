<template>
  <div class="appointment-form-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <el-button class="back-btn" text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
        <h1 class="page-title">预约服务</h1>
        <p class="page-subtitle">填写预约信息，我们将为您安排服务</p>
      </div>
    </div>

    <div v-loading="pageLoading" class="container">
      <!-- Service Summary -->
      <GlassCard v-if="serviceInfo.id" class="section-card" :hoverable="false">
        <div class="service-summary">
          <img :src="serviceInfo.coverImage || serviceInfo.image || defaultCover" class="service-img" />
          <div class="service-info">
            <h3 class="service-title">{{ serviceInfo.title || serviceInfo.name }}</h3>
            <p class="service-desc">{{ serviceInfo.description || '' }}</p>
            <div class="service-price">
              <span class="price-symbol">&yen;</span>
              <span class="price-num">{{ serviceInfo.price || 0 }}</span>
              <span class="price-unit">/次</span>
            </div>
          </div>
        </div>
      </GlassCard>

      <!-- Appointment Form -->
      <GlassCard class="section-card" :hoverable="false">
        <div class="section-title">预约信息</div>
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          class="appointment-form"
        >
          <!-- Select Pet -->
          <el-form-item label="选择宠物" prop="petId">
            <el-select
              v-model="form.petId"
              placeholder="请选择您的宠物"
              size="large"
              style="width: 100%"
            >
              <el-option
                v-for="pet in petList"
                :key="pet.id"
                :label="pet.name"
                :value="pet.id"
              >
                <div class="pet-option">
                  <span>{{ pet.name }}</span>
                  <el-tag size="small" effect="plain">{{ pet.species || pet.breed || '' }}</el-tag>
                </div>
              </el-option>
            </el-select>
          </el-form-item>

          <!-- Date Picker -->
          <el-form-item label="预约日期" prop="appointmentDate">
            <el-date-picker
              v-model="form.appointmentDate"
              type="date"
              placeholder="请选择预约日期"
              size="large"
              style="width: 100%"
              value-format="YYYY-MM-DD"
              :disabled-date="disabledDate"
            />
          </el-form-item>

          <!-- Time Slot -->
          <el-form-item label="预约时段" prop="timeSlot">
            <div class="time-slot-grid">
              <div
                v-for="slot in timeSlots"
                :key="slot"
                class="time-slot-item"
                :class="{ active: form.timeSlot === slot }"
                @click="form.timeSlot = slot"
              >
                {{ slot }}
              </div>
            </div>
          </el-form-item>

          <!-- Remark -->
          <el-form-item label="备注说明">
            <el-input
              v-model="form.remark"
              type="textarea"
              :rows="3"
              placeholder="请输入备注信息（如宠物特殊情况等）"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <!-- Submit -->
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="submit-btn gradient-btn"
              :loading="submitting"
              @click="handleSubmit"
            >
              {{ submitting ? '提交中...' : '提交预约' }}
            </el-button>
          </el-form-item>
        </el-form>
      </GlassCard>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getServiceDetail } from '@/api/service'
import { getMyPets } from '@/api/pet'
import { createAppointment } from '@/api/appointment'
import GlassCard from '@/components/common/GlassCard.vue'

const route = useRoute()
const router = useRouter()

const pageLoading = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const serviceInfo = ref({})
const petList = ref([])

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2YwZjBmMCIvPjwvc3ZnPg=='

const form = reactive({
  serviceId: '',
  petId: '',
  appointmentDate: '',
  timeSlot: '',
  remark: ''
})

const rules = {
  petId: [{ required: true, message: '请选择宠物', trigger: 'change' }],
  appointmentDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  timeSlot: [{ required: true, message: '请选择预约时段', trigger: 'change' }]
}

const timeSlots = [
  '09:00-10:00',
  '10:00-11:00',
  '11:00-12:00',
  '13:00-14:00',
  '14:00-15:00',
  '15:00-16:00',
  '16:00-17:00',
  '17:00-18:00'
]

const disabledDate = (date) => {
  return date.getTime() < Date.now() - 86400000
}

const loadServiceInfo = async () => {
  try {
    const res = await getServiceDetail(route.params.serviceId)
    serviceInfo.value = res.data || {}
    form.serviceId = route.params.serviceId
  } catch (err) {
    ElMessage.error('加载服务信息失败')
  }
}

const loadPets = async () => {
  try {
    const res = await getMyPets()
    petList.value = res.data || []
  } catch (err) {
    console.error('加载宠物列表失败:', err)
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await createAppointment({
      serviceId: form.serviceId,
      petId: form.petId,
      appointmentDate: form.appointmentDate,
      timeSlot: form.timeSlot,
      remark: form.remark
    })
    ElMessage.success('预约提交成功，请等待确认')
    router.push('/appointment')
  } catch (err) {
    ElMessage.error('预约提交失败，请重试')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  pageLoading.value = true
  await Promise.all([loadServiceInfo(), loadPets()])
  pageLoading.value = false
})
</script>

<style scoped>
.appointment-form-page {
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
  margin: 0 0 8px;
}

.page-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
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
  margin-bottom: 24px;
  padding-left: 12px;
  border-left: 3px solid;
  border-image: linear-gradient(135deg, #667eea, #764ba2) 1;
}

/* Service Summary */
.service-summary {
  display: flex;
  gap: 20px;
  align-items: center;
}

.service-img {
  width: 90px;
  height: 90px;
  border-radius: 14px;
  object-fit: cover;
  flex-shrink: 0;
}

.service-info {
  flex: 1;
  min-width: 0;
}

.service-title {
  font-size: 17px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 6px;
}

.service-desc {
  font-size: 13px;
  color: #a0aec0;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.service-price {
  display: inline-flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 14px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.price-num {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.price-unit {
  font-size: 12px;
  color: #a0aec0;
  margin-left: 2px;
}

/* Form */
.appointment-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #2d3748;
  font-size: 14px;
}

.pet-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

/* Time Slots */
.time-slot-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  width: 100%;
}

.time-slot-item {
  text-align: center;
  padding: 12px 8px;
  border-radius: 10px;
  border: 2px solid #f0f0f5;
  font-size: 13px;
  font-weight: 500;
  color: #4a5568;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fff;
}

.time-slot-item:hover {
  border-color: rgba(102, 126, 234, 0.3);
  color: #667eea;
}

.time-slot-item.active {
  border-color: #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.08), rgba(118, 75, 162, 0.08));
  color: #667eea;
  font-weight: 600;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.08);
}

/* Submit */
.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  margin-top: 12px;
}

.gradient-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.gradient-btn:hover {
  opacity: 0.9;
}
</style>
