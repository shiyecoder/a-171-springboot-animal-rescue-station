<template>
  <!-- 志愿者报名页 - 介绍+表单 -->
  <div class="volunteer-page">
    <div class="page-container">
      <!-- 介绍区域 -->
      <section class="intro-section">
        <div class="intro-content">
          <el-icon :size="52" class="intro-icon"><UserFilled /></el-icon>
          <h1 class="intro-title">加入志愿者团队</h1>
          <p class="intro-desc">
            我们需要您的帮助！无论是照顾流浪动物、参与救助行动，还是协助宣传推广，
            您的每一份付出都是对流浪动物最大的关爱。加入我们，一起让世界更温柔。
          </p>
          <div class="intro-features">
            <div class="feature-item">
              <el-icon :size="28"><Sunrise /></el-icon>
              <span>动物照护</span>
            </div>
            <div class="feature-item">
              <el-icon :size="28"><Van /></el-icon>
              <span>救助行动</span>
            </div>
            <div class="feature-item">
              <el-icon :size="28"><Promotion /></el-icon>
              <span>宣传推广</span>
            </div>
            <div class="feature-item">
              <el-icon :size="28"><Connection /></el-icon>
              <span>社区服务</span>
            </div>
          </div>
        </div>
      </section>

      <!-- 已是志愿者提示 -->
      <el-card class="success-card" shadow="never" v-if="isVolunteer">
        <div class="success-content">
          <el-icon :size="64" class="success-icon"><CircleCheckFilled /></el-icon>
          <h2 class="success-title">您已经是志愿者了！</h2>
          <p class="success-desc">
            感谢您对流浪动物救助事业的支持与付出！您的志愿者申请已通过审核，
            无需重复报名。如有疑问，请联系工作人员。
          </p>
          <div class="success-actions">
            <el-button type="primary" @click="$router.push('/home')">返回首页</el-button>
            <el-button plain @click="$router.push('/profile')">个人中心</el-button>
          </div>
        </div>
      </el-card>

      <!-- 报名表单 -->
      <el-card class="form-card" shadow="never" v-else-if="!submitted">
        <template #header>
          <div class="card-header">
            <el-icon :size="20"><Edit /></el-icon>
            <h2>志愿者报名表</h2>
          </div>
        </template>

        <el-form
          ref="formRef"
          :model="volunteerForm"
          :rules="formRules"
          label-width="100px"
          label-position="right"
          class="volunteer-form"
        >
          <el-row :gutter="24">
            <el-col :xs="24" :sm="12">
              <el-form-item label="姓名" prop="realName">
                <el-input v-model="volunteerForm.realName" placeholder="请输入您的姓名" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="24">
            <el-col :xs="24" :sm="12">
              <el-form-item label="联系电话" prop="phone">
                <el-input v-model="volunteerForm.phone" placeholder="请输入手机号" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="可用时间" prop="availableTime">
                <el-input v-model="volunteerForm.availableTime" placeholder="请输入可用时间" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="特长描述" prop="skill">
            <el-input
              v-model="volunteerForm.skill"
              type="textarea"
              :rows="3"
              placeholder="请描述您的特长和技能，例如：有养宠经验、会摄影、有急救知识等..."
              maxlength="300"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="申请理由" prop="motivation">
            <el-input
              v-model="volunteerForm.motivation"
              type="textarea"
              :rows="4"
              placeholder="请简要说明您加入志愿者的动机和理由..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="submitting"
              @click="handleSubmit"
            >
              提交申请
            </el-button>
            <el-button size="large" @click="formRef?.resetFields()">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 提交成功状态 -->
      <el-card class="success-card" shadow="never" v-else>
        <div class="success-content">
          <el-icon :size="64" class="success-icon"><CircleCheckFilled /></el-icon>
          <h2 class="success-title">申请提交成功！</h2>
          <p class="success-desc">
            感谢您的报名！您的志愿者申请已成功提交，
            工作人员将会在 1-3 个工作日内进行审核。
            审核结果将通过系统通知您，请耐心等待。
          </p>
          <div class="success-actions">
            <el-button plain @click="$router.push('/home')">返回首页</el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
/**
 * 志愿者报名页组件
 * 展示志愿者项目介绍，提供报名表单
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { submitVolunteer, getMyVolunteers } from '@/api/index.js'

const submitting = ref(false)
const submitted = ref(false)
const isVolunteer = ref(false)
const formRef = ref(null)

async function checkVolunteerStatus() {
  try {
    const res = await getMyVolunteers({ pageNum: 1, pageSize: 100 })
    const list = res.data?.records || res.data?.list || []
    isVolunteer.value = list.some(item => item.auditStatus === 1)
  } catch (e) {
    // 未登录或请求失败时忽略，正常显示报名表单
  }
}

onMounted(() => {
  checkVolunteerStatus()
})

// 表单数据
const volunteerForm = reactive({
  realName: '',
  phone: '',
  availableTime: '',
  skill: '',
  motivation: ''
})

// 表单验证规则
const formRules = {
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  availableTime: [
    { required: true, message: '请输入可用时间', trigger: 'blur' }
  ],
  skill: [
    { required: true, message: '请描述您的特长', trigger: 'blur' }
  ],
  motivation: [
    { required: true, message: '请填写申请理由', trigger: 'blur' }
  ]
}

/**
 * 提交志愿者申请
 */
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await submitVolunteer(volunteerForm)
    ElMessage.success('志愿者申请提交成功！')
    submitted.value = true
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '提交失败，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
/* ===== 页面容器 ===== */
.volunteer-page {
  background-color: #F5F7FA;
  min-height: 100vh;
  padding-bottom: 40px;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* ===== 介绍区域 ===== */
.intro-section {
  background: linear-gradient(135deg, #1B3A5C 0%, #2196F3 100%);
  border-radius: 16px;
  padding: 60px 30px;
  text-align: center;
  margin-top: 30px;
  margin-bottom: 30px;
}

.intro-icon {
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 16px;
}

.intro-title {
  font-size: 32px;
  color: #fff;
  font-weight: 700;
  margin-bottom: 16px;
}

.intro-desc {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.8);
  max-width: 700px;
  margin: 0 auto 30px;
  line-height: 1.8;
}

.intro-features {
  display: flex;
  justify-content: center;
  gap: 40px;
  flex-wrap: wrap;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
}

/* ===== 卡片通用 ===== */
.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1B3A5C;
}

.card-header h2 {
  font-size: 18px;
  font-weight: 600;
}

/* ===== 表单卡片 ===== */
.form-card {
  border-radius: 16px;
  border: none;
  margin-bottom: 30px;
}

.volunteer-form {
  max-width: 700px;
  margin: 0 auto;
}

/* ===== 成功状态 ===== */
.success-card {
  border-radius: 16px;
  border: none;
}

.success-content {
  text-align: center;
  padding: 50px 20px;
}

.success-icon {
  color: #67c23a;
  margin-bottom: 20px;
}

.success-title {
  font-size: 24px;
  color: #1B3A5C;
  font-weight: 700;
  margin-bottom: 16px;
}

.success-desc {
  font-size: 15px;
  color: #666;
  max-width: 500px;
  margin: 0 auto 30px;
  line-height: 1.8;
}

.success-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .intro-section {
    padding: 40px 20px;
    margin-top: 16px;
  }

  .intro-title {
    font-size: 24px;
  }

  .intro-features {
    gap: 24px;
  }

  .volunteer-form {
    max-width: 100%;
  }
}
</style>
