<template>
  <div class="content-manage-page">
    <h2 class="page-title">社区内容管理</h2>

    <!-- ========== 搜索栏 ========== -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索标题 / 内容关键词"
        clearable
        prefix-icon="Search"
        class="search-input"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.status" placeholder="状态筛选" clearable class="search-select">
        <el-option label="全部状态" value="" />
        <el-option label="显示" value="visible" />
        <el-option label="隐藏" value="hidden" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- ========== 内容表格 ========== -->
    <div class="table-card">
      <el-table :data="postList" v-loading="loading" stripe class="admin-table">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <span class="text-title">{{ row.title || '(无标题)' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" min-width="110">
          <template #default="{ row }">
            {{ row.authorName || row.author || row.nickname || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="topic" label="话题" width="110">
          <template #default="{ row }">
            <el-tag v-if="row.topic || row.topicName" size="small" effect="plain" round>
              {{ row.topicName || row.topic }}
            </el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="likeCount" label="点赞数" width="80" align="center">
          <template #default="{ row }">
            <span class="text-stat">{{ row.likeCount ?? 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="commentCount" label="评论数" width="80" align="center">
          <template #default="{ row }">
            <span class="text-stat">{{ row.commentCount ?? 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'visible' || row.status === 1 ? 'success' : 'danger'"
              size="small" effect="light" round
            >
              {{ row.status === 'visible' || row.status === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="170" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 'visible' || row.status === 1"
              active-text="显示"
              inactive-text="隐藏"
              inline-prompt
              @change="(val) => handleToggleStatus(row, val)"
            />
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadPosts"
          @current-change="loadPosts"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getAdminPostList, updatePostStatus } from '@/api/admin'

const loading = ref(false)
const postList = ref([])
const total = ref(0)

const queryParams = reactive({
  keyword: '',
  status: '',
  page: 1,
  pageSize: 10
})

const loadPosts = async () => {
  loading.value = true
  try {
    const res = await getAdminPostList(queryParams)
    const d = res.data || {}
    postList.value = d.records || d.list || d.rows || []
    total.value = d.total || 0
  } catch (e) {
    console.error('加载帖子列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  loadPosts()
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.status = ''
  queryParams.page = 1
  loadPosts()
}

const handleToggleStatus = async (row, val) => {
  const newStatus = val ? 'visible' : 'hidden'
  const actionText = val ? '显示' : '隐藏'
  try {
    await ElMessageBox.confirm(`确定要${actionText}帖子「${row.title}」吗？`, '操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updatePostStatus(row.id, newStatus)
    ElMessage.success(`已${actionText}`)
    loadPosts()
  } catch (e) {
    // cancelled or error
  }
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.content-manage-page {
  animation: fadeIn 0.4s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(16px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #2d3748;
  margin: 0 0 24px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-title::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 22px;
  border-radius: 2px;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
}

/* 搜索栏 */
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(102, 126, 234, 0.08);
}

.search-input {
  width: 280px;
}

.search-select {
  width: 150px;
}

/* 表格卡片 */
.table-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(102, 126, 234, 0.08);
}

.admin-table {
  border-radius: 10px;
  overflow: hidden;
}

.admin-table :deep(.el-table__header th) {
  background: #f8f9fd !important;
  color: #4a5568;
  font-weight: 600;
  font-size: 13px;
}

.admin-table :deep(.el-table__row) {
  font-size: 13px;
}

.text-title {
  font-weight: 500;
  color: #2d3748;
}

.text-stat {
  font-weight: 600;
  color: #667eea;
}

.text-muted {
  color: #cbd5e0;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
