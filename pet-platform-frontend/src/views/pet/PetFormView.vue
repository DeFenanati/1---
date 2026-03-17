<template>
  <div class="pet-form-page">
    <!-- Page Header -->
    <div class="page-header">
      <h1 class="page-title">{{ isEdit ? '编辑宠物' : '添加宠物' }}</h1>
      <p class="page-subtitle">{{ isEdit ? '更新宠物档案信息' : '为您的爱宠创建专属档案' }}</p>
    </div>

    <!-- Form -->
    <GlassCard :hoverable="false" padding="32px">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="right"
        size="large"
      >
        <!-- Avatar -->
        <el-form-item label="宠物照片" prop="avatar">
          <ImageUpload v-model="form.avatar" :limit="1" />
        </el-form-item>

        <!-- Basic Info -->
        <div class="form-section-title">基本信息</div>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="名字" prop="name">
              <el-input v-model="form.name" placeholder="请输入宠物名字" maxlength="20" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物种" prop="species">
              <el-select v-model="form.species" placeholder="请选择物种" style="width: 100%">
                <el-option label="猫" value="cat" />
                <el-option label="狗" value="dog" />
                <el-option label="兔" value="rabbit" />
                <el-option label="鸟" value="bird" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="品种" prop="breed">
              <el-input v-model="form.breed" placeholder="请输入品种，如：金毛、布偶" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio value="male">公</el-radio>
                <el-radio value="female">母</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthday">
              <el-date-picker
                v-model="form.birthday"
                type="date"
                placeholder="选择出生日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                :disabled-date="(date) => date > new Date()"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体重(kg)" prop="weight">
              <el-input-number
                v-model="form.weight"
                :min="0"
                :max="200"
                :precision="1"
                :step="0.5"
                placeholder="kg"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="毛色" prop="color">
              <el-input v-model="form.color" placeholder="请输入毛色，如：白色、橘色" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Health Info -->
        <div class="form-section-title">健康信息</div>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="健康状态" prop="healthStatus">
              <el-select v-model="form.healthStatus" placeholder="请选择健康状态" style="width: 100%">
                <el-option label="健康" value="健康" />
                <el-option label="生病" value="生病" />
                <el-option label="康复中" value="康复中" />
                <el-option label="残疾" value="残疾" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="是否绝育">
              <el-switch
                v-model="form.neutered"
                active-text="已绝育"
                inactive-text="未绝育"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否接种疫苗">
              <el-switch
                v-model="form.vaccinated"
                active-text="已接种"
                inactive-text="未接种"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="疫苗信息" prop="vaccineInfo">
          <el-input
            v-model="form.vaccineInfo"
            type="textarea"
            :rows="3"
            placeholder="请输入疫苗接种信息，如：疫苗种类、接种日期等"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="病史记录" prop="medicalHistory">
          <el-input
            v-model="form.medicalHistory"
            type="textarea"
            :rows="3"
            placeholder="请输入病史记录"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <!-- Personality & Description -->
        <div class="form-section-title">性格与描述</div>

        <el-form-item label="性格特点" prop="personality">
          <el-input v-model="form.personality" placeholder="请输入性格特点，如：活泼、粘人、温顺" />
        </el-form-item>

        <el-form-item label="补充描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="其他需要补充的信息"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <!-- More Photos -->
        <div class="form-section-title">更多照片</div>

        <el-form-item label="照片">
          <ImageUpload v-model="form.images" :limit="9" />
        </el-form-item>

        <!-- Submit -->
        <el-form-item class="form-actions">
          <el-button class="cancel-btn" @click="goBack">取消</el-button>
          <el-button type="primary" class="submit-btn" :loading="submitting" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '添加宠物' }}
          </el-button>
        </el-form-item>
      </el-form>
    </GlassCard>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addPet, updatePet, getPetDetail } from '@/api/pet'
import GlassCard from '@/components/common/GlassCard.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  avatar: '',
  name: '',
  species: '',
  breed: '',
  gender: 'male',
  birthday: '',
  weight: null,
  color: '',
  healthStatus: '健康',
  neutered: false,
  vaccinated: false,
  vaccineInfo: '',
  medicalHistory: '',
  personality: '',
  description: '',
  images: [],
})

const rules = {
  name: [{ required: true, message: '请输入宠物名字', trigger: 'blur' }],
  species: [{ required: true, message: '请选择物种', trigger: 'change' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
}

const fetchPetData = async () => {
  if (!isEdit.value) return
  try {
    const res = await getPetDetail(route.params.id)
    const data = res.data
    if (data) {
      form.avatar = data.avatar || ''
      form.name = data.name || ''
      form.species = data.species || ''
      form.breed = data.breed || ''
      form.gender = genderToStr(data.gender)
      form.birthday = data.birthDate || ''
      form.weight = data.weight || null
      form.color = data.color || ''
      form.healthStatus = data.healthStatus || '健康'
      form.neutered = data.isNeutered === 1
      form.vaccinated = data.isVaccinated === 1
      form.vaccineInfo = data.vaccineInfo || ''
      form.medicalHistory = data.medicalHistory || ''
      form.personality = data.characterTrait || ''
      form.description = data.description || ''
      if (data.photos && typeof data.photos === 'string') {
        form.images = data.photos.split(',').filter(s => s.trim())
      } else {
        form.images = data.photos || []
      }
    }
  } catch (error) {
    ElMessage.error('获取宠物信息失败')
  }
}

const genderToInt = (val) => {
  if (val === 'male') return 1
  if (val === 'female') return 2
  return 0
}
const genderToStr = (val) => {
  if (val === 1) return 'male'
  if (val === 2) return 'female'
  return 'male'
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = {
        name: form.name,
        species: form.species,
        breed: form.breed,
        gender: genderToInt(form.gender),
        birthDate: form.birthday || undefined,
        weight: form.weight,
        color: form.color,
        avatar: form.avatar,
        photos: Array.isArray(form.images) ? form.images.join(',') : (form.images || undefined),
        healthStatus: form.healthStatus,
        isNeutered: form.neutered ? 1 : 0,
        isVaccinated: form.vaccinated ? 1 : 0,
        vaccineInfo: form.vaccineInfo,
        medicalHistory: form.medicalHistory,
        characterTrait: form.personality,
        description: form.description,
      }
      if (isEdit.value) {
        await updatePet(route.params.id, data)
        ElMessage.success('更新成功')
      } else {
        await addPet(data)
        ElMessage.success('添加成功')
      }
      router.push({ name: 'PetList' })
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
    } finally {
      submitting.value = false
    }
  })
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  fetchPetData()
})
</script>

<style scoped>
.pet-form-page {
  padding: 24px;
  max-width: 900px;
  margin: 0 auto;
  min-height: calc(100vh - 120px);
}

/* Header */
.page-header {
  margin-bottom: 28px;
  padding: 28px 32px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 6px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  font-size: 14px;
  color: #718096;
  margin: 0;
}

/* Form Sections */
.form-section-title {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  margin: 28px 0 18px;
  padding-bottom: 10px;
  border-bottom: 2px solid transparent;
  border-image: linear-gradient(135deg, #667eea 0%, #764ba2 100%) 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* Form Styles */
.pet-form-page :deep(.el-input__wrapper),
.pet-form-page :deep(.el-textarea__inner) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: all 0.3s ease;
}

.pet-form-page :deep(.el-input__wrapper:hover),
.pet-form-page :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px #667eea inset;
}

.pet-form-page :deep(.el-input__wrapper.is-focus),
.pet-form-page :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px #667eea inset, 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.pet-form-page :deep(.el-switch.is-checked .el-switch__core) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
}

.pet-form-page :deep(.el-radio__input.is-checked .el-radio__inner) {
  background: #667eea;
  border-color: #667eea;
}

/* Actions */
.form-actions {
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid #e2e8f0;
}

.submit-btn {
  height: 44px;
  padding: 0 40px;
  border-radius: 22px;
  font-size: 15px;
  font-weight: 500;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.submit-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.cancel-btn {
  height: 44px;
  padding: 0 32px;
  border-radius: 22px;
  font-size: 15px;
  border: 2px solid #e2e8f0;
  color: #718096;
}

.cancel-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

/* Responsive */
@media (max-width: 768px) {
  .el-col {
    flex: 0 0 100%;
    max-width: 100%;
  }
}
</style>
