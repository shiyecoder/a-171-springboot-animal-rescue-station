<template>
  <!-- 动物分类管理页面 -->
  <div class="category-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <!-- 分类名称搜索 -->
        <el-form-item label="分类名称">
          <el-input v-model="queryParams.categoryName" placeholder="请输入分类名称" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 搜索和重置按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card class="table-card" shadow="never">
      <!-- 工具栏 -->
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">新增分类</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" align="center" />
        <el-table-column prop="categoryName" label="分类名称" min-width="150" />
        <el-table-column prop="description" label="描述" min-width="250" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" min-width="80" align="center" />
        <!-- 状态列 -->
        <el-table-column label="状态" min-width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">启用</el-tag>
            <el-tag v-else type="info">禁用</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间 -->
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑分类对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : '新增分类'"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <!-- 分类名称 -->
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="formData.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <!-- 描述 -->
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="4" placeholder="请输入分类描述" />
        </el-form-item>
        <!-- 排序 -->
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="9999" />
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 动物分类管理页面
 * 功能：动物分类的增删改查、分页
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryList, addCategory, updateCategory, deleteCategory } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat'

// ==================== 查询参数 ====================
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  categoryName: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])     // 表格数据列表
const total = ref(0)          // 数据总数
const loading = ref(false)    // 加载状态

// ==================== 对话框相关 ====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

/** 分类表单数据 */
const formData = reactive({
  id: null,
  categoryName: '',
  description: '',
  sortOrder: 0,
  status: 1
})

/** 表单校验规则 */
const formRules = reactive({
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
})

/**
 * 加载分类列表数据
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getCategoryList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error('获取分类列表失败:', err)
  } finally {
    loading.value = false
  }
}

/** 搜索按钮 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件 */
function handleReset() {
  queryParams.categoryName = ''
  queryParams.pageNum = 1
  loadData()
}

/** 新增分类 */
function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑分类 */
function handleEdit(row) {
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    categoryName: row.categoryName,
    description: row.description || '',
    sortOrder: row.sortOrder || 0,
    status: row.status ?? 1
  })
  dialogVisible.value = true
}

/** 删除分类 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该分类吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCategory(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/** 提交分类表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateCategory({ ...formData })
        ElMessage.success('编辑成功')
      } else {
        await addCategory({ ...formData })
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (err) {
      ElMessage.error(isEdit.value ? '编辑失败' : '新增失败')
    }
  })
}

/** 重置表单数据 */
function resetForm() {
  Object.assign(formData, {
    id: null,
    categoryName: '',
    description: '',
    sortOrder: 0,
    status: 1
  })
  formRef.value?.resetFields()
}

// ==================== 页面初始化 ====================
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 动物分类管理页面样式 */
.category-manage {
  padding: 20px;
}

/* 搜索卡片 */
.search-card {
  margin-bottom: 16px;
}
.search-card :deep(.el-card__body) {
  padding-bottom: 2px;
}

/* 工具栏 */
.toolbar {
  margin-bottom: 16px;
}

/* 分页容器 */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* 主色调覆盖 */
.category-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}

.category-manage :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2196F3;
}
</style>
