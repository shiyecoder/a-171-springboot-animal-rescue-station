<template>
  <!-- 捐赠记录管理页面 -->
  <div class="donation-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <!-- 捐赠人搜索 -->
        <el-form-item label="捐赠人">
          <el-input v-model="queryParams.donorName" placeholder="请输入捐赠人" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 捐赠类型筛选 -->
        <el-form-item label="捐赠类型">
          <el-select v-model="queryParams.donationType" placeholder="请选择捐赠类型" clearable style="width: 200px">
            <el-option label="资金" :value="0" />
            <el-option label="物资" :value="1" />
          </el-select>
        </el-form-item>
        <!-- 状态筛选 -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="待确认" :value="0" />
            <el-option label="已确认" :value="1" />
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
        <el-button type="primary" @click="handleAdd">新增捐赠</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" align="center" />
        <!-- 捐赠人列 -->
        <el-table-column prop="donorName" label="捐赠人" min-width="100" />
        <!-- 捐赠类型列 -->
        <el-table-column label="捐赠类型" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.donationType === 0" type="primary">资金</el-tag>
            <el-tag v-else-if="row.donationType === 1" type="success">物资</el-tag>
          </template>
        </el-table-column>
        <!-- 捐赠金额/数量列 -->
        <el-table-column prop="amount" label="捐赠金额/数量" min-width="120" align="center" />
        <!-- 捐赠物品描述列 -->
        <el-table-column prop="goodsDesc" label="捐赠物品描述" min-width="160" show-overflow-tooltip />
        <!-- 状态列 -->
        <el-table-column label="状态" min-width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">待确认</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已确认</el-tag>
          </template>
        </el-table-column>
        <!-- 捐赠时间列 -->
        <el-table-column label="捐赠时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="130" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" link @click="handleConfirm(row)">确认</el-button>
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

    <!-- 新增捐赠对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="新增捐赠"
      width="550px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
        <!-- 捐赠人姓名 -->
        <el-form-item label="捐赠人姓名" prop="donorName">
          <el-input v-model="formData.donorName" placeholder="请输入捐赠人姓名" />
        </el-form-item>
        <!-- 捐赠类型 -->
        <el-form-item label="捐赠类型" prop="donationType">
          <el-radio-group v-model="formData.donationType">
            <el-radio :value="0">资金</el-radio>
            <el-radio :value="1">物资</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 捐赠金额（资金类型时显示） -->
        <el-form-item v-if="formData.donationType === 0" label="捐赠金额" prop="amount">
          <el-input-number v-model="formData.amount" :min="0" :precision="2" :step="100" placeholder="请输入金额" />
        </el-form-item>
        <!-- 物品描述（物资类型时显示） -->
        <el-form-item v-if="formData.donationType === 1" label="物品描述" prop="goodsDesc">
          <el-input v-model="formData.goodsDesc" type="textarea" :rows="3" placeholder="请输入捐赠物品描述" />
        </el-form-item>
        <!-- 备注 -->
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDonationList, addDonation, confirmDonation, deleteDonation } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat'

// ==================== 查询参数 ====================
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  donorName: '',
  donationType: '',
  status: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/** 加载捐赠列表数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getDonationList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error('获取捐赠列表失败')
  } finally {
    loading.value = false
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件 */
function handleReset() {
  queryParams.donorName = ''
  queryParams.donationType = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadData()
}

// ==================== 新增捐赠 ====================
const dialogVisible = ref(false)
const formRef = ref(null)
const formData = reactive({
  donorName: '',
  donationType: 0,
  amount: 0,
  goodsDesc: '',
  remark: ''
})
const formRules = {
  donorName: [{ required: true, message: '请输入捐赠人姓名', trigger: 'blur' }],
  donationType: [{ required: true, message: '请选择捐赠类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入捐赠金额', trigger: 'blur' }],
  goodsDesc: [{ required: true, message: '请输入物品描述', trigger: 'blur' }]
}

/** 打开新增对话框 */
function handleAdd() {
  dialogVisible.value = true
}

/** 提交新增捐赠 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await addDonation({ ...formData })
      ElMessage.success('新增成功')
      dialogVisible.value = false
      loadData()
    } catch (err) {
      ElMessage.error('新增失败')
    }
  })
}

/** 重置表单数据 */
function resetForm() {
  Object.assign(formData, {
    donorName: '',
    donationType: 0,
    amount: 0,
    goodsDesc: '',
    remark: ''
  })
  formRef.value?.resetFields()
}

// ==================== 确认捐赠 ====================
/** 确认捐赠 */
function handleConfirm(row) {
  ElMessageBox.confirm('确认该捐赠记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await confirmDonation(row.id)
      ElMessage.success('确认成功')
      loadData()
    } catch (err) {
      ElMessage.error('确认失败')
    }
  }).catch(() => {})
}

// ==================== 删除 ====================
/** 删除捐赠记录 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该捐赠记录吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteDonation(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// ==================== 页面初始化 ====================
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 捐赠记录管理页面样式 */
.donation-manage {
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
.donation-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}

.donation-manage :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2196F3;
}
</style>
