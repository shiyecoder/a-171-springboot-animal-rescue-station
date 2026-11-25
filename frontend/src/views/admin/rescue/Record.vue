<template>
  <!-- 救助记录管理页面 -->
  <div class="page-container">
    <el-card shadow="never">
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="救助人">
          <el-input v-model="queryParams.rescuer" placeholder="请输入救助人" clearable @keyup.enter="handleSearch" />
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
        <el-table-column prop="animalName" label="动物名称" />
        <el-table-column prop="rescuer" label="救助人" />
        <el-table-column label="救助时间">
          <template #default="{ row }">
            {{ formatTime(row.rescueTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="rescueLocation" label="救助地点" />
        <el-table-column prop="animalCondition" label="动物情况" />
        <el-table-column prop="treatment" label="处理方式" />
        <el-table-column label="创建时间">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑救助记录' : '新增救助记录'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="动物" prop="animalId">
          <el-select v-model="formData.animalId" placeholder="请选择动物" filterable style="width: 180px">
            <el-option v-for="item in animalList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="救助人" prop="rescuer">
          <el-input v-model="formData.rescuer" placeholder="请输入救助人" />
        </el-form-item>
        <el-form-item label="救助时间" prop="rescueTime">
          <el-date-picker v-model="formData.rescueTime" type="datetime" placeholder="请选择救助时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="救助地点" prop="rescueLocation">
          <el-input v-model="formData.rescueLocation" placeholder="请输入救助地点" />
        </el-form-item>
        <el-form-item label="动物情况" prop="animalCondition">
          <el-input v-model="formData.animalCondition" type="textarea" placeholder="请描述动物情况" :rows="3" />
        </el-form-item>
        <el-form-item label="处理方式" prop="treatment">
          <el-input v-model="formData.treatment" type="textarea" placeholder="请输入处理方式" :rows="3" />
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
 * 救助记录管理页面
 * 提供救助记录的增删改查功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRescuePage, saveRescue, deleteRescue, getAnimalPage } from '../../../api/index.js'
import { formatTime } from '../../../utils/time'

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  rescuer: ''
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

/* 动物列表（用于下拉选择） */
const animalList = ref([])

/* 对话框状态 */
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: undefined,
  animalId: undefined,
  rescuer: '',
  rescueTime: '',
  rescueLocation: '',
  animalCondition: '',
  treatment: ''
})

/* 表单校验规则 */
const formRules = {
  animalId: [{ required: true, message: '请选择动物', trigger: 'change' }],
  rescuer: [{ required: true, message: '请输入救助人', trigger: 'blur' }]
}

/** 加载救助记录列表数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getRescuePage(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

/** 加载动物列表（用于下拉选择） */
const loadAnimals = async () => {
  const res = await getAnimalPage({ pageNum: 1, pageSize: 1000 })
  if (res.code === 200) {
    animalList.value = res.data.records || []
  }
}

/** 搜索 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件 */
const handleReset = () => {
  queryParams.rescuer = ''
  queryParams.pageNum = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  formData.id = undefined
  formData.animalId = undefined
  formData.rescuer = ''
  formData.rescueTime = ''
  formData.rescueLocation = ''
  formData.animalCondition = ''
  formData.treatment = ''
}

/** 新增救助记录 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑救助记录 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    animalId: row.animalId,
    rescuer: row.rescuer,
    rescueTime: row.rescueTime,
    rescueLocation: row.rescueLocation,
    animalCondition: row.animalCondition,
    treatment: row.treatment
  })
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  const res = await saveRescue({ ...formData })
  if (res.code === 200) {
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } else {
    ElMessage.error(res.message || '操作失败')
  }
}

/** 删除救助记录 */
const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定要删除该救助记录吗？', '提示', { type: 'warning' })
  const res = await deleteRescue(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

onMounted(() => {
  loadData()
  loadAnimals()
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
