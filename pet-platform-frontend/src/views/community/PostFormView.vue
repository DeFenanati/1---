<template>
  <div class="post-form-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <el-button class="back-btn" text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
        <h1 class="page-title">发布动态</h1>
        <p class="page-subtitle">记录与毛孩子的美好时光</p>
      </div>
    </div>

    <div class="container">
      <GlassCard class="form-card" :hoverable="false">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          class="post-form"
        >
          <!-- Title -->
          <el-form-item label="标题（选填）">
            <el-input
              v-model="form.title"
              placeholder="给动态起个标题吧~"
              size="large"
              maxlength="50"
              show-word-limit
            />
          </el-form-item>

          <!-- Content -->
          <el-form-item label="内容" prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="8"
              placeholder="分享你和宠物的故事、养护心得、日常趣事..."
              maxlength="2000"
              show-word-limit
              class="content-textarea"
            />
          </el-form-item>

          <!-- Images -->
          <el-form-item label="图片（最多9张）">
            <ImageUpload v-model="form.images" :limit="9" />
          </el-form-item>

          <!-- Tags -->
          <el-form-item label="话题标签">
            <div class="tag-selector">
              <span
                v-for="tag in availableTags"
                :key="tag"
                class="selectable-tag"
                :class="{ active: form.tags.includes(tag) }"
                @click="toggleTag(tag)"
              >
                # {{ tag }}
              </span>
            </div>
            <el-input
              v-model="customTag"
              placeholder="自定义标签，按回车添加"
              size="default"
              style="margin-top: 10px"
              @keyup.enter="addCustomTag"
            >
              <template #append>
                <el-button @click="addCustomTag">添加</el-button>
              </template>
            </el-input>
            <div v-if="form.tags.length > 0" class="selected-tags">
              <el-tag
                v-for="tag in form.tags"
                :key="tag"
                closable
                effect="plain"
                round
                class="selected-tag"
                @close="removeTag(tag)"
              >
                # {{ tag }}
              </el-tag>
            </div>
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
              {{ submitting ? '发布中...' : '发布动态' }}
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
import { publishPost } from '@/api/community'
import GlassCard from '@/components/common/GlassCard.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const customTag = ref('')

const form = reactive({
  title: '',
  content: '',
  images: [],
  tags: []
})

const rules = {
  content: [{ required: true, message: '请输入动态内容', trigger: 'blur' }]
}

const availableTags = ['日常', '萌宠', '养护知识', '求助', '分享', '晒图', '新手必看']

const toggleTag = (tag) => {
  const idx = form.tags.indexOf(tag)
  if (idx > -1) {
    form.tags.splice(idx, 1)
  } else {
    if (form.tags.length >= 5) {
      ElMessage.warning('最多选择5个标签')
      return
    }
    form.tags.push(tag)
  }
}

const addCustomTag = () => {
  const tag = customTag.value.trim()
  if (!tag) return
  if (form.tags.includes(tag)) {
    ElMessage.warning('标签已存在')
    return
  }
  if (form.tags.length >= 5) {
    ElMessage.warning('最多选择5个标签')
    return
  }
  form.tags.push(tag)
  customTag.value = ''
}

const removeTag = (tag) => {
  const idx = form.tags.indexOf(tag)
  if (idx > -1) form.tags.splice(idx, 1)
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await publishPost({
      title: form.title || undefined,
      content: form.content,
      images: form.images.length > 0 ? form.images.join(',') : undefined,
      tags: form.tags.length > 0 ? form.tags : undefined
    })
    ElMessage.success('发布成功')
    router.push('/community')
  } catch (err) {
    ElMessage.error('发布失败，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.post-form-page {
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

.post-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #2d3748;
  font-size: 14px;
}

.content-textarea :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 14px 16px;
  font-size: 15px;
  line-height: 1.7;
}

/* Tag Selector */
.tag-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.selectable-tag {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  color: #718096;
  background: #f7fafc;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.selectable-tag:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

.selectable-tag.active {
  color: #fff;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
}

.selected-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
}

.selected-tag {
  border-color: rgba(102, 126, 234, 0.2);
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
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
