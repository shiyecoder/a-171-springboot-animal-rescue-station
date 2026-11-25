<template>
  <!-- 用户反馈管理页面 -->
  <div class="page-container">
    <el-card shadow="never">
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="未回复" :value="0" />
            <el-option label="已回复" :value="1" />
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
        <el-table-column prop="username" label="用户" />
        <el-table-column prop="title" label="反馈标题" />
        <el-table-column prop="content" label="反馈内容" show-overflow-tooltip />
        <el-table-column prop="reply" label="回复内容" show-overflow-tooltip />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'">
              {{ row.status === 1 ? '已回复' : '未回复' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="回复时间">
          <template #default="{ row }">
            {{ formatTime(row.replyTime) }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" link @click="handleReply(row)">回复</el-button>
            <el-button type="info" link @click="handleView(row)">查看</el-button>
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

    <!-- 回复对话框 -->
    <el-dialog v-model="replyDialogVisible" title="回复反馈" width="550px" destroy-on-close>
      <el-form ref="replyFormRef" :model="replyFormData" :rules="replyFormRules" label-width="100px">
        <el-form-item label="反馈标题">
          <el-input :model-value="currentRow.title" disabled />
        </el-form-item>
        <el-form-item label="反馈内容">
          <el-input :model-value="currentRow.content" type="textarea" :rows="3" disabled />
        </el-form-item>
        <el-form-item label="回复内容" prop="reply">
          <el-input v-model="replyFormData.reply" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReplySubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="反馈详情" width="550px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户">{{ currentRow.username }}</el-descriptions-item>
        <el-descriptions-item label="反馈标题">{{ currentRow.title }}</el-descriptions-item>
        <el-descriptions-item label="反馈内容">{{ currentRow.content }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentRow.status === 1 ? 'success' : 'warning'">
            {{ currentRow.status === 1 ? '已回复' : '未回复' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="回复内容">{{ currentRow.reply || '暂无' }}</el-descriptions-item>
        <el-descriptions-item label="回复时间">{{ formatTime(currentRow.replyTime) || '暂无' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(currentRow.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 用户反馈管理页面
 * 提供反馈的查看、回复和删除功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFeedbackPage, replyFeedback, deleteFeedback } from '../../../api/index.js'
import { formatTime } from '../../../utils/time'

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

/* 回复对话框状态 */
const replyDialogVisible = ref(false)
const replyFormRef = ref(null)
const replyFormData = reactive({
  id: undefined,
  reply: ''
})

/* 回复表单校验规则 */
const replyFormRules = {
  reply: [{ required: true, message: '请输入回复内容', trigger: 'blur' }]
}

/* 查看详情对话框状态 */
const viewDialogVisible = ref(false)

/** 加载反馈列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getFeedbackPage(queryParams)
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

/** 打开回复对话框 */
const handleReply = (row) => {
  currentRow.value = row
  replyFormData.id = row.id
  replyFormData.reply = ''
  replyDialogVisible.value = true
}

/** 提交回复 */
const handleReplySubmit = async () => {
  if (!replyFormRef.value) return
  await replyFormRef.value.validate()
  const res = await replyFeedback({ ...replyFormData })
  if (res.code === 200) {
    ElMessage.success('回复成功')
    replyDialogVisible.value = false
    loadData()
  } else {
    ElMessage.error(res.message || '回复失败')
  }
}

/** 查看详情 */
const handleView = (row) => {
  currentRow.value = row
  viewDialogVisible.value = true
}

/** 删除反馈 */
const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定要删除该反馈吗？', '提示', { type: 'warning' })
  const res = await deleteFeedback(id)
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
