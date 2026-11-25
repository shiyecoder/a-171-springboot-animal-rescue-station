<template>
  <!-- 领养申请管理页面 -->
  <div class="apply-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <!-- 申请人搜索 -->
        <el-form-item label="申请人">
          <el-input v-model="queryParams.realName" placeholder="请输入申请人" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 审核状态筛选 -->
        <el-form-item label="审核状态">
          <el-select v-model="queryParams.auditStatus" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="待审核" :value="0" />
            <el-option label="通过" :value="1" />
            <el-option label="拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <!-- 日期范围筛选 -->
        <el-form-item label="申请时间">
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
      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" align="center" />
        <el-table-column prop="animalName" label="动物名称" min-width="100" />
        <el-table-column prop="realName" label="申请人" min-width="100" />
        <el-table-column prop="phone" label="申请人电话" min-width="120" />
        <el-table-column prop="reason" label="申请理由" min-width="180" show-overflow-tooltip />
        <!-- 申请时间 -->
        <el-table-column label="申请时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 审核状态列 -->
        <el-table-column label="审核状态" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else-if="row.auditStatus === 2" type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <!-- 审核时间 -->
        <el-table-column label="审核时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.auditTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">查看详情</el-button>
            <el-button v-if="row.auditStatus === 0" type="warning" link @click="handleAudit(row)">审核</el-button>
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

    <!-- 查看详情对话框 -->
    <el-dialog v-model="detailVisible" title="申请详情" width="600px" :close-on-click-modal="true">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="动物名称">{{ detailData.animalName }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detailData.realName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.phone }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag v-if="detailData.auditStatus === 0" type="warning">待审核</el-tag>
          <el-tag v-else-if="detailData.auditStatus === 1" type="success">已通过</el-tag>
          <el-tag v-else-if="detailData.auditStatus === 2" type="danger">已拒绝</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ formatTime(detailData.auditTime) }}</el-descriptions-item>
        <el-descriptions-item label="申请理由" :span="2">{{ detailData.reason || '无' }}</el-descriptions-item>
        <el-descriptions-item label="审核备注" :span="2">{{ detailData.auditRemark || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog v-model="auditVisible" title="审核领养申请" width="550px" :close-on-click-modal="false" @closed="resetAuditForm">
      <!-- 申请概要信息 -->
      <el-descriptions :column="2" border style="margin-bottom: 20px">
        <el-descriptions-item label="动物名称">{{ auditData.animalName }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ auditData.realName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ auditData.phone }}</el-descriptions-item>
        <el-descriptions-item label="申请理由" :span="2">{{ auditData.reason || '无' }}</el-descriptions-item>
      </el-descriptions>
      <!-- 审核表单 -->
      <el-form ref="auditFormRef" :model="auditForm" :rules="auditRules" label-width="90px">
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
        <el-button @click="auditVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleAuditSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 领养申请管理页面
 * 功能：领养申请的列表查看、审核操作
 * 注意：领养申请由前台用户提交，后台仅做查看和审核
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdoptionApplyList, getAdoptionApplyById, auditAdoptionApply } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat.js'

// ==================== 查询参数 ====================
const dateRange = ref(null)   // 日期范围
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  realName: '',
  auditStatus: '',
  startTime: '',
  endTime: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])     // 表格数据列表
const total = ref(0)          // 数据总数
const loading = ref(false)    // 加载状态

// ==================== 详情对话框 ====================
const detailVisible = ref(false)
const detailData = reactive({
  animalName: '',
  realName: '',
  phone: '',
  createTime: '',
  auditStatus: null,
  auditTime: '',
  reason: '',
  auditRemark: ''
})

// ==================== 审核对话框 ====================
const auditVisible = ref(false)
const auditFormRef = ref(null)

/** 审核中的申请数据（展示用） */
const auditData = reactive({
  id: null,
  animalName: '',
  realName: '',
  phone: '',
  reason: ''
})

/** 审核表单 */
const auditForm = reactive({
  id: null,
  auditStatus: 1,
  auditRemark: ''
})

/** 审核表单校验规则 */
const auditRules = reactive({
  auditStatus: [{ required: true, message: '请选择审核结果', trigger: 'change' }]
})

/**
 * 加载领养申请列表数据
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
    const res = await getAdoptionApplyList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error('获取领养申请列表失败:', err)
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
  queryParams.realName = ''
  queryParams.auditStatus = ''
  dateRange.value = null
  queryParams.startTime = ''
  queryParams.endTime = ''
  queryParams.pageNum = 1
  loadData()
}

/** 查看详情 */
async function handleDetail(row) {
  try {
    const res = await getAdoptionApplyById(row.id)
    const data = res.data || row
    Object.assign(detailData, {
      animalName: data.animalName || '',
      realName: data.realName || '',
      phone: data.phone || '',
      createTime: data.createTime || '',
      auditStatus: data.auditStatus,
      auditTime: data.auditTime || '',
      reason: data.reason || '',
      auditRemark: data.auditRemark || ''
    })
    detailVisible.value = true
  } catch (err) {
    ElMessage.error('获取申请详情失败')
  }
}

/** 打开审核对话框 */
function handleAudit(row) {
  Object.assign(auditData, {
    id: row.id,
    animalName: row.animalName || '',
    realName: row.realName || '',
    phone: row.phone || '',
    reason: row.reason || ''
  })
  auditForm.id = row.id
  auditForm.auditStatus = 1
  auditForm.auditRemark = ''
  auditVisible.value = true
}

/** 提交审核 */
async function handleAuditSubmit() {
  if (!auditFormRef.value) return
  await auditFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await auditAdoptionApply({
        id: auditForm.id,
        auditStatus: auditForm.auditStatus,
        auditRemark: auditForm.auditRemark
      })
      ElMessage.success('审核成功')
      auditVisible.value = false
      loadData()
    } catch (err) {
      ElMessage.error('审核失败')
    }
  })
}

/** 重置审核表单 */
function resetAuditForm() {
  auditForm.id = null
  auditForm.auditStatus = 1
  auditForm.auditRemark = ''
  auditFormRef.value?.resetFields()
}

// ==================== 页面初始化 ====================
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 领养申请管理页面样式 */
.apply-manage {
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

/* 主色调覆盖 */
.apply-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}

.apply-manage :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2196F3;
}
</style>
