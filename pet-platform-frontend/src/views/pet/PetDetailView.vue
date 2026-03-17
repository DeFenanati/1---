<template>
  <div class="pet-detail-page">
    <!-- Loading -->
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="8" animated />
    </div>

    <template v-else-if="pet">
      <!-- Hero Section: Photo + Basic Info -->
      <div class="hero-section">
        <div class="hero-image-wrapper">
          <img :src="pet.avatar || defaultAvatar" :alt="pet.name" class="hero-image" />
          <div class="hero-gender" :class="pet.gender">
            <el-icon :size="18">
              <Male v-if="pet.gender === 'male'" />
              <Female v-else />
            </el-icon>
          </div>
        </div>
        <div class="hero-info">
          <h1 class="pet-name">{{ pet.name }}</h1>
          <div class="pet-tags">
            <el-tag type="primary" effect="dark" round class="species-tag">
              {{ speciesLabel }}
            </el-tag>
            <el-tag v-if="pet.breed" effect="plain" round>{{ pet.breed }}</el-tag>
            <el-tag :type="healthTagType" effect="light" round>
              {{ pet.healthStatus || '健康' }}
            </el-tag>
          </div>
          <p v-if="pet.birthday" class="pet-age">
            <el-icon><Calendar /></el-icon>
            {{ pet.birthday }} · {{ petAge }}
          </p>
        </div>
      </div>

      <!-- Info Sections -->
      <div class="info-grid">
        <!-- Basic Info -->
        <GlassCard title="基本信息">
          <div class="info-items">
            <div class="info-item">
              <span class="info-label">名字</span>
              <span class="info-value">{{ pet.name || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">物种</span>
              <span class="info-value">{{ speciesLabel }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">品种</span>
              <span class="info-value">{{ pet.breed || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">性别</span>
              <span class="info-value">{{ pet.gender === 'male' ? '公' : '母' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">出生日期</span>
              <span class="info-value">{{ pet.birthday || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">体重</span>
              <span class="info-value">{{ pet.weight ? pet.weight + ' kg' : '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">毛色</span>
              <span class="info-value">{{ pet.color || '-' }}</span>
            </div>
          </div>
        </GlassCard>

        <!-- Health Info -->
        <GlassCard title="健康信息">
          <div class="info-items">
            <div class="info-item">
              <span class="info-label">健康状态</span>
              <el-tag :type="healthTagType" size="small" effect="light" round>
                {{ pet.healthStatus || '健康' }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="info-label">是否绝育</span>
              <el-tag :type="pet.neutered ? 'success' : 'info'" size="small" effect="light" round>
                {{ pet.neutered ? '已绝育' : '未绝育' }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="info-label">是否接种疫苗</span>
              <el-tag :type="pet.vaccinated ? 'success' : 'warning'" size="small" effect="light" round>
                {{ pet.vaccinated ? '已接种' : '未接种' }}
              </el-tag>
            </div>
            <div v-if="pet.vaccineInfo" class="info-item full-width">
              <span class="info-label">疫苗信息</span>
              <span class="info-value">{{ pet.vaccineInfo }}</span>
            </div>
          </div>
        </GlassCard>

        <!-- Personality & Description -->
        <GlassCard title="性格与描述">
          <div class="info-items">
            <div v-if="pet.personality" class="info-item full-width">
              <span class="info-label">性格特点</span>
              <span class="info-value">{{ pet.personality }}</span>
            </div>
            <div v-if="pet.description" class="info-item full-width">
              <span class="info-label">补充描述</span>
              <span class="info-value description-text">{{ pet.description }}</span>
            </div>
            <div v-if="!pet.personality && !pet.description" class="empty-hint">
              暂无性格和描述信息
            </div>
          </div>
        </GlassCard>

        <!-- Medical History -->
        <GlassCard title="病史记录">
          <div class="info-items">
            <div v-if="pet.medicalHistory" class="info-item full-width">
              <span class="info-value description-text">{{ pet.medicalHistory }}</span>
            </div>
            <div v-else class="empty-hint">
              暂无病史记录
            </div>
          </div>
        </GlassCard>
      </div>

      <!-- Photo Wall -->
      <GlassCard v-if="pet.images && pet.images.length > 0" title="照片墙" class="photo-wall-section">
        <div class="photo-wall">
          <div
            v-for="(img, index) in pet.images"
            :key="index"
            class="photo-item"
            @click="handlePreview(index)"
          >
            <img :src="img" class="photo-img" />
            <div class="photo-overlay">
              <el-icon :size="24"><ZoomIn /></el-icon>
            </div>
          </div>
        </div>
      </GlassCard>

      <!-- Action Buttons -->
      <div class="action-bar">
        <el-button class="action-btn back-btn" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回列表
        </el-button>
        <div class="action-right">
          <el-button type="primary" class="action-btn edit-btn" @click="goEdit">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button type="danger" class="action-btn delete-btn" @click="handleDelete">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </div>
      </div>
    </template>

    <!-- Image Preview -->
    <el-dialog v-model="previewVisible" title="图片预览" width="680px" destroy-on-close>
      <img :src="previewUrl" style="width: 100%; border-radius: 12px" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Male, Female, Calendar, Edit, Delete, ArrowLeft, ZoomIn } from '@element-plus/icons-vue'
import { getPetDetail, deletePet } from '@/api/pet'
import GlassCard from '@/components/common/GlassCard.vue'

const route = useRoute()
const router = useRouter()

const pet = ref(null)
const loading = ref(false)
const previewVisible = ref(false)
const previewUrl = ref('')

const defaultAvatar = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI0MDAiIGhlaWdodD0iNDAwIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjQwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBkb21pbmFudC1iYXNlbGluZT0ibWlkZGxlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjMGMwIiBmb250LXNpemU9IjYwIj7wn5BOPC90ZXh0Pjwvc3ZnPg=='

const speciesLabel = computed(() => {
  const map = { dog: '犬', cat: '猫', rabbit: '兔', bird: '鸟', other: '其他' }
  return map[pet.value?.species] || pet.value?.species || '宠物'
})

const healthTagType = computed(() => {
  const status = pet.value?.healthStatus
  if (status === '健康' || status === 'healthy') return 'success'
  if (status === '生病' || status === 'sick') return 'danger'
  if (status === '康复中' || status === 'recovering') return 'warning'
  return 'info'
})

const petAge = computed(() => {
  if (!pet.value?.birthday) return ''
  const birth = new Date(pet.value.birthday)
  const now = new Date()
  const years = now.getFullYear() - birth.getFullYear()
  const months = now.getMonth() - birth.getMonth()
  const totalMonths = years * 12 + months
  if (totalMonths < 1) return '不足1个月'
  if (totalMonths < 12) return `${totalMonths}个月`
  const y = Math.floor(totalMonths / 12)
  const m = totalMonths % 12
  return m > 0 ? `${y}岁${m}个月` : `${y}岁`
})

const fetchDetail = async () => {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const res = await getPetDetail(id)
    pet.value = res.data || null
  } catch (error) {
    ElMessage.error('获取宠物信息失败')
  } finally {
    loading.value = false
  }
}

const handlePreview = (index) => {
  if (pet.value?.images?.[index]) {
    previewUrl.value = pet.value.images[index]
    previewVisible.value = true
  }
}

const goBack = () => {
  router.push({ name: 'PetList' })
}

const goEdit = () => {
  router.push({ name: 'PetEdit', params: { id: route.params.id } })
}

const handleDelete = () => {
  ElMessageBox.confirm('确定要删除这只宠物的档案吗？此操作不可恢复。', '删除确认', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      await deletePet(route.params.id)
      ElMessage.success('删除成功')
      router.push({ name: 'PetList' })
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.pet-detail-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  min-height: calc(100vh - 120px);
}

/* Hero Section */
.hero-section {
  display: flex;
  gap: 32px;
  padding: 32px;
  margin-bottom: 28px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

.hero-image-wrapper {
  position: relative;
  width: 280px;
  height: 280px;
  border-radius: 20px;
  overflow: hidden;
  flex-shrink: 0;
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-gender {
  position: absolute;
  top: 16px;
  right: 16px;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  backdrop-filter: blur(8px);
}

.hero-gender.male {
  background: rgba(64, 158, 255, 0.85);
}

.hero-gender.female {
  background: rgba(245, 108, 108, 0.85);
}

.hero-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 16px;
}

.pet-name {
  font-size: 36px;
  font-weight: 700;
  margin: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.pet-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.species-tag {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  border: none !important;
}

.pet-age {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  color: #718096;
  margin: 0;
}

/* Info Grid */
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
  margin-bottom: 24px;
}

.info-items {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-label {
  font-size: 12px;
  color: #a0aec0;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 15px;
  color: #2d3748;
  font-weight: 500;
}

.description-text {
  line-height: 1.7;
  white-space: pre-wrap;
}

.empty-hint {
  grid-column: 1 / -1;
  text-align: center;
  color: #a0aec0;
  font-size: 14px;
  padding: 20px 0;
}

/* Photo Wall */
.photo-wall-section {
  margin-bottom: 24px;
}

.photo-wall {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 12px;
}

.photo-item {
  position: relative;
  padding-top: 100%;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
}

.photo-img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.photo-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(102, 126, 234, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.photo-item:hover .photo-img {
  transform: scale(1.08);
}

.photo-item:hover .photo-overlay {
  opacity: 1;
}

/* Action Bar */
.action-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 32px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

.action-right {
  display: flex;
  gap: 12px;
}

.action-btn {
  height: 42px;
  padding: 0 24px;
  border-radius: 21px;
  font-size: 14px;
  font-weight: 500;
}

.edit-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.edit-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.back-btn {
  border: 2px solid #e2e8f0;
  color: #718096;
}

.back-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

/* Loading */
.loading-wrapper {
  padding: 60px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  border-radius: 16px;
}

/* Responsive */
@media (max-width: 768px) {
  .hero-section {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .hero-image-wrapper {
    width: 200px;
    height: 200px;
  }

  .pet-tags {
    justify-content: center;
  }

  .pet-age {
    justify-content: center;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .action-bar {
    flex-direction: column;
    gap: 12px;
  }

  .action-right {
    width: 100%;
    justify-content: center;
  }
}
</style>
