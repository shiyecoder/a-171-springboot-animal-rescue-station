<template>
  <!-- 捐赠记录管理页面 -->
  <div class="page-container">
    <el-card shadow="never">
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="捐赠人">
          <el-input v-model="queryParams.donorName" placeholder="请输入捐赠人姓名" clearable @keyup.enter="handleSearch" />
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
        <el-table-column prop="donorName" label="捐赠人" />
        <el-table-column label="捐赠金额">
          <template #default="{ row }">
            ¥{{ row.amount }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="捐赠说明" />
        <el-table-column label="捐赠时间">
          <template #default="{ row }">
            {{ formatTime(row.donationTime) }}
          </template>
        </el-table-column>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑捐赠记录' : '新增捐赠记录'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="捐赠人" prop="donorName">
          <el-input v-model="formData.donorName" placeholder="请输入捐赠人姓名" />
        </el-form-item>
        <el-form-item label="捐赠金额" prop="amount">
          <el-input-number v-model="formData.amount" :min="0" :precision="2" placeholder="请输入捐赠金额" />
        </el-form-item>
        <el-form-item label="捐赠说明" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入捐赠说明" />
        </el-form-item>
        <el-form-item label="捐赠时间" prop="donationTime">
          <el-date-picker v-model="formData.donationTime" type="datetime" placeholder="请选择捐赠时间" value-format="YYYY-MM-DD HH:mm:ss" />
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
 * 捐赠记录管理页面
 * 提供捐赠记录的增删改查功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDonationPage, saveDonation, deleteDonation } from '../../../api/index.js'
import { formatTime } from '../../../utils/time'

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  donorName: ''
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

/* 对话框状态 */
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: undefined,
  donorName: '',
  amount: 0,
  description: '',
  donationTime: ''
})

/* 表单校验规则 */
const formRules = {
  donorName: [{ required: true, message: '请输入捐赠人姓名', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入捐赠金额', trigger: 'blur' }],
  donationTime: [{ required: true, message: '请选择捐赠时间', trigger: 'change' }]
}

/** 加载捐赠记录列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getDonationPage(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

/** 搜索 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件 */
const handleReset = () => {
  queryParams.donorName = ''
  queryParams.pageNum = 1
  loadData()
}

/** 重置表单数据 */
const resetForm = () => {
  formData.id = undefined
  formData.donorName = ''
  formData.amount = 0
  formData.description = ''
  formData.donationTime = ''
}

/** 新增捐赠记录 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑捐赠记录 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    donorName: row.donorName,
    amount: row.amount,
    description: row.description,
    donationTime: row.donationTime
  })
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  const res = await saveDonation({ ...formData })
  if (res.code === 200) {
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } else {
    ElMessage.error(res.message || '操作失败')
  }
}

/** 删除捐赠记录 */
const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定要删除该捐赠记录吗？', '提示', { type: 'warning' })
  const res = await deleteDonation(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

onMounted(() => {
  loadData()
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
