<template>
  <!-- 领养申请管理页面 -->
  <div class="page-container">
    <el-card shadow="never">
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="状态">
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
        <el-table-column prop="animalName" label="动物名称" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column prop="address" label="居住地址" />
        <el-table-column prop="experience" label="养宠经验" />
        <el-table-column prop="livingCondition" label="居住条件" />
        <el-table-column prop="reason" label="领养原因" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType[row.status]">
              {{ statusMap[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="申请时间">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" link @click="handleAudit(row)">审核</el-button>
            <el-button v-else type="info" link @click="handleView(row)">查看</el-button>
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

    <!-- 审核/查看对话框 -->
    <el-dialog v-model="dialogVisible" :title="isAudit ? '审核领养申请' : '查看领养申请'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="auditData" :rules="auditRules" label-width="80px">
        <!-- 申请人信息（只读） -->
        <el-form-item label="申请人">
          <el-input :model-value="currentRow.username" disabled />
        </el-form-item>
        <el-form-item label="动物名称">
          <el-input :model-value="currentRow.animalName" disabled />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input :model-value="currentRow.realName" disabled />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input :model-value="currentRow.phone" disabled />
        </el-form-item>
        <el-form-item label="居住地址">
          <el-input :model-value="currentRow.address" disabled />
        </el-form-item>
        <el-form-item label="养宠经验">
          <el-input :model-value="currentRow.experience" disabled />
        </el-form-item>
        <el-form-item label="居住条件">
          <el-input :model-value="currentRow.livingCondition" disabled />
        </el-form-item>
        <el-form-item label="领养原因">
          <el-input :model-value="currentRow.reason" type="textarea" disabled :rows="2" />
        </el-form-item>
        <!-- 审核操作区域 -->
        <template v-if="isAudit">
          <el-form-item label="审核结果" prop="status">
            <el-radio-group v-model="auditData.status">
              <el-radio :value="1">通过</el-radio>
              <el-radio :value="2">驳回</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="审核意见" prop="auditOpinion">
            <el-input v-model="auditData.auditOpinion" type="textarea" placeholder="请输入审核意见" :rows="3" />
          </el-form-item>
        </template>
        <!-- 查看模式下显示审核信息 -->
        <template v-else>
          <el-form-item label="审核结果">
            <el-tag :type="statusTagType[currentRow.status]">
              {{ statusMap[currentRow.status] }}
            </el-tag>
          </el-form-item>
          <el-form-item v-if="currentRow.auditOpinion" label="审核意见">
            <el-input :model-value="currentRow.auditOpinion" type="textarea" disabled :rows="2" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ isAudit ? '取消' : '关闭' }}</el-button>
        <el-button v-if="isAudit" type="primary" @click="handleSubmitAudit">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 领养申请管理页面
 * 提供领养申请的列表查看和审核功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdoptionApplyPage, auditAdoptionApply } from '../../../api/index.js'
import { formatTime } from '../../../utils/time'

/* 状态映射 */
const statusMap = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const statusTagType = { 0: 'warning', 1: 'success', 2: 'danger' }

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: undefined
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

/* 对话框状态 */
const dialogVisible = ref(false)
const isAudit = ref(false)
const formRef = ref(null)
const currentRow = reactive({
  id: undefined,
  username: '',
  animalName: '',
  realName: '',
  phone: '',
  address: '',
  experience: '',
  livingCondition: '',
  reason: '',
  status: undefined,
  auditOpinion: ''
})

/* 审核表单数据 */
const auditData = reactive({
  id: undefined,
  status: 1,
  auditOpinion: ''
})

/* 审核表单校验规则 */
const auditRules = {
  status: [{ required: true, message: '请选择审核结果', trigger: 'change' }]
}

/** 加载领养申请列表数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdoptionApplyPage(queryParams)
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
  Object.assign(currentRow, row)
  auditData.id = row.id
  auditData.status = 1
  auditData.auditOpinion = ''
  isAudit.value = true
  dialogVisible.value = true
}

/** 查看申请详情 */
const handleView = (row) => {
  Object.assign(currentRow, row)
  isAudit.value = false
  dialogVisible.value = true
}

/** 提交审核 */
const handleSubmitAudit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  const res = await auditAdoptionApply({ ...auditData })
  if (res.code === 200) {
    ElMessage.success('审核成功')
    dialogVisible.value = false
    loadData()
  } else {
    ElMessage.error(res.message || '审核失败')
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
