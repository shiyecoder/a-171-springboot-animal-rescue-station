<template>
  <!-- 求助帖管理页面 -->
  <div class="help-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <!-- 标题搜索 -->
        <el-form-item label="标题">
          <el-input v-model="queryParams.title" placeholder="请输入标题" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 状态筛选 -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已解决" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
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
        <el-button type="primary" @click="handleAdd">发布求助帖</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" align="center" />
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="nickname" label="发布人" min-width="100" />
        <el-table-column prop="contact" label="联系电话" min-width="120" />
        <el-table-column prop="location" label="地点" min-width="150" show-overflow-tooltip />
        <!-- 图片列 -->
        <el-table-column label="图片" min-width="80" align="center">
          <template #default="{ row }">
            <el-image v-if="row.image" :src="getImageUrl(row.image)" style="width: 60px; height: 60px" fit="cover" :preview-src-list="[getImageUrl(row.image)]" preview-teleported />
            <span v-else>暂无</span>
          </template>
        </el-table-column>
        <!-- 状态列 -->
        <el-table-column label="状态" min-width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handleRemark" label="处理说明" min-width="160" show-overflow-tooltip />
        <!-- 发布时间 -->
        <el-table-column label="发布时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link @click="handleProcess(row)" v-if="row.status !== 2 && row.status !== 3">处理</el-button>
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

    <!-- 新增/编辑求助帖对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑求助帖' : '发布求助帖'"
      width="650px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <!-- 标题 -->
        <el-form-item label="标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入标题" />
        </el-form-item>
        <!-- 内容 -->
        <el-form-item label="内容" prop="content">
          <el-input v-model="formData.content" type="textarea" :rows="5" placeholder="请输入求助内容" />
        </el-form-item>
        <!-- 联系电话 -->
        <el-form-item label="联系电话" prop="contact">
          <el-input v-model="formData.contact" placeholder="请输入联系电话" />
        </el-form-item>
        <!-- 地点 -->
        <el-form-item label="地点" prop="location">
          <el-input v-model="formData.location" placeholder="请输入地点" />
        </el-form-item>
        <!-- 图片上传 -->
        <el-form-item label="图片" prop="image">
          <ImageUpload v-model="formData.image" />
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已解决" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 处理求助帖对话框 -->
    <el-dialog
      v-model="processDialogVisible"
      title="处理求助帖"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="processFormRef" :model="processForm" :rules="processRules" label-width="90px">
        <el-form-item label="当前状态">
          <el-tag :type="statusTagType(processForm.oldStatus)" size="small">{{ statusLabel(processForm.oldStatus) }}</el-tag>
        </el-form-item>
        <el-form-item label="更改为" prop="status">
          <el-select v-model="processForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="处理中" :value="1" />
            <el-option label="已解决" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理说明" prop="handleRemark">
          <el-input v-model="processForm.handleRemark" type="textarea" :rows="4" placeholder="请填写处理说明，如处理方式、结果等..." maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="processSubmitting" @click="handleSubmitProcess">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 求助帖管理页面
 * 功能：求助帖的增删改查、分页、图片上传
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getHelpList, getHelpById, addHelp, updateHelp, deleteHelp } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat.js'
import ImageUpload from '@/components/ImageUpload.vue'

// ==================== 查询参数 ====================
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  status: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])     // 表格数据列表
const total = ref(0)          // 数据总数
const loading = ref(false)    // 加载状态

// ==================== 对话框相关 ====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

/** 求助帖表单数据 */
const formData = reactive({
  id: null,
  title: '',
  content: '',
  contact: '',
  location: '',
  image: '',
  status: 0
})

/** 表单校验规则 */
const formRules = reactive({
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
})

/** 状态标签类型 */
function statusTagType(status) {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return map[status] ?? 'info'
}

/** 状态文字 */
function statusLabel(status) {
  const map = { 0: '待处理', 1: '处理中', 2: '已解决', 3: '已关闭' }
  return map[status] ?? '待处理'
}

/**
 * 获取图片完整URL
 */
function getImageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/uploads/')) path = path.substring('/uploads/'.length)
  return '/api/file/' + path
}

/**
 * 加载求助帖列表数据
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getHelpList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error('获取求助帖列表失败:', err)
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
  queryParams.title = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadData()
}

/** 新增求助帖 */
function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑求助帖 */
async function handleEdit(row) {
  isEdit.value = true
  try {
    const res = await getHelpById(row.id)
    const data = res.data || row
    Object.assign(formData, {
      id: data.id,
      title: data.title || '',
      content: data.content || '',
      contact: data.contact || '',
      location: data.location || '',
      image: data.image || '',
      status: data.status ?? 0
    })
    dialogVisible.value = true
  } catch (err) {
    ElMessage.error('获取求助帖详情失败')
  }
}

/** 删除求助帖 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该求助帖吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteHelp(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// ==================== 处理对话框 ====================
const processDialogVisible = ref(false)
const processSubmitting = ref(false)
const processFormRef = ref(null)
const processForm = reactive({
  id: null,
  oldStatus: 0,
  status: undefined,
  handleRemark: ''
})
const processRules = {
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  handleRemark: [{ required: true, message: '请填写处理说明', trigger: 'blur' }]
}

/** 打开处理对话框 */
function handleProcess(row) {
  processForm.id = row.id
  processForm.oldStatus = row.status ?? 0
  processForm.status = undefined
  processForm.handleRemark = row.handleRemark || ''
  processDialogVisible.value = true
}

/** 提交处理 */
async function handleSubmitProcess() {
  if (!processFormRef.value) return
  const valid = await processFormRef.value.validate().catch(() => false)
  if (!valid) return

  processSubmitting.value = true
  try {
    await updateHelp({
      id: processForm.id,
      status: processForm.status,
      handleRemark: processForm.handleRemark
    })
    ElMessage.success('处理成功')
    processDialogVisible.value = false
    loadData()
  } catch (err) {
    ElMessage.error('处理失败')
  } finally {
    processSubmitting.value = false
  }
}

/** 提交求助帖表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateHelp({ ...formData })
        ElMessage.success('编辑成功')
      } else {
        await addHelp({ ...formData })
        ElMessage.success('发布成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (err) {
      ElMessage.error(isEdit.value ? '编辑失败' : '发布失败')
    }
  })
}

/** 重置表单数据 */
function resetForm() {
  Object.assign(formData, {
    id: null,
    title: '',
    content: '',
    contact: '',
    address: '',
    image: '',
    status: 0
  })
  formRef.value?.resetFields()
}

// ==================== 页面初始化 ====================
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 求助帖管理页面样式 */
.help-manage {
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
.help-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}

.help-manage :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2196F3;
}
</style>
