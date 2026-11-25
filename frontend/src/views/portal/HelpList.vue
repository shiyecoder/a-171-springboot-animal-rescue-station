<template>
  <div class="help-page">
    <div class="page-inner">
      <div class="page-header">
        <div class="header-left">
          <h1 class="page-title">求助信息</h1>
          <p class="page-desc">如果您发现流浪动物需要救助，请在这里发布求助信息</p>
        </div>
        <el-button class="btn-publish" size="large" @click="handlePublish">发布求助</el-button>
      </div>

      <!-- 求助帖列表 -->
      <div class="help-list" v-loading="loading">
        <template v-if="helpList.length > 0">
          <div class="help-card" v-for="item in helpList" :key="item.id">
            <div class="help-card-content">
              <div class="help-thumb" v-if="item.image">
                <el-image :src="item.image" fit="cover" class="thumb-img">
                  <template #error>
                    <div class="thumb-placeholder">
                      <el-icon><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
              </div>
              <div class="help-info" :class="{ 'no-image': !item.image }">
                <div class="help-top">
                  <h3 class="help-title">{{ item.title }}</h3>
                  <span class="help-status" :class="item.status === 1 ? 'active' : 'closed'">
                    {{ helpStatusMap[item.status] }}
                  </span>
                </div>
                <p class="help-content-preview">{{ item.content }}</p>
                <div class="help-meta">
                  <span class="meta-item" v-if="item.location">📍 {{ item.location }}</span>
                  <span class="meta-item">{{ item.nickname || item.username || '匿名用户' }}</span>
                  <span class="meta-item">{{ formatTime(item.createTime) }}</span>
                </div>
              </div>
            </div>
          </div>
        </template>
        <el-empty v-else-if="!loading" description="暂无求助信息" />
      </div>

      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[5, 10, 20]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
          background
        />
      </div>
    </div>

    <!-- 发布求助对话框 -->
    <el-dialog v-model="publishDialogVisible" title="发布求助信息" width="600px" destroy-on-close>
      <el-form ref="publishFormRef" :model="publishForm" :rules="publishRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="publishForm.title" placeholder="请输入求助标题" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="publishForm.content" type="textarea" :rows="5" placeholder="请详细描述求助情况" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="地点" prop="location">
          <el-input v-model="publishForm.location" placeholder="请输入发现地点" />
        </el-form-item>
        <el-form-item label="图片">
          <ImageUpload v-model="publishForm.image" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="publishDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitPublish" :loading="submitLoading">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPortalHelpPosts, saveHelpPost } from '../../api/index.js'
import { formatTime } from '../../utils/time'
import { useUserStore } from '../../store'
import ImageUpload from '../../components/ImageUpload.vue'

const router = useRouter()
const userStore = useUserStore()

const helpStatusMap = { 0: '已关闭', 1: '进行中' }

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})
const total = ref(0)
const helpList = ref([])
const loading = ref(false)

const publishDialogVisible = ref(false)
const publishFormRef = ref(null)
const submitLoading = ref(false)
const publishForm = reactive({
  title: '',
  content: '',
  location: '',
  image: ''
})

const publishRules = {
  title: [{ required: true, message: '请输入求助标题', trigger: 'blur' }],
  content: [{ required: true, message: '请描述求助情况', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPortalHelpPosts(queryParams)
    if (res.code === 200) {
      helpList.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载求助信息失败', e)
  } finally {
    loading.value = false
  }
}

const handlePublish = () => {
  if (!userStore.userInfo) {
    ElMessage.warning('请先登录后再发布求助信息')
    router.push('/login')
    return
  }
  publishForm.title = ''
  publishForm.content = ''
  publishForm.location = ''
  publishForm.image = ''
  publishDialogVisible.value = true
}

const handleSubmitPublish = async () => {
  if (!publishFormRef.value) return
  await publishFormRef.value.validate()
  submitLoading.value = true
  try {
    const res = await saveHelpPost({
      ...publishForm,
      userId: userStore.userInfo.id
    })
    if (res.code === 200) {
      ElMessage.success('求助信息发布成功')
      publishDialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (e) {
    ElMessage.error('发布失败，请稍后重试')
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.help-page {
  min-height: calc(100vh - 64px);
  background: #faf8f5;
  padding: 36px 20px;
}
.page-inner {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 24px;
}
.page-title {
  font-size: 26px;
  font-weight: 600;
  color: #3d3d3d;
  margin-bottom: 4px;
}
.page-desc {
  font-size: 13px;
  color: #999;
}
.btn-publish {
  background: #d08c60;
  border-color: #d08c60;
  color: #fff;
  border-radius: 6px;
  font-size: 14px;
}
.btn-publish:hover {
  background: #c07a50;
  border-color: #c07a50;
  color: #fff;
}

.help-card {
  background: #fff;
  border: 1px solid #f0ece8;
  border-radius: 8px;
  padding: 18px;
  margin-bottom: 12px;
  transition: box-shadow 0.2s;
}
.help-card:hover {
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}
.help-card-content {
  display: flex;
  gap: 18px;
}
.help-thumb {
  flex-shrink: 0;
  width: 150px;
  height: 110px;
  border-radius: 6px;
  overflow: hidden;
}
.thumb-img {
  width: 100%;
  height: 100%;
}
.thumb-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0ece8;
  color: #ccc;
  font-size: 22px;
}
.help-info {
  flex: 1;
  min-width: 0;
}
.help-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}
.help-title {
  font-size: 16px;
  font-weight: 600;
  color: #3d3d3d;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.help-status {
  font-size: 11px;
  padding: 1px 8px;
  border-radius: 3px;
  flex-shrink: 0;
}
.help-status.active {
  background: #e8f5e9;
  color: #4caf50;
}
.help-status.closed {
  background: #f0f0f0;
  color: #999;
}
.help-content-preview {
  font-size: 13px;
  color: #777;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 8px;
}
.help-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #bbb;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}
</style>
