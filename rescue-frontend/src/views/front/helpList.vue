<template>
  <!-- 求助信息页 - 浏览求助帖和发布求助 -->
  <div class="help-page">
    <div class="page-container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">求助信息</h1>
        <p class="page-desc">发现流浪动物需要帮助？发布求助信息，让更多人关注</p>
      </div>

      <!-- 搜索栏 -->
      <el-card class="filter-card" shadow="never">
        <el-row :gutter="16" align="middle">
          <el-col :xs="24" :sm="10" :md="8">
            <el-input
              v-model="queryParams.keyword"
              placeholder="搜索求助标题"
              clearable
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button :icon="Search" @click="handleSearch" />
              </template>
            </el-input>
          </el-col>
          <el-col :xs="12" :sm="6" :md="4">
            <el-select
              v-model="queryParams.status"
              placeholder="全部状态"
              clearable
              style="width: 100%"
              @change="handleSearch"
            >
              <el-option label="未解决" :value="0" />
              <el-option label="已解决" :value="1" />
            </el-select>
          </el-col>
          <el-col :xs="12" :sm="8" :md="12" class="filter-right">
            <el-button type="primary" @click="openDialog">
              <el-icon><Plus /></el-icon> 我要求助
            </el-button>
          </el-col>
        </el-row>
      </el-card>

      <!-- 求助帖列表 -->
      <div class="help-list" v-loading="loading">
        <el-card
          v-for="item in helpList"
          :key="item.id"
          class="help-item-card"
          shadow="hover"
        >
          <div class="help-item">
            <!-- 左侧缩略图 -->
            <div class="help-thumb" v-if="item.image">
              <img :src="getImageUrl(item.image)" alt="求助图片" />
            </div>
            <!-- 右侧信息 -->
            <div class="help-content">
              <div class="help-top">
                <h3 class="help-title">{{ item.title }}</h3>
                <el-tag :type="item.status === 1 ? 'success' : 'warning'" size="small">
                  {{ item.status === 1 ? '已解决' : '未解决' }}
                </el-tag>
              </div>
              <p class="help-text">{{ item.content }}</p>
              <div class="help-meta">
                <span class="meta-item" v-if="item.location">
                  <el-icon><Location /></el-icon> {{ item.location }}
                </span>
                <span class="meta-item" v-if="item.contact">
                  <el-icon><Phone /></el-icon> {{ item.contact }}
                </span>
                <span class="meta-item">
                  <el-icon><Clock /></el-icon> {{ formatTime(item.createTime) }}
                </span>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 无数据 -->
      <el-empty v-if="!loading && helpList.length === 0" description="暂无求助信息" />

      <!-- 分页 -->
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[6, 10, 15, 20]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <!-- 发布求助对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="发布求助信息"
      width="600px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="helpForm"
        :rules="helpRules"
        label-position="top"
      >
        <el-form-item label="求助标题" prop="title">
          <el-input v-model="helpForm.title" placeholder="请简要描述求助内容" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="详细描述" prop="content">
          <el-input
            v-model="helpForm.content"
            type="textarea"
            :rows="5"
            placeholder="请详细描述发现地点、动物状况等信息..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="联系电话" prop="contact">
          <el-input v-model="helpForm.contact" placeholder="请输入您的联系电话" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="helpForm.location" placeholder="请输入发现动物的位置" />
        </el-form-item>
        <el-form-item label="现场图片">
          <ImageUpload v-model="helpForm.image" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">发布求助</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 求助信息页组件
 * 浏览求助帖列表，支持搜索筛选，可发布新的求助信息
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getHelpList, addHelp } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat'
import { Search } from '@element-plus/icons-vue'
import ImageUpload from '@/components/ImageUpload.vue'

// 加载状态
const loading = ref(false)
// 提交状态
const submitting = ref(false)
// 对话框可见性
const dialogVisible = ref(false)
// 求助帖列表
const helpList = ref([])
// 总数
const total = ref(0)
// 表单引用
const formRef = ref(null)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: undefined
})

// 求助表单
const helpForm = reactive({
  title: '',
  content: '',
  contact: '',
  location: '',
  image: ''
})

// 表单验证规则
const helpRules = {
  title: [
    { required: true, message: '请输入求助标题', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入详细描述', trigger: 'blur' }
  ],
  contact: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入位置', trigger: 'blur' }
  ]
}

/**
 * 获取图片完整URL
 */
function getImageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/uploads/')) path = path.substring('/uploads/'.length)
  return '/api/file/' + path
}

/**
 * 打开发布对话框
 */
function openDialog() {
  // 检查登录状态
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再发布求助')
    return
  }
  // 重置表单
  helpForm.title = ''
  helpForm.content = ''
  helpForm.contact = ''
  helpForm.location = ''
  helpForm.image = ''
  dialogVisible.value = true
}

/**
 * 搜索处理
 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/**
 * 提交求助信息
 */
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await addHelp(helpForm)
    ElMessage.success('求助信息发布成功！')
    dialogVisible.value = false
    loadData()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '发布失败，请重试')
  } finally {
    submitting.value = false
  }
}

/**
 * 加载列表数据
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getHelpList(queryParams)
    helpList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('加载求助信息失败:', err)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* ===== 页面容器 ===== */
.help-page {
  background-color: #F5F7FA;
  min-height: 100vh;
  padding-bottom: 40px;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* ===== 页面标题 ===== */
.page-header {
  text-align: center;
  padding: 40px 0 30px;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: #1B3A5C;
  margin-bottom: 8px;
}

.page-desc {
  font-size: 16px;
  color: #888;
}

/* ===== 筛选栏 ===== */
.filter-card {
  margin-bottom: 24px;
  border-radius: 12px;
  border: none;
}

.filter-card :deep(.el-card__body) {
  padding: 20px;
}

.filter-right {
  display: flex;
  justify-content: flex-end;
}

/* ===== 求助列表 ===== */
.help-list {
  min-height: 200px;
}

.help-item-card {
  margin-bottom: 16px;
  border-radius: 12px;
  border: none;
  transition: transform 0.3s;
}

.help-item-card:hover {
  transform: translateY(-3px);
}

.help-item {
  display: flex;
  gap: 20px;
}

.help-thumb {
  flex-shrink: 0;
  width: 160px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
}

.help-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.help-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.help-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.help-title {
  font-size: 17px;
  font-weight: 600;
  color: #1B3A5C;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  margin-right: 12px;
}

.help-text {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 10px;
}

.help-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.meta-item {
  font-size: 13px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* ===== 分页 ===== */
.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 30px 0;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .page-title {
    font-size: 24px;
  }

  .help-item {
    flex-direction: column;
  }

  .help-thumb {
    width: 100%;
    height: 180px;
  }

  .filter-right {
    justify-content: flex-start;
    margin-top: 10px;
  }
}
</style>
