<template>
  <div class="category-manage-page">
    <h2 class="page-title">分类管理</h2>

    <!-- ========== 操作栏 ========== -->
    <div class="action-bar">
      <el-button type="primary" :icon="Plus" @click="openDialog()">添加分类</el-button>
    </div>

    <!-- ========== 分类表格 ========== -->
    <div class="table-card">
      <el-table :data="categoryList" v-loading="loading" stripe class="admin-table">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="名称" min-width="160">
          <template #default="{ row }">
            <span class="text-title">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="110">
          <template #default="{ row }">
            <el-tag
              :type="row.type === 'service' ? 'primary' : 'success'"
              size="small" effect="light" round
            >
              {{ row.type === 'service' ? '服务分类' : '商品分类' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="100">
          <template #default="{ row }">
            <span class="text-icon">{{ row.icon || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center">
          <template #default="{ row }">
            {{ row.sort ?? 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 1 || row.status === 'active' ? 'success' : 'danger'"
              size="small" effect="light" round
            >
              {{ row.status === 1 || row.status === 'active' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text size="small" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm
              title="确定要删除此分类吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" text size="small">删除</el-button>
              </template>
            </el-popconfirm>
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
          @size-change="loadCategories"
          @current-change="loadCategories"
        />
      </div>
    </div>

    <!-- ========== 添加/编辑弹窗 ========== -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : '添加分类'"
      width="480px"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入分类名称" maxlength="20" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="formData.type">
            <el-radio value="service">服务分类</el-radio>
            <el-radio value="product">商品分类</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="图标名称" prop="icon">
          <el-input v-model="formData.icon" placeholder="如: Brush, Goods" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="formData.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="formData.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
            inline-prompt
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getCategoryList, addCategory, updateCategory, deleteCategory } from '@/api/admin'

const loading = ref(false)
const submitLoading = ref(false)
const categoryList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const editingId = ref(null)

const queryParams = reactive({
  page: 1,
  pageSize: 10
})

const formData = reactive({
  name: '',
  type: 'service',
  icon: '',
  sort: 0,
  status: 1
})

const formRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择分类类型', trigger: 'change' }]
}

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await getCategoryList(queryParams)
    const d = res.data || {}
    categoryList.value = d.records || d.list || d.rows || []
    total.value = d.total || 0
  } catch (e) {
    console.error('加载分类列表失败', e)
  } finally {
    loading.value = false
  }
}

const openDialog = (row = null) => {
  if (row) {
    isEdit.value = true
    editingId.value = row.id
    Object.assign(formData, {
      name: row.name,
      type: row.type,
      icon: row.icon || '',
      sort: row.sort ?? 0,
      status: row.status ?? 1
    })
  } else {
    isEdit.value = false
    editingId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

const resetForm = () => {
  formData.name = ''
  formData.type = 'service'
  formData.icon = ''
  formData.sort = 0
  formData.status = 1
  formRef.value?.clearValidate()
}

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
  } catch (e) {
    return
  }
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateCategory(editingId.value, { ...formData })
      ElMessage.success('更新成功')
    } else {
      await addCategory({ ...formData })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadCategories()
  } catch (e) {
    console.error('保存分类失败', e)
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await deleteCategory(row.id)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (e) {
    console.error('删除分类失败', e)
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.category-manage-page {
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

/* 操作栏 */
.action-bar {
  margin-bottom: 20px;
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

.text-icon {
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 12px;
  color: #667eea;
  background: rgba(102, 126, 234, 0.06);
  padding: 2px 8px;
  border-radius: 6px;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
