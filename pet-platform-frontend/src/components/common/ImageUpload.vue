<template>
  <div class="image-upload">
    <!-- Multiple Images Mode -->
    <el-upload
      v-if="isMultiple"
      :action="action"
      :headers="uploadHeaders"
      list-type="picture-card"
      :file-list="fileList"
      :limit="limit"
      :on-success="handleSuccess"
      :on-remove="handleRemove"
      :on-exceed="handleExceed"
      :before-upload="beforeUpload"
      :on-preview="handlePreview"
      accept="image/*"
    >
      <el-icon class="upload-icon"><Plus /></el-icon>
      <template #tip>
        <div class="upload-tip">支持 JPG/PNG 格式，单张不超过 5MB</div>
      </template>
    </el-upload>

    <!-- Single Image Mode -->
    <el-upload
      v-else
      :action="action"
      :headers="uploadHeaders"
      :show-file-list="false"
      :on-success="handleSingleSuccess"
      :before-upload="beforeUpload"
      accept="image/*"
      class="single-uploader"
    >
      <img v-if="modelValue" :src="modelValue" class="uploaded-image" />
      <div v-else class="upload-placeholder">
        <el-icon class="upload-icon"><Plus /></el-icon>
        <span>上传图片</span>
      </div>
    </el-upload>

    <!-- Preview Dialog -->
    <el-dialog v-model="previewVisible" title="图片预览" width="600px">
      <img :src="previewUrl" style="width: 100%; border-radius: 8px" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: [String, Array],
    default: '',
  },
  limit: {
    type: Number,
    default: 1,
  },
  action: {
    type: String,
    default: '/api/file/upload',
  },
})

const emit = defineEmits(['update:modelValue'])

const previewVisible = ref(false)
const previewUrl = ref('')

const isMultiple = computed(() => props.limit > 1)

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('pet_platform_token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const fileList = computed(() => {
  if (Array.isArray(props.modelValue)) {
    return props.modelValue.map((url, index) => ({
      name: `image-${index}`,
      url,
    }))
  }
  return []
})

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB！')
    return false
  }
  return true
}

const handleSuccess = (response) => {
  const url = response.data?.url || response.url || response.data
  if (url) {
    const currentList = Array.isArray(props.modelValue) ? [...props.modelValue] : []
    currentList.push(url)
    emit('update:modelValue', currentList)
  }
}

const handleSingleSuccess = (response) => {
  const url = response.data?.url || response.url || response.data
  if (url) {
    emit('update:modelValue', url)
  }
}

const handleRemove = (file) => {
  if (Array.isArray(props.modelValue)) {
    const newList = props.modelValue.filter((url) => url !== file.url)
    emit('update:modelValue', newList)
  }
}

const handleExceed = () => {
  ElMessage.warning(`最多只能上传 ${props.limit} 张图片`)
}

const handlePreview = (file) => {
  previewUrl.value = file.url
  previewVisible.value = true
}
</script>

<style scoped>
.image-upload {
  width: 100%;
}

.image-upload :deep(.el-upload--picture-card) {
  width: 120px;
  height: 120px;
  border: 2px dashed #d9d9d9;
  border-radius: 12px;
  background: rgba(102, 126, 234, 0.02);
  transition: all 0.3s ease;
}

.image-upload :deep(.el-upload--picture-card:hover) {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.image-upload :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 120px;
  height: 120px;
  border-radius: 12px;
  overflow: hidden;
}

.single-uploader :deep(.el-upload) {
  width: 160px;
  height: 160px;
  border: 2px dashed #d9d9d9;
  border-radius: 12px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s ease;
}

.single-uploader :deep(.el-upload:hover) {
  border-color: #667eea;
}

.uploaded-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #8c939d;
  gap: 8px;
}

.upload-placeholder span {
  font-size: 13px;
}

.upload-icon {
  font-size: 28px;
  color: #8c939d;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>
