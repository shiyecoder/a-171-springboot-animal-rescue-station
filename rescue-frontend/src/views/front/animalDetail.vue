<template>
  <!-- 动物详情页 - 展示动物信息及领养申请表单 -->
  <div class="animal-detail-page" v-loading="loading">
    <div class="page-container">
      <!-- 返回按钮 -->
      <div class="back-bar">
        <el-button text @click="$router.push('/animals')">
          <el-icon><ArrowLeft /></el-icon> 返回动物列表
        </el-button>
      </div>

      <el-row :gutter="30" v-if="animal">
        <!-- 左侧：动物信息 -->
        <el-col :xs="24" :md="14">
          <!-- 动物图片 -->
          <div class="animal-image-box">
            <img :src="getImageUrl(animal.image)" :alt="animal.animalName" class="animal-main-img" />
          </div>

          <!-- 动物基本信息 -->
          <el-card class="info-card" shadow="never">
            <template #header>
              <div class="info-card-header">
                <h2 class="animal-title">{{ animal.animalName }}</h2>
                <el-tag :type="adoptionTagType(animal.adoptStatus)" size="large">
                  {{ adoptionLabel(animal.adoptStatus) }}
                </el-tag>
              </div>
            </template>

            <el-descriptions :column="2" border>
              <el-descriptions-item label="品种">{{ animal.breed || '未知' }}</el-descriptions-item>
              <el-descriptions-item label="分类">{{ animal.categoryName || '未知' }}</el-descriptions-item>
              <el-descriptions-item label="年龄">{{ animal.age ? animal.age + '岁' : '未知' }}</el-descriptions-item>
              <el-descriptions-item label="体重">{{ animal.weight ? animal.weight + 'kg' : '未知' }}</el-descriptions-item>
              <el-descriptions-item label="颜色">{{ animal.color || '未知' }}</el-descriptions-item>
              <el-descriptions-item label="性别">
                <el-tag :type="animal.gender === 1 ? 'primary' : 'danger'" size="small">
                  {{ animal.gender === 1 ? '公' : '母' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="健康状态">
                <el-tag :type="healthTagType(animal.healthStatus)" size="small">
                  {{ healthLabel(animal.healthStatus) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="是否绝育">
                <el-tag :type="animal.isSterilized === 1 ? 'success' : 'info'" size="small">
                  {{ animal.isSterilized === 1 ? '已绝育' : '未绝育' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="登记时间">{{ formatTime(animal.createTime) }}</el-descriptions-item>
            </el-descriptions>

            <!-- 动物描述 -->
            <div class="animal-description" v-if="animal.description">
              <h3 class="desc-title">详细描述</h3>
              <p class="desc-text">{{ animal.description }}</p>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：领养申请 -->
        <el-col :xs="24" :md="10">
          <el-card class="adopt-card" shadow="never">
            <template #header>
              <div class="adopt-card-header">
                <el-icon :size="24"><House /></el-icon>
                <h3>领养申请</h3>
              </div>
            </template>

            <!-- 待领养：显示表单 -->
            <div v-if="animal.adoptStatus === 0">
              <!-- 已登录 -->
              <template v-if="isLoggedIn">
                <el-form
                  ref="formRef"
                  :model="applyForm"
                  :rules="applyRules"
                  label-position="top"
                >
                  <el-form-item label="申请人姓名" prop="realName">
                    <el-input v-model="applyForm.realName" placeholder="请输入您的姓名" />
                  </el-form-item>
                  <el-form-item label="联系电话" prop="phone">
                    <el-input v-model="applyForm.phone" placeholder="请输入联系电话" />
                  </el-form-item>
                  <el-form-item label="联系地址" prop="address">
                    <el-input v-model="applyForm.address" placeholder="请输入您的地址" />
                  </el-form-item>
                  <el-form-item label="申请理由" prop="reason">
                    <el-input
                      v-model="applyForm.reason"
                      type="textarea"
                      :rows="4"
                      placeholder="请描述您的领养意愿和条件..."
                    />
                  </el-form-item>
                  <el-form-item>
                    <el-button
                      type="primary"
                      :loading="submitting"
                      style="width: 100%"
                      size="large"
                      @click="handleSubmit"
                    >
                      提交领养申请
                    </el-button>
                  </el-form-item>
                </el-form>
              </template>
              <!-- 未登录 -->
              <template v-else>
                <div class="login-tip">
                  <el-icon :size="48" class="tip-icon"><Lock /></el-icon>
                  <p class="tip-text">请先登录后再提交领养申请</p>
                  <el-button type="primary" @click="$router.push('/login')">去登录</el-button>
                </div>
              </template>
            </div>

            <!-- 已领养 -->
            <div v-else-if="animal.adoptStatus === 1" class="adopted-tip">
              <el-icon :size="48" class="tip-icon success-icon"><CircleCheckFilled /></el-icon>
              <p class="tip-text">该动物已被领养</p>
              <p class="tip-sub">感谢关注，您可以浏览其他待领养动物</p>
              <el-button type="primary" plain @click="$router.push('/animals')">浏览其他动物</el-button>
            </div>

            <!-- 不可领养 -->
            <div v-else class="adopted-tip">
              <el-icon :size="48" class="tip-icon info-icon"><InfoFilled /></el-icon>
              <p class="tip-text">该动物暂不可领养</p>
              <p class="tip-sub">可能正在接受治疗或康复中</p>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 无数据 -->
      <el-empty v-if="!loading && !animal" description="未找到该动物信息" />
    </div>
  </div>
</template>

<script setup>
/**
 * 动物详情页组件
 * 展示动物完整信息，并提供领养申请表单
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAnimalById, submitAdoptionApply } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat'

const route = useRoute()
const router = useRouter()

// 加载状态
const loading = ref(false)
// 提交状态
const submitting = ref(false)
// 动物信息
const animal = ref(null)
// 表单引用
const formRef = ref(null)

// 判断是否登录
const isLoggedIn = computed(() => !!localStorage.getItem('token'))

// 领养申请表单
const applyForm = reactive({
  animalId: '',
  realName: '',
  phone: '',
  address: '',
  reason: ''
})

// 表单验证规则
const applyRules = {
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入地址', trigger: 'blur' }
  ],
  reason: [
    { required: true, message: '请输入申请理由', trigger: 'blur' }
  ]
}

/**
 * 获取图片完整URL
 */
function getImageUrl(path) {
  if (!path) return 'https://via.placeholder.com/600x400?text=暂无图片'
  if (path.startsWith('http')) return path
  if (path.startsWith('/uploads/')) path = path.substring('/uploads/'.length)
  return '/api/file/' + path
}

/**
 * 健康状态标签类型
 */
function healthTagType(status) {
  const map = { 0: 'success', 1: 'danger', 2: 'warning', 3: 'info' }
  return map[status] || 'info'
}

/**
 * 健康状态文字
 */
function healthLabel(status) {
  const map = { 0: '健康', 1: '受伤', 2: '生病', 3: '康复中' }
  return map[status] || '未知'
}

/**
 * 领养状态标签类型
 */
function adoptionTagType(status) {
  const map = { 0: 'success', 1: '', 2: 'info' }
  return map[status] || 'info'
}

/**
 * 领养状态文字
 */
function adoptionLabel(status) {
  const map = { 0: '待领养', 1: '已领养', 2: '不可领养' }
  return map[status] || '未知'
}

/**
 * 提交领养申请
 */
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    applyForm.animalId = animal.value.id
    await submitAdoptionApply(applyForm)
    ElMessage.success('领养申请提交成功，请耐心等待审核！')
    // 重置表单
    formRef.value.resetFields()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '提交失败，请重试')
  } finally {
    submitting.value = false
  }
}

/**
 * 加载动物详情
 */
async function loadAnimal() {
  loading.value = true
  try {
    const res = await getAnimalById(route.params.id)
    animal.value = res.data || null
  } catch (err) {
    console.error('加载动物详情失败:', err)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadAnimal()
})
</script>

<style scoped>
/* ===== 页面容器 ===== */
.animal-detail-page {
  background-color: #F5F7FA;
  min-height: 100vh;
  padding-bottom: 40px;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* ===== 返回按钮 ===== */
.back-bar {
  padding: 20px 0;
}

.back-bar .el-button {
  color: #1B3A5C;
  font-size: 15px;
}

/* ===== 动物主图 ===== */
.animal-image-box {
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(27, 58, 92, 0.08);
}

.animal-main-img {
  width: 100%;
  max-height: 450px;
  object-fit: cover;
  display: block;
}

/* ===== 信息卡片 ===== */
.info-card {
  border-radius: 16px;
  border: none;
  margin-bottom: 24px;
}

.info-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.animal-title {
  font-size: 24px;
  color: #1B3A5C;
  font-weight: 700;
}

/* ===== 动物描述 ===== */
.animal-description {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.desc-title {
  font-size: 16px;
  color: #1B3A5C;
  font-weight: 600;
  margin-bottom: 12px;
}

.desc-text {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  white-space: pre-wrap;
}

/* ===== 领养卡片 ===== */
.adopt-card {
  border-radius: 16px;
  border: none;
  position: sticky;
  top: 80px;
}

.adopt-card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1B3A5C;
  font-weight: 600;
}

/* ===== 登录提示 ===== */
.login-tip,
.adopted-tip {
  text-align: center;
  padding: 30px 0;
}

.tip-icon {
  color: #1B3A5C;
  margin-bottom: 16px;
}

.success-icon {
  color: #67c23a;
}

.info-icon {
  color: #909399;
}

.tip-text {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
  font-weight: 500;
}

.tip-sub {
  font-size: 14px;
  color: #888;
  margin-bottom: 20px;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .animal-main-img {
    max-height: 280px;
  }

  .animal-title {
    font-size: 20px;
  }

  .adopt-card {
    position: static;
    margin-top: 20px;
  }
}
</style>
