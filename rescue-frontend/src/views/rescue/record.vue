<template>
  <!-- 救助记录管理页面 -->
  <div class="rescue-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <!-- 救助人搜索 -->
        <el-form-item label="救助人">
          <el-input v-model="queryParams.rescuer" placeholder="请输入救助人" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 救助地点搜索 -->
        <el-form-item label="救助地点">
          <el-input v-model="queryParams.rescueLocation" placeholder="请输入救助地点" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 日期范围筛选 -->
        <el-form-item label="救助时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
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
        <el-button type="primary" @click="handleAdd">新增记录</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" align="center" />
        <el-table-column prop="animalName" label="动物名称" min-width="100" />
        <el-table-column prop="rescuer" label="救助人" min-width="100" />
        <el-table-column prop="rescueLocation" label="救助地点" min-width="150" show-overflow-tooltip />
        <!-- 救助时间 -->
        <el-table-column label="救助时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.rescueTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="动物状态" min-width="150" show-overflow-tooltip />
        <!-- 图片列 -->
        <el-table-column label="图片" min-width="80" align="center">
          <template #default="{ row }">
            <el-image v-if="row.image" :src="getImageUrl(row.image)" style="width: 60px; height: 60px" fit="cover" :preview-src-list="[getImageUrl(row.image)]" preview-teleported />
            <span v-else>暂无</span>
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

    <!-- 新增/编辑救助记录对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑救助记录' : '新增救助记录'"
      width="650px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <!-- 动物选择 -->
        <el-form-item label="动物" prop="animalId">
          <el-select v-model="formData.animalId" placeholder="请选择动物" filterable style="width: 100%">
            <el-option v-for="item in animalOptions" :key="item.id" :label="item.animalName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 救助人 -->
        <el-form-item label="救助人" prop="rescuer">
          <el-input v-model="formData.rescuer" placeholder="请输入救助人" />
        </el-form-item>
        <!-- 救助地点 -->
        <el-form-item label="救助地点" prop="rescueLocation">
          <el-input v-model="formData.rescueLocation" placeholder="请输入救助地点" />
        </el-form-item>
        <!-- 救助时间 -->
        <el-form-item label="救助时间" prop="rescueTime">
          <el-date-picker v-model="formData.rescueTime" type="datetime" placeholder="请选择救助时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <!-- 动物状态/描述 -->
        <el-form-item label="动物状态" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请描述发现时动物的状态及处理方式" />
        </el-form-item>
        <!-- 图片上传 -->
        <el-form-item label="救助图片" prop="image">
          <ImageUpload v-model="formData.image" />
        </el-form-item>
        <!-- 救助费用 -->
        <el-form-item label="救助费用" prop="cost">
          <el-input-number v-model="formData.cost" :min="0" :precision="2" placeholder="请输入救助费用" style="width: 100%" />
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
 * 救助记录管理页面
 * 功能：救助记录的增删改查、分页、图片上传
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRescueList, getRescueById, addRescue, updateRescue, deleteRescue, getAnimalList } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat.js'
import ImageUpload from '@/components/ImageUpload.vue'

// ==================== 动物选项（下拉框用） ====================
const animalOptions = ref([])

/** 加载动物列表（用于下拉框选择） */
async function loadAnimalOptions() {
  try {
    const res = await getAnimalList({ pageNum: 1, pageSize: 1000 })
    animalOptions.value = res.data.records || res.data.list || []
  } catch (err) {
    console.error('获取动物列表失败:', err)
  }
}

// ==================== 查询参数 ====================
const dateRange = ref(null)   // 日期范围
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  rescuer: '',
  rescueLocation: '',
  startTime: '',
  endTime: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])     // 表格数据列表
const total = ref(0)          // 数据总数
const loading = ref(false)    // 加载状态

// ==================== 对话框相关 ====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

/** 救助记录表单数据 */
const formData = reactive({
  id: null,
  animalId: '',
  rescuer: '',
  rescueLocation: '',
  rescueTime: '',
  description: '',
  image: '',
  cost: null
})

/** 表单校验规则 */
const formRules = reactive({
  animalId: [{ required: true, message: '请选择动物', trigger: 'change' }],
  rescuer: [{ required: true, message: '请输入救助人', trigger: 'blur' }],
  rescueLocation: [{ required: true, message: '请输入救助地点', trigger: 'blur' }],
  rescueTime: [{ required: true, message: '请选择救助时间', trigger: 'change' }]
})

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
 * 加载救助记录列表数据
 */
async function loadData() {
  loading.value = true
  // 处理日期范围
  if (dateRange.value && dateRange.value.length === 2) {
    queryParams.startTime = dateRange.value[0]
    queryParams.endTime = dateRange.value[1]
  } else {
    queryParams.startTime = ''
    queryParams.endTime = ''
  }
  try {
    const res = await getRescueList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error('获取救助记录列表失败:', err)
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
  queryParams.rescuer = ''
  queryParams.rescueLocation = ''
  dateRange.value = null
  queryParams.startTime = ''
  queryParams.endTime = ''
  queryParams.pageNum = 1
  loadData()
}

/** 新增记录 */
function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑记录 */
async function handleEdit(row) {
  isEdit.value = true
  try {
    const res = await getRescueById(row.id)
    const data = res.data || row
    Object.assign(formData, {
      id: data.id,
      animalId: data.animalId || '',
      rescuer: data.rescuer || '',
      rescueLocation: data.rescueLocation || '',
      rescueTime: data.rescueTime || '',
      description: data.description || '',
      image: data.image || '',
      cost: data.cost ?? null
    })
    dialogVisible.value = true
  } catch (err) {
    ElMessage.error('获取救助记录详情失败')
  }
}

/** 删除记录 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该救助记录吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteRescue(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/** 提交表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateRescue({ ...formData })
        ElMessage.success('编辑成功')
      } else {
        await addRescue({ ...formData })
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
    animalId: '',
    rescuer: '',
    rescueLocation: '',
    rescueTime: '',
    description: '',
    image: '',
    cost: null
  })
  formRef.value?.resetFields()
}

// ==================== 页面初始化 ====================
onMounted(() => {
  loadData()
  loadAnimalOptions()
})
</script>

<style scoped>
/* 救助记录管理页面样式 */
.rescue-manage {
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
.rescue-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}

.rescue-manage :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2196F3;
}
</style>
