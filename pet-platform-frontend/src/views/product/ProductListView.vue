<template>
  <div class="product-list-page">
    <!-- Search Section -->
    <div class="search-section">
      <SearchBar
        v-model="searchKeyword"
        placeholder="搜索宠物商品..."
        @search="handleSearch"
      />
    </div>

    <!-- Filter Section -->
    <GlassCard :hoverable="false" padding="20px 24px">
      <div class="filter-section">
        <!-- Category Tabs -->
        <div class="filter-row">
          <span class="filter-label">商品分类</span>
          <el-radio-group v-model="filters.categoryId" @change="handleFilterChange">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button
              v-for="cat in categories"
              :key="cat.id"
              :value="cat.id"
            >
              {{ cat.name }}
            </el-radio-button>
          </el-radio-group>
        </div>

        <!-- Price Range & Sort -->
        <div class="filter-row">
          <span class="filter-label">价格范围</span>
          <div class="price-range">
            <el-input-number
              v-model="filters.minPrice"
              :min="0"
              :max="99999"
              :controls="false"
              placeholder="最低价"
              size="default"
              class="price-input"
            />
            <span class="price-divider">—</span>
            <el-input-number
              v-model="filters.maxPrice"
              :min="0"
              :max="99999"
              :controls="false"
              placeholder="最高价"
              size="default"
              class="price-input"
            />
            <el-button class="filter-apply-btn" @click="handleFilterChange">筛选</el-button>
          </div>

          <span class="filter-label sort-label">排序</span>
          <el-select v-model="filters.sort" placeholder="默认排序" @change="handleFilterChange" class="sort-select">
            <el-option label="默认排序" value="" />
            <el-option label="价格升序" value="price_asc" />
            <el-option label="价格降序" value="price_desc" />
            <el-option label="评分最高" value="rating_desc" />
            <el-option label="销量最高" value="sales_desc" />
          </el-select>
        </div>
      </div>
    </GlassCard>

    <!-- Loading -->
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="4" animated />
    </div>

    <!-- Product Grid -->
    <div v-else-if="productList.length > 0" class="product-grid">
      <ProductCard
        v-for="item in productList"
        :key="item.id"
        :product="item"
        @click="goToDetail(item)"
      />
    </div>

    <!-- Empty State -->
    <GlassCard v-else :hoverable="false">
      <EmptyState description="暂无符合条件的商品" />
    </GlassCard>

    <!-- Pagination -->
    <div v-if="total > 0" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[12, 24, 36]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="handlePageChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductList, getProductCategories } from '@/api/product'
import SearchBar from '@/components/common/SearchBar.vue'
import GlassCard from '@/components/common/GlassCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ProductCard from '@/components/business/ProductCard.vue'

const router = useRouter()

const searchKeyword = ref('')
const productList = ref([])
const categories = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const filters = reactive({
  categoryId: '',
  minPrice: undefined,
  maxPrice: undefined,
  sort: '',
})

const fetchCategories = async () => {
  try {
    const res = await getProductCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类失败', error)
  }
}

const fetchList = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      keyword: searchKeyword.value || undefined,
      categoryId: filters.categoryId || undefined,
      minPrice: filters.minPrice ?? undefined,
      maxPrice: filters.maxPrice ?? undefined,
      sort: filters.sort || undefined,
    }
    const res = await getProductList(params)
    productList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('获取商品列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchList()
}

const handleFilterChange = () => {
  currentPage.value = 1
  fetchList()
}

const handlePageChange = () => {
  fetchList()
}

const goToDetail = (product) => {
  router.push({ name: 'ProductDetail', params: { id: product.id } })
}

onMounted(() => {
  fetchCategories()
  fetchList()
})
</script>

<style scoped>
.product-list-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  min-height: calc(100vh - 120px);
}

/* Search */
.search-section {
  display: flex;
  justify-content: center;
  margin-bottom: 24px;
  padding: 28px 32px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

/* Filter */
.filter-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-label {
  font-size: 14px;
  font-weight: 600;
  color: #4a5568;
  white-space: nowrap;
  min-width: 60px;
}

.sort-label {
  margin-left: 24px;
}

.filter-section :deep(.el-radio-button__inner) {
  border-radius: 18px !important;
  border: none;
  padding: 6px 16px;
  font-size: 13px;
  box-shadow: none !important;
}

.filter-section :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  box-shadow: none !important;
}

.filter-section :deep(.el-radio-group) {
  flex-wrap: wrap;
  gap: 6px;
}

.price-range {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price-input {
  width: 120px;
}

.price-input :deep(.el-input__wrapper) {
  border-radius: 10px;
}

.price-divider {
  color: #cbd5e0;
}

.filter-apply-btn {
  border-radius: 18px;
  padding: 0 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: #fff;
  font-size: 13px;
}

.filter-apply-btn:hover {
  opacity: 0.9;
}

.sort-select {
  width: 140px;
}

.sort-select :deep(.el-input__wrapper) {
  border-radius: 10px;
}

/* Grid */
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  margin-top: 24px;
}

@media (max-width: 1200px) {
  .product-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .filter-row {
    flex-direction: column;
    align-items: flex-start;
  }

  .sort-label {
    margin-left: 0;
  }
}

@media (max-width: 480px) {
  .product-grid {
    grid-template-columns: 1fr;
  }
}

/* Loading */
.loading-wrapper {
  margin-top: 24px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  border-radius: 16px;
}

/* Pagination */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
}

.pagination-wrapper :deep(.el-pagination.is-background .el-pager li.is-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.pagination-wrapper :deep(.el-pagination.is-background .el-pager li:hover) {
  color: #667eea;
}
</style>
