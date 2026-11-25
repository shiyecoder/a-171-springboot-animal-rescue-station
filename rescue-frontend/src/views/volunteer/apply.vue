<template>
  <!-- 志愿者申请管理页面 -->
  <div class="volunteer-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <!-- 姓名搜索 -->
        <el-form-item label="姓名">
          <el-input v-model="queryParams.realName" placeholder="请输入姓名" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 状态筛选 -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.auditStatus" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="待审核" :value="0" />
            <el-option label="通过" :value="1" />
            <el-option label="拒绝" :value="2" />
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
      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" align="center" />
        <!-- 姓名列 -->
        <el-table-column prop="realName" label="姓名" min-width="90" />
        <!-- 手机号列 -->
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <!-- 可用时间列 -->
        <el-table-column prop="availableTime" label="可用时间" min-width="160" />
        <!-- 特长列 -->
        <el-table-column prop="skill" label="特长" min-width="120" />
        <!-- 申请理由列 -->
        <el-table-column prop="motivation" label="申请理由" min-width="180" show-overflow-tooltip />
        <!-- 状态列 -->
        <el-table-column label="状态" min-width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else-if="row.auditStatus === 2" type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <!-- 申请时间列 -->
        <el-table-column label="申请时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.auditStatus === 0" type="primary" link @click="handleAudit(row)">审核</el-button>
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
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

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="申请详情"
      width="550px"
      :close-on-click-modal="true"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="姓名">{{ detailData.realName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detailData.phone }}</el-descriptions-item>
        <el-descriptions-item label="可用时间" :span="2">{{ detailData.availableTime }}</el-descriptions-item>
        <el-descriptions-item label="特长" :span="2">{{ detailData.skill }}</el-descriptions-item>
        <el-descriptions-item label="申请理由" :span="2">{{ detailData.motivation }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="detailData.auditStatus === 0" type="warning">待审核</el-tag>
          <el-tag v-else-if="detailData.auditStatus === 1" type="success">已通过</el-tag>
          <el-tag v-else-if="detailData.auditStatus === 2" type="danger">已拒绝</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.auditRemark" label="审核备注" :span="2">{{ detailData.auditRemark }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog
      v-model="auditDialogVisible"
      title="审核志愿者申请"
      width="550px"
      :close-on-click-modal="false"
      @closed="resetAuditForm"
    >
      <!-- 申请人摘要 -->
      <div class="audit-summary">
        <p><strong>申请人：</strong>{{ currentApply.realName }}</p>
        <p><strong>特长：</strong>{{ currentApply.skill }}</p>
        <p><strong>申请理由：</strong>{{ currentApply.motivation }}</p>
      </div>
      <el-form ref="auditFormRef" :model="auditForm" :rules="auditRules" label-width="100px" style="margin-top: 16px">
        <!-- 审核结果 -->
        <el-form-item label="审核结果" prop="auditStatus">
          <el-radio-group v-model="auditForm.auditStatus">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 审核备注 -->
        <el-form-item label="审核备注" prop="auditRemark">
          <el-input v-model="auditForm.auditRemark" type="textarea" :rows="4" placeholder="请输入审核备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitAudit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getVolunteerList, getVolunteerById, auditVolunteer, deleteVolunteer } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat'

// ==================== 查询参数 ====================
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  realName: '',
  auditStatus: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/** 加载志愿者申请列表数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getVolunteerList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error('获取志愿者申请列表失败')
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
  queryParams.realName = ''
  queryParams.auditStatus = ''
  queryParams.pageNum = 1
  loadData()
}

// ==================== 详情 ====================
const detailDialogVisible = ref(false)
const detailData = reactive({
  realName: '',
  phone: '',
  availableTime: '',
  skill: '',
  motivation: '',
  auditStatus: null,
  createTime: '',
  auditRemark: ''
})

/** 查看详情 */
async function handleDetail(row) {
  try {
    const res = await getVolunteerById(row.id)
    const data = res.data || row
    Object.assign(detailData, {
      realName: data.realName || '',
      phone: data.phone || '',
      availableTime: data.availableTime || '',
      skill: data.skill || '',
      motivation: data.motivation || '',
      auditStatus: data.auditStatus,
      createTime: data.createTime || '',
      auditRemark: data.auditRemark || ''
    })
    detailDialogVisible.value = true
  } catch (err) {
    ElMessage.error('获取申请详情失败')
  }
}

// ==================== 审核 ====================
const auditDialogVisible = ref(false)
const auditFormRef = ref(null)
const currentApply = reactive({
  id: null,
  realName: '',
  skill: '',
  motivation: ''
})
const auditForm = reactive({
  auditStatus: 1,
  auditRemark: ''
})
const auditRules = {
  auditStatus: [{ required: true, message: '请选择审核结果', trigger: 'change' }]
}

/** 打开审核对话框 */
function handleAudit(row) {
  Object.assign(currentApply, {
    id: row.id,
    realName: row.realName,
    skill: row.skill,
    motivation: row.motivation
  })
  auditDialogVisible.value = true
}

/** 提交审核 */
async function handleSubmitAudit() {
  if (!auditFormRef.value) return
  await auditFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await auditVolunteer({
        id: currentApply.id,
        auditStatus: auditForm.auditStatus,
        auditRemark: auditForm.auditRemark
      })
      ElMessage.success('审核成功')
      auditDialogVisible.value = false
      loadData()
    } catch (err) {
      ElMessage.error('审核失败')
    }
  })
}

/** 重置审核表单 */
function resetAuditForm() {
  auditForm.auditStatus = 1
  auditForm.auditRemark = ''
  auditFormRef.value?.resetFields()
}

// ==================== 删除 ====================
/** 删除志愿者申请 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该志愿者申请记录吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteVolunteer(row.id)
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
/* 志愿者申请管理页面样式 */
.volunteer-manage {
  padding: 20px;
}

/* 搜索卡片 */
.search-card {
  margin-bottom: 16px;
}
.search-card :deep(.el-card__body) {
  padding-bottom: 2px;
}

/* 分页容器 */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* 审核摘要信息 */
.audit-summary {
  background-color: #f5f7fa;
  padding: 12px 16px;
  border-radius: 4px;
  line-height: 1.8;
}

/* 主色调覆盖 */
.volunteer-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}

.volunteer-manage :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2196F3;
}
</style>
