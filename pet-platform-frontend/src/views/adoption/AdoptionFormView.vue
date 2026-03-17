<template>
  <div class="adoption-form-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <el-button class="back-btn" text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
        <h1 class="page-title">发布领养信息</h1>
        <p class="page-subtitle">为毛孩子找到一个温暖的家</p>
      </div>
    </div>

    <div class="container">
      <GlassCard class="form-card" :hoverable="false">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          class="adoption-form"
        >
          <!-- Pet Photo -->
          <el-form-item label="宠物照片" prop="images">
            <ImageUpload v-model="form.images" :limit="6" />
          </el-form-item>

          <!-- Basic Info Row -->
          <div class="form-row">
            <el-form-item label="宠物名称" prop="petName" class="form-col">
              <el-input v-model="form.petName" placeholder="请输入宠物名称" size="large" />
            </el-form-item>
            <el-form-item label="物种" prop="species" class="form-col">
              <el-select v-model="form.species" placeholder="请选择物种" size="large" style="width: 100%">
                <el-option label="猫" value="cat" />
                <el-option label="狗" value="dog" />
                <el-option label="兔" value="rabbit" />
                <el-option label="鸟" value="bird" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </div>

          <div class="form-row">
            <el-form-item label="品种" class="form-col">
              <el-input v-model="form.breed" placeholder="如：英短、金毛等" size="large" />
            </el-form-item>
            <el-form-item label="性别" prop="gender" class="form-col">
              <el-radio-group v-model="form.gender" size="large">
                <el-radio-button value="male">公</el-radio-button>
                <el-radio-button value="female">母</el-radio-button>
                <el-radio-button value="unknown">未知</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </div>

          <div class="form-row">
            <el-form-item label="年龄" class="form-col">
              <el-input v-model="form.age" placeholder="如：2岁、3个月" size="large" />
            </el-form-item>
            <el-form-item label="所在地" prop="location" class="form-col">
              <el-input v-model="form.location" placeholder="请输入所在城市/地区" size="large" />
            </el-form-item>
          </div>

          <!-- Health -->
          <div class="section-divider">
            <span>健康信息</span>
          </div>

          <el-form-item label="健康描述">
            <el-input
              v-model="form.healthDescription"
              type="textarea"
              :rows="2"
              placeholder="请描述宠物的健康状况"
              maxlength="300"
              show-word-limit
            />
          </el-form-item>

          <div class="form-row">
            <el-form-item label="是否绝育" class="form-col">
              <el-switch v-model="form.neutered" active-text="已绝育" inactive-text="未绝育" />
            </el-form-item>
            <el-form-item label="是否接种" class="form-col">
              <el-switch v-model="form.vaccinated" active-text="已接种" inactive-text="未接种" />
            </el-form-item>
          </div>

          <!-- Adoption Info -->
          <div class="section-divider">
            <span>领养信息</span>
          </div>

          <el-form-item label="领养说明" prop="adoptionDescription">
            <el-input
              v-model="form.adoptionDescription"
              type="textarea"
              :rows="4"
              placeholder="请详细描述宠物性格特点、生活习惯等信息"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="领养要求">
            <el-input
              v-model="form.requirements"
              type="textarea"
              :rows="3"
              placeholder="请描述对领养人的要求"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="联系方式" prop="contactPhone">
            <el-input v-model="form.contactPhone" placeholder="请输入联系电话" size="large" />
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
              {{ submitting ? '发布中...' : '发布领养信息' }}
            </el-button>
          </el-form-item>
        </el-form>
      </GlassCard>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { publishAdoption } from '@/api/adoption'
import GlassCard from '@/components/common/GlassCard.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  images: [],
  petName: '',
  species: '',
  breed: '',
  gender: '',
  age: '',
  location: '',
  healthDescription: '',
  neutered: false,
  vaccinated: false,
  adoptionDescription: '',
  requirements: '',
  contactPhone: ''
})

const rules = {
  petName: [{ required: true, message: '请输入宠物名称', trigger: 'blur' }],
  species: [{ required: true, message: '请选择物种', trigger: 'change' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  location: [{ required: true, message: '请输入所在地', trigger: 'blur' }],
  adoptionDescription: [{ required: true, message: '请输入领养说明', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系方式', trigger: 'blur' }]
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const genderMap = { male: 1, female: 2, unknown: 0 }
    const imgArr = Array.isArray(form.images) ? form.images : []
    const data = {
      petName: form.petName,
      species: form.species,
      breed: form.breed,
      gender: genderMap[form.gender] ?? 0,
      age: form.age,
      coverImage: imgArr[0] || '',
      images: imgArr.join(',') || undefined,
      healthDesc: form.healthDescription || undefined,
      isNeutered: form.neutered ? 1 : 0,
      isVaccinated: form.vaccinated ? 1 : 0,
      description: form.adoptionDescription,
      requirement: form.requirements || undefined,
      contactInfo: form.contactPhone,
      address: form.location,
    }
    await publishAdoption(data)
    ElMessage.success('发布成功，请等待审核')
    router.push('/adoption/my')
  } catch (err) {
    ElMessage.error('发布失败，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.adoption-form-page {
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

.form-card {
  padding: 32px;
}

.adoption-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #2d3748;
  font-size: 14px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.section-divider {
  display: flex;
  align-items: center;
  margin: 24px 0 20px;
  gap: 12px;
}

.section-divider::before,
.section-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, #e2e8f0, transparent);
}

.section-divider span {
  font-size: 14px;
  font-weight: 600;
  color: #667eea;
  white-space: nowrap;
}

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
