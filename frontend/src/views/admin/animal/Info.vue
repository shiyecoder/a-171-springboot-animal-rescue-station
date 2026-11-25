<template>
  <!-- 动物信息管理页面 -->
  <div class="page-container">
    <el-card shadow="never">
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="名称">
          <el-input v-model="queryParams.name" placeholder="请输入动物名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.categoryId" placeholder="全部" clearable style="width: 180px">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="待救助" :value="1" />
            <el-option label="救助中" :value="2" />
            <el-option label="待领养" :value="3" />
            <el-option label="已领养" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" plain @click="handleAdd">新增</el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table :data="tableData" stripe border v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <el-table-column label="照片">
          <template #default="{ row }">
            <el-image :src="row.image" style="width: 50px; height: 50px" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column label="性别">
          <template #default="{ row }">
            {{ genderMap[row.gender] || '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" />
        <el-table-column prop="weight" label="体重" />
        <el-table-column prop="healthStatus" label="健康状况" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType[row.status]">
              {{ statusMap[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="救助时间">
          <template #default="{ row }">
            {{ formatTime(row.rescueTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[5, 10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑动物信息' : '新增动物信息'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入动物名称" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 180px">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="formData.gender">
            <el-radio :value="0">未知</el-radio>
            <el-radio :value="1">公</el-radio>
            <el-radio :value="2">母</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input v-model="formData.age" placeholder="请输入年龄" />
        </el-form-item>
        <el-form-item label="体重" prop="weight">
          <el-input-number v-model="formData.weight" :min="0" :precision="2" controls-position="right" />
        </el-form-item>
        <el-form-item label="健康状况" prop="healthStatus">
          <el-input v-model="formData.healthStatus" placeholder="请输入健康状况" />
        </el-form-item>
        <el-form-item label="性格描述" prop="characterDesc">
          <el-input v-model="formData.characterDesc" type="textarea" placeholder="请输入性格描述" :rows="3" />
        </el-form-item>
        <el-form-item label="救助故事" prop="rescueStory">
          <el-input v-model="formData.rescueStory" type="textarea" placeholder="请输入救助故事" :rows="3" />
        </el-form-item>
        <el-form-item label="封面图" prop="image">
          <ImageUpload v-model="formData.image" />
        </el-form-item>
        <el-form-item label="视频" prop="video">
          <VideoUpload v-model="formData.video" />
        </el-form-item>
        <el-form-item label="救助时间" prop="rescueTime">
          <el-date-picker v-model="formData.rescueTime" type="datetime" placeholder="请选择救助时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 180px">
            <el-option label="待救助" :value="1" />
            <el-option label="救助中" :value="2" />
            <el-option label="待领养" :value="3" />
            <el-option label="已领养" :value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 动物信息管理页面
 * 提供动物信息的增删改查功能，支持按分类和状态筛选
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAnimalPage, saveAnimal, deleteAnimal, getAllCategories } from '../../../api/index.js'
import { formatTime } from '../../../utils/time'
import ImageUpload from '../../../components/ImageUpload.vue'
import VideoUpload from '../../../components/VideoUpload.vue'

/* 性别映射 */
const genderMap = { 0: '未知', 1: '公', 2: '母' }

/* 状态映射 */
const statusMap = { 1: '待救助', 2: '救助中', 3: '待领养', 4: '已领养' }
const statusTagType = { 1: 'info', 2: 'warning', 3: '', 4: 'success' }

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  categoryId: undefined,
  status: undefined
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

/* 分类列表 */
const categoryList = ref([])

/* 对话框状态 */
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: undefined,
  name: '',
  categoryId: undefined,
  gender: 0,
  age: '',
  weight: undefined,
  healthStatus: '',
  characterDesc: '',
  rescueStory: '',
  image: '',
  video: '',
  rescueTime: '',
  status: 1
})

/* 表单校验规则 */
const formRules = {
  name: [{ required: true, message: '请输入动物名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

/** 加载动物列表数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getAnimalPage(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

/** 加载分类列表 */
const loadCategories = async () => {
  const res = await getAllCategories()
  if (res.code === 200) {
    categoryList.value = res.data || []
  }
}

/** 搜索 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件 */
const handleReset = () => {
  queryParams.name = ''
  queryParams.categoryId = undefined
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  formData.id = undefined
  formData.name = ''
  formData.categoryId = undefined
  formData.gender = 0
  formData.age = ''
  formData.weight = undefined
  formData.healthStatus = ''
  formData.characterDesc = ''
  formData.rescueStory = ''
  formData.image = ''
  formData.video = ''
  formData.rescueTime = ''
  formData.status = 1
}

/** 新增动物 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑动物信息 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    name: row.name,
    categoryId: row.categoryId,
    gender: row.gender,
    age: row.age,
    weight: row.weight,
    healthStatus: row.healthStatus,
    characterDesc: row.characterDesc,
    rescueStory: row.rescueStory,
    image: row.image,
    video: row.video,
    rescueTime: row.rescueTime,
    status: row.status
  })
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  const res = await saveAnimal({ ...formData })
  if (res.code === 200) {
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } else {
    ElMessage.error(res.message || '操作失败')
  }
}

/** 删除动物信息 */
const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定要删除该动物信息吗？', '提示', { type: 'warning' })
  const res = await deleteAnimal(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style scoped>
.page-container {
  padding: 16px;
}
.search-form {
  margin-bottom: 16px;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
