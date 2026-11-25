<template>
  <!-- 用户反馈管理页面 -->
  <div class="feedback-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <!-- 反馈标题搜索 -->
        <el-form-item label="反馈标题">
          <el-input v-model="queryParams.title" placeholder="请输入反馈标题" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 状态筛选 -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="待回复" :value="0" />
            <el-option label="已回复" :value="1" />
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
        <!-- 反馈标题列 -->
        <el-table-column prop="title" label="反馈标题" min-width="100" show-overflow-tooltip />
        <!-- 反馈内容列 -->
        <el-table-column prop="content" label="反馈内容" min-width="200" show-overflow-tooltip />
        <!-- 反馈人列 -->
        <el-table-column prop="nickname" label="反馈人" min-width="100" />
        <!-- 状态列 -->
        <el-table-column label="状态" min-width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">待回复</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已回复</el-tag>
          </template>
        </el-table-column>
        <!-- 反馈时间列 -->
        <el-table-column label="反馈时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 回复内容列 -->
        <el-table-column prop="reply" label="回复内容" min-width="200" show-overflow-tooltip />
        <!-- 回复时间列 -->
        <el-table-column label="回复时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.replyTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="130" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" link @click="handleReply(row)">回复</el-button>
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

    <!-- 回复反馈对话框 -->
    <el-dialog
      v-model="replyDialogVisible"
      title="回复反馈"
      width="550px"
      :close-on-click-modal="false"
      @closed="resetReplyForm"
    >
      <!-- 反馈摘要 -->
      <div class="feedback-summary">
        <p><strong>反馈标题：</strong>{{ currentFeedback.title }}</p>
        <p><strong>反馈人：</strong>{{ currentFeedback.nickname }}</p>
        <p><strong>反馈内容：</strong>{{ currentFeedback.content }}</p>
      </div>
      <el-form ref="replyFormRef" :model="replyForm" :rules="replyRules" label-width="100px" style="margin-top: 16px">
        <!-- 回复内容 -->
        <el-form-item label="回复内容" prop="reply">
          <el-input v-model="replyForm.reply" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitReply">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFeedbackList, replyFeedback, deleteFeedback } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat'

// ==================== 查询参数 ====================
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  status: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/** 加载反馈列表数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getFeedbackList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error('获取反馈列表失败')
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
  queryParams.title = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadData()
}

// ==================== 回复相关 ====================
const replyDialogVisible = ref(false)
const replyFormRef = ref(null)
const currentFeedback = reactive({
  id: null,
  title: '',
  nickname: '',
  content: ''
})
const replyForm = reactive({
  reply: ''
})
const replyRules = {
  reply: [{ required: true, message: '请输入回复内容', trigger: 'blur' }]
}

/** 打开回复对话框 */
function handleReply(row) {
  Object.assign(currentFeedback, {
    id: row.id,
    title: row.title,
    nickname: row.nickname,
    content: row.content
  })
  replyDialogVisible.value = true
}

/** 提交回复 */
async function handleSubmitReply() {
  if (!replyFormRef.value) return
  await replyFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await replyFeedback({ id: currentFeedback.id, reply: replyForm.reply })
      ElMessage.success('回复成功')
      replyDialogVisible.value = false
      loadData()
    } catch (err) {
      ElMessage.error('回复失败')
    }
  })
}

/** 重置回复表单 */
function resetReplyForm() {
  replyForm.reply = ''
  replyFormRef.value?.resetFields()
}

// ==================== 删除 ====================
/** 删除反馈 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该反馈记录吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteFeedback(row.id)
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
/* 用户反馈管理页面样式 */
.feedback-manage {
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

/* 反馈摘要信息 */
.feedback-summary {
  background-color: #f5f7fa;
  padding: 12px 16px;
  border-radius: 4px;
  line-height: 1.8;
}

/* 主色调覆盖 */
.feedback-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}

.feedback-manage :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2196F3;
}
</style>
