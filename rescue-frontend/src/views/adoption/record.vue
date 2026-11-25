<template>
  <!-- 领养记录管理页面 -->
  <div class="record-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <!-- 领养人搜索 -->
        <el-form-item label="领养人">
          <el-input v-model="queryParams.nickname" placeholder="请输入领养人" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 动物名称搜索 -->
        <el-form-item label="动物名称">
          <el-input v-model="queryParams.animalName" placeholder="请输入动物名称" clearable style="width: 200px" @keyup.enter="handleSearch" />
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
        <el-table-column prop="nickname" label="领养人" min-width="100" />
        <!-- 领养时间 -->
        <el-table-column label="领养时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.adoptTime) }}
          </template>
        </el-table-column>
        <!-- 回访状态列 -->
        <el-table-column label="回访状态" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.followStatus === 0" type="info">未回访</el-tag>
            <el-tag v-else-if="row.followStatus === 1" type="success">已回访</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="followRemark" label="回访内容" min-width="180" show-overflow-tooltip />
        <!-- 回访时间 -->
        <el-table-column label="回访时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.followTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.followStatus === 0" type="primary" link @click="handleFollow(row)">回访</el-button>
            <el-button type="primary" link @click="handleDetail(row)">查看详情</el-button>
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
    <el-dialog v-model="detailVisible" title="领养记录详情" width="600px" :close-on-click-modal="true">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="动物名称">{{ detailData.animalName }}</el-descriptions-item>
        <el-descriptions-item label="领养人">{{ detailData.nickname }}</el-descriptions-item>
        <el-descriptions-item label="领养时间">{{ formatTime(detailData.adoptTime) }}</el-descriptions-item>
        <el-descriptions-item label="回访状态">
          <el-tag v-if="detailData.followStatus === 0" type="info">未回访</el-tag>
          <el-tag v-else-if="detailData.followStatus === 1" type="success">已回访</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="回访时间">{{ formatTime(detailData.followTime) }}</el-descriptions-item>
        <el-descriptions-item label="回访内容" :span="2">{{ detailData.followRemark || '暂无' }}</el-descriptions-item>
        <el-descriptions-item label="回访备注" :span="2">{{ detailData.followRemark || '暂无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 回访对话框 -->
    <el-dialog v-model="followVisible" title="领养回访" width="550px" :close-on-click-modal="false" @closed="resetFollowForm">
      <!-- 记录概要信息 -->
      <el-descriptions :column="2" border style="margin-bottom: 20px">
        <el-descriptions-item label="动物名称">{{ followData.animalName }}</el-descriptions-item>
        <el-descriptions-item label="领养人">{{ followData.nickname }}</el-descriptions-item>
        <el-descriptions-item label="领养时间">{{ formatTime(followData.adoptTime) }}</el-descriptions-item>
      </el-descriptions>
      <!-- 回访表单 -->
      <el-form ref="followFormRef" :model="followForm" :rules="followRules" label-width="90px">
        <!-- 回访内容 -->
        <el-form-item label="回访内容" prop="followRemark">
          <el-input v-model="followForm.followRemark" type="textarea" :rows="4" placeholder="请输入回访内容" />
        </el-form-item>
        <!-- 回访时间 -->
        <el-form-item label="回访时间" prop="followTime">
          <el-date-picker v-model="followForm.followTime" type="datetime" placeholder="请选择回访时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="followVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleFollowSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 领养记录管理页面
 * 功能：领养记录的列表查看、回访操作
 * 注意：领养记录由审核通过后自动生成，后台仅做查看和回访
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdoptionRecordList, getAdoptionRecordById, followAdoptionRecord } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat.js'

// ==================== 查询参数 ====================
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  nickname: '',
  animalName: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])     // 表格数据列表
const total = ref(0)          // 数据总数
const loading = ref(false)    // 加载状态

// ==================== 详情对话框 ====================
const detailVisible = ref(false)
const detailData = reactive({
  animalName: '',
  nickname: '',
  adoptTime: '',
  followStatus: null,
  followTime: '',
  followRemark: ''
})

// ==================== 回访对话框 ====================
const followVisible = ref(false)
const followFormRef = ref(null)

/** 回访中的记录数据（展示用） */
const followData = reactive({
  id: null,
  animalName: '',
  nickname: '',
  adoptTime: ''
})

/** 回访表单 */
const followForm = reactive({
  id: null,
  followRemark: '',
  followTime: ''
})

/** 回访表单校验规则 */
const followRules = reactive({
  followRemark: [{ required: true, message: '请输入回访内容', trigger: 'blur' }],
  followTime: [{ required: true, message: '请选择回访时间', trigger: 'change' }]
})

/**
 * 加载领养记录列表数据
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getAdoptionRecordList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error('获取领养记录列表失败:', err)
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
  queryParams.nickname = ''
  queryParams.animalName = ''
  queryParams.pageNum = 1
  loadData()
}

/** 查看详情 */
async function handleDetail(row) {
  try {
    const res = await getAdoptionRecordById(row.id)
    const data = res.data || row
    Object.assign(detailData, {
      animalName: data.animalName || '',
      nickname: data.nickname || '',
      adoptTime: data.adoptTime || '',
      followStatus: data.followStatus,
      followTime: data.followTime || '',
      followRemark: data.followRemark || ''
    })
    detailVisible.value = true
  } catch (err) {
    ElMessage.error('获取记录详情失败')
  }
}

/** 打开回访对话框 */
function handleFollow(row) {
  Object.assign(followData, {
    id: row.id,
    animalName: row.animalName || '',
    nickname: row.nickname || '',
    adoptTime: row.adoptTime || ''
  })
  followForm.id = row.id
  followForm.followRemark = ''
  followForm.followTime = ''
  followVisible.value = true
}

/** 提交回访 */
async function handleFollowSubmit() {
  if (!followFormRef.value) return
  await followFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await followAdoptionRecord({
        id: followForm.id,
        followRemark: followForm.followRemark,
        followTime: followForm.followTime
      })
      ElMessage.success('回访提交成功')
      followVisible.value = false
      loadData()
    } catch (err) {
      ElMessage.error('回访提交失败')
    }
  })
}

/** 重置回访表单 */
function resetFollowForm() {
  followForm.id = null
  followForm.followRemark = ''
  followForm.followTime = ''
  followFormRef.value?.resetFields()
}

// ==================== 页面初始化 ====================
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 领养记录管理页面样式 */
.record-manage {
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
.record-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}

.record-manage :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2196F3;
}
</style>
