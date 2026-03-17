<template>
  <div class="pet-list-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">我的宠物</h1>
        <p class="page-subtitle">管理您的宠物档案，记录它们的成长点滴</p>
      </div>
      <el-button type="primary" class="add-btn" @click="goToCreate">
        <el-icon><Plus /></el-icon>
        添加宠物
      </el-button>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="3" animated />
    </div>

    <!-- Pet Grid -->
    <div v-else-if="petList.length > 0" class="pet-grid">
      <PetCard
        v-for="pet in petList"
        :key="pet.id"
        :pet="pet"
        @click="goToDetail(pet)"
      />
    </div>

    <!-- Empty State -->
    <GlassCard v-else :hoverable="false">
      <EmptyState description="还没有添加宠物哦">
        <el-button type="primary" class="empty-add-btn" @click="goToCreate">
          <el-icon><Plus /></el-icon>
          立即添加
        </el-button>
      </EmptyState>
    </GlassCard>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getMyPets } from '@/api/pet'
import PetCard from '@/components/business/PetCard.vue'
import GlassCard from '@/components/common/GlassCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()

const petList = ref([])
const loading = ref(false)

const fetchPets = async () => {
  loading.value = true
  try {
    const res = await getMyPets()
    petList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取宠物列表失败')
  } finally {
    loading.value = false
  }
}

const goToCreate = () => {
  router.push({ name: 'PetCreate' })
}

const goToDetail = (pet) => {
  router.push({ name: 'PetDetail', params: { id: pet.id } })
}

onMounted(() => {
  fetchPets()
})
</script>

<style scoped>
.pet-list-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  min-height: calc(100vh - 120px);
}

/* Header */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 32px;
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

.add-btn {
  height: 44px;
  padding: 0 28px;
  border-radius: 22px;
  font-size: 15px;
  font-weight: 500;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: #fff;
  transition: all 0.3s ease;
}

.add-btn:hover {
  opacity: 0.9;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

/* Grid */
.pet-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

@media (max-width: 1024px) {
  .pet-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .pet-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .page-header {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }
}

@media (max-width: 480px) {
  .pet-grid {
    grid-template-columns: 1fr;
  }
}

/* Loading */
.loading-wrapper {
  padding: 40px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  border-radius: 16px;
}

/* Empty State Button */
.empty-add-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 22px;
  padding: 0 28px;
  height: 40px;
  color: #fff;
  font-weight: 500;
}

.empty-add-btn:hover {
  opacity: 0.9;
}
</style>
