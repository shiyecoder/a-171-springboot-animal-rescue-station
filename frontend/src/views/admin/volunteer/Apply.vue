<template>
  <!-- 志愿者申请管理页面 -->
  <div class="page-container">
    <el-card shadow="never">
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="审核状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table :data="tableData" stripe border v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="username" label="申请人" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column prop="specialty" label="特长" />
        <el-table-column prop="serviceTime" label="可服务时间" />
        <el-table-column prop="reason" label="申请原因" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditOpinion" label="审核意见" />
        <el-table-column label="申请时间">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" link @click="handleAudit(row)">审核</el-button>
            <el-button type="info" link @click="handleView(row)">查看</el-button>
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

    <!-- 审核对话框 -->
    <el-dialog v-model="auditDialogVisible" title="审核志愿者申请" width="550px" destroy-on-close>
      <el-form ref="auditFormRef" :model="auditFormData" :rules="auditFormRules" label-width="100px">
        <el-form-item label="申请人">
          <el-input :model-value="currentRow.username" disabled />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input :model-value="currentRow.realName" disabled />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input :model-value="currentRow.phone" disabled />
        </el-form-item>
        <el-form-item label="特长">
          <el-input :model-value="currentRow.specialty" disabled />
        </el-form-item>
        <el-form-item label="可服务时间">
          <el-input :model-value="currentRow.serviceTime" disabled />
        </el-form-item>
        <el-form-item label="申请原因">
          <el-input :model-value="currentRow.reason" type="textarea" :rows="2" disabled />
        </el-form-item>
        <el-form-item label="审核结果" prop="status">
          <el-radio-group v-model="auditFormData.status">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="2">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见" prop="auditOpinion">
          <el-input v-model="auditFormData.auditOpinion" type="textarea" :rows="3" placeholder="请输入审核意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAuditSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="志愿者申请详情" width="550px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="申请人">{{ currentRow.username }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ currentRow.realName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentRow.phone }}</el-descriptions-item>
        <el-descriptions-item label="特长">{{ currentRow.specialty }}</el-descriptions-item>
        <el-descriptions-item label="可服务时间">{{ currentRow.serviceTime }}</el-descriptions-item>
        <el-descriptions-item label="申请原因">{{ currentRow.reason }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(currentRow.status)">
            {{ statusText(currentRow.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核意见">{{ currentRow.auditOpinion || '暂无' }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatTime(currentRow.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 志愿者申请管理页面
 * 提供志愿者申请的审核和查看功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getVolunteerPage, auditVolunteer } from '../../../api/index.js'
import { formatTime } from '../../../utils/time'

/* 状态映射 */
const statusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[status] || '未知'
}
const statusTagType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: undefined
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

/* 当前操作行数据 */
const currentRow = ref({})

/* 审核对话框状态 */
const auditDialogVisible = ref(false)
const auditFormRef = ref(null)
const auditFormData = reactive({
  id: undefined,
  status: undefined,
  auditOpinion: ''
})

/* 审核表单校验规则 */
const auditFormRules = {
  status: [{ required: true, message: '请选择审核结果', trigger: 'change' }]
}

/* 查看详情对话框状态 */
const viewDialogVisible = ref(false)

/** 加载志愿者申请列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getVolunteerPage(queryParams)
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
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

/** 打开审核对话框 */
const handleAudit = (row) => {
  currentRow.value = row
  auditFormData.id = row.id
  auditFormData.status = undefined
  auditFormData.auditOpinion = ''
  auditDialogVisible.value = true
}

/** 提交审核 */
const handleAuditSubmit = async () => {
  if (!auditFormRef.value) return
  await auditFormRef.value.validate()
  const res = await auditVolunteer({ ...auditFormData })
  if (res.code === 200) {
    ElMessage.success('审核成功')
    auditDialogVisible.value = false
    loadData()
  } else {
    ElMessage.error(res.message || '审核失败')
  }
}

/** 查看详情 */
const handleView = (row) => {
  currentRow.value = row
  viewDialogVisible.value = true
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
