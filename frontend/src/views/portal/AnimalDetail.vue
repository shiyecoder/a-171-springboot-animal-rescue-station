<template>
  <div class="detail-page">
    <div class="page-inner" v-loading="loading">
      <div class="back-bar">
        <el-button text @click="router.back()">
          <el-icon><ArrowLeft /></el-icon>返回列表
        </el-button>
      </div>

      <template v-if="animal">
        <div class="info-card">
          <el-row :gutter="36">
            <el-col :span="10">
              <div class="animal-image-wrap">
                <video
                  v-if="animal.video"
                  :src="animal.video"
                  :poster="animal.image || ''"
                  class="animal-video"
                  controls
                  preload="metadata"
                />
                <el-image v-else :src="animal.image" fit="cover" class="animal-image">
                  <template #error>
                    <div class="image-placeholder">
                      <el-icon :size="48"><Picture /></el-icon>
                      <span>暂无图片</span>
                    </div>
                  </template>
                </el-image>
              </div>
            </el-col>
            <el-col :span="14">
              <div class="animal-detail">
                <div class="detail-header">
                  <h1 class="animal-name">{{ animal.name }}</h1>
                  <span class="status-badge" :class="'status-' + animal.status">
                    {{ statusMap[animal.status] }}
                  </span>
                </div>
                <div class="detail-grid">
                  <div class="detail-item">
                    <span class="detail-label">分类</span>
                    <span class="detail-value">{{ animal.categoryName || '未知' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">性别</span>
                    <span class="detail-value">{{ genderMap[animal.gender] || '未知' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">年龄</span>
                    <span class="detail-value">{{ animal.age || '未知' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">体重</span>
                    <span class="detail-value">{{ animal.weight ? animal.weight + ' kg' : '未知' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">健康状况</span>
                    <span class="detail-value">{{ animal.healthStatus || '未知' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">救助时间</span>
                    <span class="detail-value">{{ formatTime(animal.rescueTime) }}</span>
                  </div>
                </div>
                <div class="character-section" v-if="animal.characterDesc">
                  <h4 class="sub-title">性格描述</h4>
                  <p class="character-text">{{ animal.characterDesc }}</p>
                </div>
                <div class="action-bar">
                  <template v-if="animal.status === 3">
                    <el-button v-if="userStore.userInfo" class="btn-adopt" size="large" @click="openAdoptDialog">
                      我要领养
                    </el-button>
                    <el-button v-else class="btn-adopt" size="large" @click="router.push('/login')">
                      请先登录
                    </el-button>
                  </template>
                  <span v-else-if="animal.status === 4" class="adopted-tip">该动物已被领养</span>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

        <div class="story-card" v-if="animal.rescueStory">
          <h3 class="card-title">救助故事</h3>
          <div class="story-content">{{ animal.rescueStory }}</div>
        </div>
      </template>

      <el-empty v-else-if="!loading" description="未找到动物信息" />
    </div>

    <!-- 领养申请对话框 -->
    <el-dialog v-model="adoptDialogVisible" title="领养申请" width="560px" destroy-on-close>
      <el-form ref="adoptFormRef" :model="adoptForm" :rules="adoptRules" label-width="100px">
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="adoptForm.realName" placeholder="请输入您的真实姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="adoptForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="联系地址" prop="address">
          <el-input v-model="adoptForm.address" placeholder="请输入您的联系地址" />
        </el-form-item>
        <el-form-item label="养宠经验" prop="experience">
          <el-input v-model="adoptForm.experience" type="textarea" :rows="3" placeholder="请描述您的养宠经验" />
        </el-form-item>
        <el-form-item label="居住条件" prop="livingCondition">
          <el-input v-model="adoptForm.livingCondition" type="textarea" :rows="3" placeholder="请描述您的居住条件" />
        </el-form-item>
        <el-form-item label="领养理由" prop="reason">
          <el-input v-model="adoptForm.reason" type="textarea" :rows="3" placeholder="请说明您的领养理由" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adoptDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdoptSubmit" :loading="submitLoading">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPortalAnimalDetail, saveAdoptionApply } from '../../api/index.js'
import { formatTime } from '../../utils/time'
import { useUserStore } from '../../store'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const genderMap = { 0: '未知', 1: '公', 2: '母' }
const statusMap = { 1: '待救助', 2: '救助中', 3: '待领养', 4: '已领养' }

const animal = ref(null)
const loading = ref(false)

const adoptDialogVisible = ref(false)
const adoptFormRef = ref(null)
const submitLoading = ref(false)
const adoptForm = reactive({
  realName: '',
  phone: '',
  address: '',
  experience: '',
  livingCondition: '',
  reason: ''
})

const adoptRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  address: [{ required: true, message: '请输入联系地址', trigger: 'blur' }],
  reason: [{ required: true, message: '请说明领养理由', trigger: 'blur' }]
}

const loadDetail = async () => {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const res = await getPortalAnimalDetail(id)
    if (res.code === 200) {
      animal.value = res.data
    }
  } catch (e) {
    console.error('加载动物详情失败', e)
  } finally {
    loading.value = false
  }
}

const openAdoptDialog = () => {
  adoptForm.realName = ''
  adoptForm.phone = ''
  adoptForm.address = ''
  adoptForm.experience = ''
  adoptForm.livingCondition = ''
  adoptForm.reason = ''
  adoptDialogVisible.value = true
}

const handleAdoptSubmit = async () => {
  if (!adoptFormRef.value) return
  await adoptFormRef.value.validate()
  submitLoading.value = true
  try {
    const res = await saveAdoptionApply({
      animalId: animal.value.id,
      userId: userStore.userInfo.id,
      ...adoptForm
    })
    if (res.code === 200) {
      ElMessage.success('领养申请已提交，请等待审核')
      adoptDialogVisible.value = false
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  } catch (e) {
    ElMessage.error('提交失败，请稍后重试')
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.detail-page {
  min-height: calc(100vh - 64px);
  background: #faf8f5;
  padding: 28px 20px;
}
.page-inner {
  max-width: 1200px;
  margin: 0 auto;
}
.back-bar {
  margin-bottom: 16px;
}

.info-card {
  background: #fff;
  border: 1px solid #f0ece8;
  border-radius: 10px;
  padding: 28px;
  margin-bottom: 20px;
}

.animal-image-wrap {
  border-radius: 8px;
  overflow: hidden;
  height: 380px;
}
.animal-image {
  width: 100%;
  height: 100%;
}
.animal-video {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
  background: #000;
}
.image-placeholder {
  width: 100%;
  height: 380px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: #f0ece8;
  color: #ccc;
  font-size: 14px;
}

.animal-detail {
  padding: 4px 0;
}
.detail-header {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 22px;
}
.animal-name {
  font-size: 26px;
  font-weight: 700;
  color: #3d3d3d;
}
.status-badge {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 4px;
  color: #fff;
  background: #d08c60;
}
.status-badge.status-1 { background: #aaa; }
.status-badge.status-2 { background: #e6a23c; }
.status-badge.status-3 { background: #d08c60; }
.status-badge.status-4 { background: #67c23a; }

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
  margin-bottom: 22px;
}
.detail-item {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.detail-label {
  font-size: 12px;
  color: #aaa;
}
.detail-value {
  font-size: 14px;
  color: #3d3d3d;
  font-weight: 500;
}

.sub-title {
  font-size: 14px;
  font-weight: 600;
  color: #3d3d3d;
  margin-bottom: 6px;
}
.character-text {
  font-size: 13px;
  color: #777;
  line-height: 1.7;
  margin-bottom: 20px;
}

.action-bar {
  margin-top: 20px;
}
.btn-adopt {
  background: #d08c60;
  border-color: #d08c60;
  color: #fff;
  border-radius: 6px;
  padding: 10px 32px;
  font-size: 15px;
}
.btn-adopt:hover {
  background: #c07a50;
  border-color: #c07a50;
  color: #fff;
}
.adopted-tip {
  font-size: 14px;
  color: #67c23a;
  font-weight: 500;
}

.story-card {
  background: #fff;
  border: 1px solid #f0ece8;
  border-radius: 10px;
  padding: 24px 28px;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #3d3d3d;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0ece8;
}
.story-content {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  white-space: pre-wrap;
}
</style>
