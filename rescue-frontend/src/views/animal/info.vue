<template>
  <!-- 动物信息管理页面 -->
  <div class="animal-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline class="search-form">
        <el-form-item label="动物名称">
          <el-input v-model="queryParams.animalName" placeholder="请输入名称" clearable style="width: 130px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.categoryId" placeholder="选择分类" clearable style="width: 120px">
            <el-option v-for="item in categoryOptions" :key="item.id" :label="item.categoryName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="queryParams.gender" placeholder="选择性别" clearable style="width: 100px">
            <el-option label="公" :value="1" />
            <el-option label="母" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="健康状况">
          <el-select v-model="queryParams.healthStatus" placeholder="选择状况" clearable style="width: 120px">
            <el-option label="待检查" :value="0" />
            <el-option label="健康" :value="1" />
            <el-option label="治疗中" :value="2" />
            <el-option label="已康复" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="领养状态">
          <el-select v-model="queryParams.adoptStatus" placeholder="选择状态" clearable style="width: 120px">
            <el-option label="待领养" :value="0" />
            <el-option label="已领养" :value="1" />
            <el-option label="不可领养" :value="2" />
          </el-select>
        </el-form-item>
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
        <el-button type="primary" @click="handleAdd">新增动物</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" align="center" />
        <!-- 图片列 -->
        <el-table-column label="图片" min-width="80" align="center">
          <template #default="{ row }">
            <el-image v-if="row.image" :src="getImageUrl(row.image)" style="width: 60px; height: 60px" fit="cover" :preview-src-list="[getImageUrl(row.image)]" preview-teleported />
            <span v-else>暂无</span>
          </template>
        </el-table-column>
        <el-table-column prop="animalName" label="名称" min-width="100" />
        <el-table-column prop="categoryName" label="分类" min-width="90" />
        <el-table-column prop="breed" label="品种" min-width="100" />
        <!-- 性别列 -->
        <el-table-column label="性别" min-width="70" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.gender === 1" type="primary">公</el-tag>
            <el-tag v-else-if="row.gender === 2" color="#f48fb1" style="color: #fff; border-color: #f48fb1">母</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" min-width="70" align="center" />
        <!-- 体重列 -->
        <el-table-column label="体重(kg)" min-width="90" align="center">
          <template #default="{ row }">
            {{ row.weight ? row.weight + ' kg' : '-' }}
          </template>
        </el-table-column>
        <!-- 健康状况列 -->
        <el-table-column label="健康状况" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="healthTagType(row.healthStatus)">{{ healthLabel(row.healthStatus) }}</el-tag>
          </template>
        </el-table-column>
        <!-- 领养状态列 -->
        <el-table-column label="领养状态" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.adoptStatus === 0" type="success">待领养</el-tag>
            <el-tag v-else-if="row.adoptStatus === 1" type="info">已领养</el-tag>
            <el-tag v-else-if="row.adoptStatus === 2" type="danger">不可领养</el-tag>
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

    <!-- 新增/编辑动物对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑动物' : '新增动物'"
      width="750px"
      :close-on-click-modal="false"
      @closed="resetForm"
      class="animal-dialog"
    >
      <div class="dialog-form-body">
        <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="动物名称" prop="animalName">
                <el-input v-model="formData.animalName" placeholder="请输入动物名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="分类" prop="categoryId">
                <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 100%">
                  <el-option v-for="item in categoryOptions" :key="item.id" :label="item.categoryName" :value="item.id" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="品种" prop="breed">
                <el-input v-model="formData.breed" placeholder="请输入品种" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="颜色" prop="color">
                <el-input v-model="formData.color" placeholder="请输入颜色" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="性别" prop="gender">
                <el-radio-group v-model="formData.gender">
                  <el-radio :value="1">公</el-radio>
                  <el-radio :value="2">母</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="是否绝育" prop="isSterilized">
                <el-radio-group v-model="formData.isSterilized">
                  <el-radio :value="1">是</el-radio>
                  <el-radio :value="0">否</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="年龄" prop="age">
                <el-input-number v-model="formData.age" :min="0" :max="100" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="体重(kg)" prop="weight">
                <el-input-number v-model="formData.weight" :min="0" :max="500" :step="0.1" :precision="1" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="健康状况" prop="healthStatus">
                <el-select v-model="formData.healthStatus" placeholder="请选择健康状况" style="width: 100%">
                  <el-option label="待检查" :value="0" />
                  <el-option label="健康" :value="1" />
                  <el-option label="治疗中" :value="2" />
                  <el-option label="已康复" :value="3" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="领养状态" prop="adoptStatus">
                <el-select v-model="formData.adoptStatus" placeholder="请选择领养状态" style="width: 100%">
                  <el-option label="待领养" :value="0" />
                  <el-option label="已领养" :value="1" />
                  <el-option label="不可领养" :value="2" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="主图" prop="image">
            <ImageUpload v-model="formData.image" />
          </el-form-item>
          <el-form-item label="描述" prop="description">
            <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入动物描述" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 动物信息管理页面
 * 功能：动物信息的增删改查、分页、图片上传
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAnimalList, getAnimalById, addAnimal, updateAnimal, deleteAnimal, getAllCategories } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat.js'
import ImageUpload from '@/components/ImageUpload.vue'

// ==================== 分类选项 ====================
const categoryOptions = ref([])

/** 加载所有分类（用于下拉框） */
async function loadCategories() {
  try {
    const res = await getAllCategories()
    categoryOptions.value = res.data || []
  } catch (err) {
    console.error('获取分类列表失败:', err)
  }
}

// ==================== 查询参数 ====================
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  animalName: '',
  categoryId: '',
  gender: '',
  healthStatus: '',
  adoptStatus: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])     // 表格数据列表
const total = ref(0)          // 数据总数
const loading = ref(false)    // 加载状态

// ==================== 对话框相关 ====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

/** 动物表单数据 */
const formData = reactive({
  id: null,
  animalName: '',
  categoryId: '',
  breed: '',
  gender: 1,
  age: 0,
  weight: 0,
  color: '',
  healthStatus: 1,
  isSterilized: 0,
  adoptStatus: 0,
  image: '',
  description: ''
})

/** 表单校验规则 */
const formRules = reactive({
  animalName: [{ required: true, message: '请输入动物名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  healthStatus: [{ required: true, message: '请选择健康状况', trigger: 'change' }],
  adoptStatus: [{ required: true, message: '请选择领养状态', trigger: 'change' }]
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
 * 根据健康状况返回对应的 tag 类型
 */
const healthStatusMap = { 0: '待检查', 1: '健康', 2: '治疗中', 3: '已康复' }

function healthLabel(status) {
  return healthStatusMap[status] ?? '未知'
}

function healthTagType(status) {
  const map = { 0: 'info', 1: 'success', 2: 'danger', 3: 'primary' }
  return map[status] || 'info'
}

/**
 * 加载动物列表数据
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getAnimalList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error('获取动物列表失败:', err)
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
  queryParams.animalName = ''
  queryParams.categoryId = ''
  queryParams.gender = ''
  queryParams.healthStatus = ''
  queryParams.adoptStatus = ''
  queryParams.pageNum = 1
  loadData()
}

/** 新增动物 */
function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑动物 */
async function handleEdit(row) {
  isEdit.value = true
  try {
    const res = await getAnimalById(row.id)
    const data = res.data || row
    Object.assign(formData, {
      id: data.id,
      animalName: data.animalName || '',
      categoryId: data.categoryId || '',
      breed: data.breed || '',
      gender: data.gender ?? 1,
      age: data.age ?? 0,
      weight: data.weight ?? 0,
      color: data.color || '',
      healthStatus: data.healthStatus ?? 1,
      isSterilized: data.isSterilized ?? 0,
      adoptStatus: data.adoptStatus ?? 0,
      image: data.image || '',
      description: data.description || ''
    })
    dialogVisible.value = true
  } catch (err) {
    ElMessage.error('获取动物详情失败')
  }
}

/** 删除动物 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该动物信息吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAnimal(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/** 提交动物表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateAnimal({ ...formData })
        ElMessage.success('编辑成功')
      } else {
        await addAnimal({ ...formData })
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
    animalName: '',
    categoryId: '',
    breed: '',
    gender: 1,
    age: 0,
    weight: 0,
    color: '',
    healthStatus: 1,
    isSterilized: 0,
    adoptStatus: 0,
    image: '',
    description: ''
  })
  formRef.value?.resetFields()
}

// ==================== 页面初始化 ====================
onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style scoped>
/* 动物信息管理页面样式 */
.animal-manage {
  padding: 20px;
}

/* 搜索卡片 */
.search-card {
  margin-bottom: 16px;
}
.search-card :deep(.el-card__body) {
  padding-bottom: 2px;
}
.search-form {
  display: flex;
  flex-wrap: nowrap;
  align-items: flex-start;
}
.search-form :deep(.el-form-item) {
  margin-right: 12px;
  margin-bottom: 10px;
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
.animal-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}

.animal-manage :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2196F3;
}

/* 弹框表单内容区域 */
.dialog-form-body {
  max-height: 60vh;
  overflow-y: auto;
  padding-right: 10px;
}
</style>
