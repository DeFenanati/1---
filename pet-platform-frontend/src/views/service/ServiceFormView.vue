<template>
  <div class="service-form-page">
    <!-- Page Header -->
    <div class="page-header">
      <h1 class="page-title">{{ isEdit ? '编辑服务' : '发布服务' }}</h1>
      <p class="page-subtitle">{{ isEdit ? '更新服务信息' : '发布您的宠物服务，让更多人看到' }}</p>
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
        <!-- Title -->
        <el-form-item label="服务标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入服务标题" maxlength="50" show-word-limit />
        </el-form-item>

        <!-- Category & Type -->
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="服务分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option
                  v-for="cat in categories"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="服务类型" prop="serviceType">
              <el-select v-model="form.serviceType" placeholder="请选择类型" style="width: 100%">
                <el-option label="洗澡" value="bath" />
                <el-option label="美容" value="grooming" />
                <el-option label="寄养" value="boarding" />
                <el-option label="训练" value="training" />
                <el-option label="医疗" value="medical" />
                <el-option label="遛狗" value="walking" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Cover Image -->
        <el-form-item label="封面图片" prop="coverImage">
          <ImageUpload v-model="form.coverImage" :limit="1" />
        </el-form-item>

        <!-- Price -->
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number
                v-model="form.price"
                :min="0"
                :max="99999"
                :precision="2"
                :step="10"
                placeholder="请输入价格"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计价单位" prop="priceUnit">
              <el-select v-model="form.priceUnit" placeholder="请选择计价单位" style="width: 100%">
                <el-option label="次" value="/次" />
                <el-option label="小时" value="/小时" />
                <el-option label="天" value="/天" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Area & Duration -->
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="服务区域" prop="area">
              <el-input v-model="form.area" placeholder="请输入服务区域" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="服务时长(分)" prop="duration">
              <el-input-number
                v-model="form.duration"
                :min="0"
                :max="9999"
                :step="30"
                placeholder="分钟"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Description -->
        <el-form-item label="详细描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="请详细描述您的服务内容、流程、注意事项等"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <!-- Detail Images -->
        <el-form-item label="详情图片">
          <ImageUpload v-model="form.images" :limit="9" />
        </el-form-item>

        <!-- Submit -->
        <el-form-item class="form-actions">
          <el-button class="cancel-btn" @click="goBack">取消</el-button>
          <el-button type="primary" class="submit-btn" :loading="submitting" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '发布服务' }}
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
import { publishService, updateService, getServiceDetail, getServiceCategories } from '@/api/service'
import GlassCard from '@/components/common/GlassCard.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '',
  categoryId: '',
  serviceType: '',
  coverImage: '',
  price: null,
  priceUnit: '/次',
  area: '',
  duration: null,
  description: '',
  images: [],
})

const rules = {
  title: [{ required: true, message: '请输入服务标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择服务分类', trigger: 'change' }],
  serviceType: [{ required: true, message: '请选择服务类型', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
}

const fetchCategories = async () => {
  try {
    const res = await getServiceCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类失败', error)
  }
}

const fetchServiceData = async () => {
  if (!isEdit.value) return
  try {
    const res = await getServiceDetail(route.params.id)
    const data = res.data
    if (data) {
      Object.keys(form).forEach((key) => {
        if (data[key] !== undefined && data[key] !== null) {
          form[key] = data[key]
        }
      })
    }
  } catch (error) {
    ElMessage.error('获取服务信息失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = { ...form }
      if (Array.isArray(data.images)) {
        data.images = data.images.join(',')
      }
      if (isEdit.value) {
        await updateService(route.params.id, data)
        ElMessage.success('更新成功')
      } else {
        await publishService(data)
        ElMessage.success('发布成功')
      }
      router.push({ name: 'MyService' })
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '发布失败')
    } finally {
      submitting.value = false
    }
  })
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  fetchCategories()
  fetchServiceData()
})
</script>

<style scoped>
.service-form-page {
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

/* Form Styles */
.service-form-page :deep(.el-input__wrapper),
.service-form-page :deep(.el-textarea__inner) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: all 0.3s ease;
}

.service-form-page :deep(.el-input__wrapper:hover),
.service-form-page :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px #667eea inset;
}

.service-form-page :deep(.el-input__wrapper.is-focus),
.service-form-page :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px #667eea inset, 0 0 0 4px rgba(102, 126, 234, 0.1);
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

@media (max-width: 768px) {
  .el-col {
    flex: 0 0 100%;
    max-width: 100%;
  }
}
</style>
