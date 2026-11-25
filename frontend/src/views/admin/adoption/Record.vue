<template>
  <!-- 领养记录管理页面 -->
  <div class="page-container">
    <el-card shadow="never">
      <!-- 数据表格 -->
      <el-table :data="tableData" stripe border v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="username" label="领养人" />
        <el-table-column prop="nickname" label="领养人昵称" />
        <el-table-column prop="animalName" label="动物名称" />
        <el-table-column label="领养时间">
          <template #default="{ row }">
            {{ formatTime(row.adoptionTime) }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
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
  </div>
</template>

<script setup>
/**
 * 领养记录管理页面
 * 提供领养记录的列表查看和删除功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdoptionRecordPage, deleteAdoptionRecord } from '../../../api/index.js'
import { formatTime } from '../../../utils/time'

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

/** 加载领养记录列表数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdoptionRecordPage(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

/** 删除领养记录 */
const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定要删除该领养记录吗？', '提示', { type: 'warning' })
  const res = await deleteAdoptionRecord(id)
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
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
