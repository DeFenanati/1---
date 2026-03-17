<template>
  <div class="user-manage-page">
    <h2 class="page-title">用户管理</h2>

    <!-- ========== 搜索栏 ========== -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索用户名 / 手机号"
        clearable
        prefix-icon="Search"
        class="search-input"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.role" placeholder="角色筛选" clearable class="search-select">
        <el-option label="全部角色" value="" />
        <el-option label="宠物主" value="pet_owner" />
        <el-option label="服务商" value="service_provider" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- ========== 用户表格 ========== -->
    <div class="table-card">
      <el-table :data="userList" v-loading="loading" stripe class="admin-table">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120">
          <template #default="{ row }">
            {{ row.nickname || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="110">
          <template #default="{ row }">
            <el-tag :type="roleTagType(row.role)" effect="light" round size="small">
              {{ roleText(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="130">
          <template #default="{ row }">
            {{ row.phone || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 || row.status === 'active' ? 'success' : 'danger'" effect="light" round size="small">
              {{ row.status === 1 || row.status === 'active' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="170" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1 || row.status === 'active'"
              active-text="启用"
              inactive-text="禁用"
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
          @size-change="loadUsers"
          @current-change="loadUsers"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getUserList, updateUserStatus } from '@/api/admin'

const loading = ref(false)
const userList = ref([])
const total = ref(0)

const queryParams = reactive({
  keyword: '',
  role: '',
  page: 1,
  pageSize: 10
})

const roleText = (role) => {
  const map = { pet_owner: '宠物主', service_provider: '服务商', admin: '管理员' }
  return map[role] || role || '未知'
}

const roleTagType = (role) => {
  const map = { pet_owner: 'primary', service_provider: 'success', admin: 'danger' }
  return map[role] || 'info'
}

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    const d = res.data || {}
    userList.value = d.records || d.list || d.rows || []
    total.value = d.total || 0
  } catch (e) {
    console.error('加载用户列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  loadUsers()
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.role = ''
  queryParams.page = 1
  loadUsers()
}

const handleToggleStatus = async (row, val) => {
  const newStatus = val ? 1 : 0
  const actionText = val ? '启用' : '禁用'
  try {
    await ElMessageBox.confirm(`确定要${actionText}用户「${row.username}」吗？`, '操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(`已${actionText}`)
    loadUsers()
  } catch (e) {
    // cancelled or error
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-manage-page {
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
  width: 240px;
}

.search-select {
  width: 160px;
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

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
