<template>
  <div class="product-form-page">
    <!-- Page Header -->
    <div class="page-header">
      <h1 class="page-title">{{ isEdit ? '编辑商品' : '发布商品' }}</h1>
      <p class="page-subtitle">{{ isEdit ? '更新商品信息' : '发布您的宠物商品，开始售卖' }}</p>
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
        <!-- Name -->
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" maxlength="60" show-word-limit />
        </el-form-item>

        <!-- Category -->
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>

        <!-- Cover Image -->
        <el-form-item label="封面图片" prop="coverImage">
          <ImageUpload v-model="form.coverImage" :limit="1" />
        </el-form-item>

        <!-- Price -->
        <el-row :gutter="24">
          <el-col :span="8">
            <el-form-item label="售价" prop="price">
              <el-input-number
                v-model="form.price"
                :min="0"
                :max="99999"
                :precision="2"
                :step="1"
                placeholder="售价"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="原价" prop="originalPrice">
              <el-input-number
                v-model="form.originalPrice"
                :min="0"
                :max="99999"
                :precision="2"
                :step="1"
                placeholder="原价(选填)"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存" prop="stock">
              <el-input-number
                v-model="form.stock"
                :min="0"
                :max="999999"
                :step="1"
                placeholder="库存数量"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Description -->
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="请详细描述商品信息、规格、使用方法等"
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
            {{ isEdit ? '保存修改' : '发布商品' }}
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
import { publishProduct, updateProduct, getProductDetail, getProductCategories } from '@/api/product'
import GlassCard from '@/components/common/GlassCard.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  name: '',
  categoryId: '',
  coverImage: '',
  price: null,
  originalPrice: null,
  stock: null,
  description: '',
  images: [],
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
}

const fetchCategories = async () => {
  try {
    const res = await getProductCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类失败', error)
  }
}

const fetchProductData = async () => {
  if (!isEdit.value) return
  try {
    const res = await getProductDetail(route.params.id)
    const data = res.data
    if (data) {
      Object.keys(form).forEach((key) => {
        if (data[key] !== undefined && data[key] !== null) {
          form[key] = data[key]
        }
      })
    }
  } catch (error) {
    ElMessage.error('获取商品信息失败')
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
        await updateProduct(route.params.id, data)
        ElMessage.success('更新成功')
      } else {
        await publishProduct(data)
        ElMessage.success('发布成功')
      }
      router.push({ name: 'MyProduct' })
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
  fetchProductData()
})
</script>

<style scoped>
.product-form-page {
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
.product-form-page :deep(.el-input__wrapper),
.product-form-page :deep(.el-textarea__inner) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: all 0.3s ease;
}

.product-form-page :deep(.el-input__wrapper:hover),
.product-form-page :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px #667eea inset;
}

.product-form-page :deep(.el-input__wrapper.is-focus),
.product-form-page :deep(.el-textarea__inner:focus) {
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
