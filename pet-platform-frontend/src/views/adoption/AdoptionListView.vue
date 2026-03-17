<template>
  <div class="adoption-list-page">
    <!-- Banner -->
    <div class="banner">
      <div class="banner-content">
        <h1 class="banner-title">为它找到温暖的家</h1>
        <p class="banner-desc">每一个生命都值得被温柔以待，领养代替购买</p>
        <div class="banner-stats">
          <div class="stat-item">
            <span class="stat-num">{{ total }}+</span>
            <span class="stat-label">等待领养</span>
          </div>
        </div>
      </div>
      <div class="banner-decoration">
        <div class="deco-circle c1"></div>
        <div class="deco-circle c2"></div>
        <div class="deco-circle c3"></div>
      </div>
    </div>

    <div class="container">
      <!-- Search & Filter -->
      <GlassCard class="filter-card" :hoverable="false">
        <div class="filter-bar">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索宠物名称、品种..."
            size="large"
            clearable
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" size="large" class="gradient-btn" @click="handleSearch">
            搜索
          </el-button>
        </div>
        <div class="species-filter">
          <span
            v-for="sp in speciesList"
            :key="sp.value"
            class="species-tag"
            :class="{ active: queryParams.species === sp.value }"
            @click="handleSpeciesChange(sp.value)"
          >
            {{ sp.label }}
          </span>
        </div>
      </GlassCard>

      <!-- Grid -->
      <div v-loading="loading" class="adoption-grid">
        <template v-if="list.length > 0">
          <div
            v-for="item in list"
            :key="item.id"
            class="adoption-card"
            @click="$router.push(`/adoption/${item.id}`)"
          >
            <div class="card-image">
              <img :src="item.coverImage || item.images?.[0] || defaultCover" />
              <div class="card-status">
                <el-tag
                  :type="item.status === 'available' ? 'success' : item.status === 'adopted' ? 'info' : 'warning'"
                  size="small"
                  effect="dark"
                  round
                >
                  {{ statusLabel(item.status) }}
                </el-tag>
              </div>
              <div v-if="item.gender" class="card-gender" :class="item.gender">
                {{ item.gender === 'male' ? '\u2642' : '\u2640' }}
              </div>
            </div>
            <div class="card-content">
              <h3 class="card-name">{{ item.petName || item.name }}</h3>
              <p class="card-breed">{{ item.species || '' }} &middot; {{ item.breed || '未知品种' }}</p>
              <div class="card-meta">
                <span v-if="item.age" class="meta-item">
                  <el-icon><Timer /></el-icon> {{ item.age }}
                </span>
                <span v-if="item.location || item.city" class="meta-item">
                  <el-icon><Location /></el-icon> {{ item.location || item.city }}
                </span>
              </div>
            </div>
          </div>
        </template>
        <div v-else-if="!loading" class="empty-wrapper">
          <EmptyState description="暂无领养信息">
            <el-button type="primary" class="gradient-btn" @click="$router.push('/adoption/publish')">
              发布领养
            </el-button>
          </EmptyState>
        </div>
      </div>

      <!-- Pagination -->
      <div v-if="total > 0" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :total="total"
          :page-sizes="[12, 24, 36]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Timer, Location } from '@element-plus/icons-vue'
import { getAdoptionList } from '@/api/adoption'
import GlassCard from '@/components/common/GlassCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjEwMCIgeT0iMTA1IiBmb250LXNpemU9IjE0IiBmaWxsPSIjY2NjIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIj7mm7TmlrDkuK08L3RleHQ+PC9zdmc+'

const queryParams = reactive({
  page: 1,
  size: 12,
  keyword: '',
  species: ''
})

const speciesList = [
  { label: '全部', value: '' },
  { label: '猫', value: 'cat' },
  { label: '狗', value: 'dog' },
  { label: '兔', value: 'rabbit' },
  { label: '鸟', value: 'bird' },
  { label: '其他', value: 'other' }
]

const statusLabel = (status) => {
  const map = { available: '待领养', adopted: '已领养', pending: '审核中', closed: '已关闭' }
  return map[status] || '待领养'
}

const handleSearch = () => {
  queryParams.page = 1
  loadList()
}

const handleSpeciesChange = (val) => {
  queryParams.species = val
  queryParams.page = 1
  loadList()
}

const loadList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.keyword) delete params.keyword
    if (!params.species) delete params.species
    const res = await getAdoptionList(params)
    list.value = res.data?.records || res.data?.list || res.data || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('加载领养列表失败:', err)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.adoption-list-page {
  min-height: calc(100vh - 70px);
  background: linear-gradient(135deg, #f5f7fa 0%, #f0f2f5 100%);
}

/* Banner */
.banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 50px 0 70px;
  margin-bottom: -30px;
  position: relative;
  overflow: hidden;
}

.banner::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 50px;
  background: linear-gradient(135deg, #f5f7fa 0%, #f0f2f5 100%);
  border-radius: 30px 30px 0 0;
}

.banner-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  position: relative;
  z-index: 1;
}

.banner-title {
  font-size: 36px;
  font-weight: 800;
  color: #fff;
  margin: 0 0 12px;
}

.banner-desc {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 24px;
}

.banner-stats {
  display: flex;
  gap: 32px;
}

.stat-item {
  display: flex;
  flex-direction: column;
}

.stat-num {
  font-size: 28px;
  font-weight: 800;
  color: #fff;
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
}

.banner-decoration {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 50%;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
}

.deco-circle.c1 { width: 300px; height: 300px; top: -80px; right: -60px; }
.deco-circle.c2 { width: 200px; height: 200px; bottom: -40px; right: 100px; }
.deco-circle.c3 { width: 120px; height: 120px; top: 30px; right: 200px; }

/* Container */
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px 40px;
  position: relative;
  z-index: 1;
}

/* Filter */
.filter-card {
  margin-bottom: 24px;
}

.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 12px;
}

.species-filter {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.species-tag {
  padding: 6px 18px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  color: #718096;
  background: #f7fafc;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.species-tag:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

.species-tag.active {
  color: #fff;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
}

/* Grid */
.adoption-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
  min-height: 200px;
}

.empty-wrapper {
  grid-column: 1 / -1;
}

.adoption-card {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.adoption-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 48px rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.2);
}

.card-image {
  position: relative;
  aspect-ratio: 4/3;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.adoption-card:hover .card-image img {
  transform: scale(1.06);
}

.card-status {
  position: absolute;
  top: 12px;
  left: 12px;
}

.card-gender {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 700;
  color: #fff;
}

.card-gender.male {
  background: rgba(54, 133, 255, 0.85);
}

.card-gender.female {
  background: rgba(255, 107, 129, 0.85);
}

.card-content {
  padding: 16px;
}

.card-name {
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  margin: 0 0 6px;
}

.card-breed {
  font-size: 13px;
  color: #a0aec0;
  margin: 0 0 10px;
}

.card-meta {
  display: flex;
  gap: 16px;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #718096;
}

.meta-item .el-icon {
  color: #667eea;
  font-size: 14px;
}

/* Pagination */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.pagination-wrapper :deep(.el-pagination.is-background .el-pager li.is-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.gradient-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  font-weight: 500;
}

.gradient-btn:hover {
  opacity: 0.9;
}
</style>
