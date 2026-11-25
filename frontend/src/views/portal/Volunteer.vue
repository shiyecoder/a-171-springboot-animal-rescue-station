<template>
  <div class="volunteer-page">
    <div class="page-inner">
      <!-- 志愿者介绍 -->
      <div class="volunteer-banner">
        <h1 class="banner-title">成为志愿者</h1>
        <p class="banner-desc">
          志愿者是流浪动物救助工作的中坚力量。您可以参与动物照护、救助行动、宣传推广、活动组织等工作，用您的时间和爱心，为流浪动物带来温暖与希望。
        </p>
        <div class="banner-features">
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>动物日常照护</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>参与救助行动</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>宣传与推广</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>活动组织策划</span>
          </div>
        </div>
        <template v-if="userStore.userInfo">
          <div v-if="isVolunteer" class="already-volunteer">
            <span class="volunteer-badge">✓ 您已经是志愿者，请不要重复申请</span>
          </div>
          <el-button
            v-else
            size="large"
            class="apply-btn"
            @click="openApplyDialog"
          >
            申请成为志愿者
          </el-button>
        </template>
        <el-button
          v-else
          size="large"
          class="apply-btn"
          @click="router.push('/login')"
        >
          登录后申请
        </el-button>
      </div>

      <!-- 我的申请记录 -->
      <div class="my-applications" v-if="userStore.userInfo">
        <h2 class="section-title">我的申请记录</h2>
        <p class="section-desc">查看您提交的志愿者申请及审核状态</p>

        <div class="applications-card" v-loading="loading">
          <el-table :data="applicationList" stripe v-if="applicationList.length > 0">
            <el-table-column prop="realName" label="姓名" width="100" />
            <el-table-column prop="phone" label="联系电话" width="140" />
            <el-table-column prop="specialty" label="特长" min-width="120" show-overflow-tooltip />
            <el-table-column prop="serviceTime" label="可服务时间" min-width="120" show-overflow-tooltip />
            <el-table-column prop="reason" label="申请理由" min-width="160" show-overflow-tooltip />
            <el-table-column label="申请时间" width="170">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="auditStatusTagType[row.status]" size="small">
                  {{ auditStatusMap[row.status] }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无申请记录" />

          <div class="pagination-wrap" v-if="appTotal > 0">
            <el-pagination
              v-model:current-page="queryParams.pageNum"
              v-model:page-size="queryParams.pageSize"
              :page-sizes="[5, 10, 20]"
              :total="appTotal"
              layout="total, prev, pager, next"
              @size-change="loadMyApplications"
              @current-change="loadMyApplications"
              background
              small
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 申请对话框 -->
    <el-dialog v-model="applyDialogVisible" title="志愿者申请" width="560px" destroy-on-close>
      <el-form ref="applyFormRef" :model="applyForm" :rules="applyRules" label-width="100px">
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="applyForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="applyForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="个人特长" prop="specialty">
          <el-input v-model="applyForm.specialty" placeholder="请描述您的特长，如：摄影、医疗、驾驶等" />
        </el-form-item>
        <el-form-item label="可服务时间" prop="serviceTime">
          <el-input v-model="applyForm.serviceTime" placeholder="如：周末全天、工作日晚上" />
        </el-form-item>
        <el-form-item label="申请理由" prop="reason">
          <el-input v-model="applyForm.reason" type="textarea" :rows="4" placeholder="请说明您申请成为志愿者的理由" maxlength="300" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitApply" :loading="submitLoading">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getVolunteerPage, saveVolunteer } from '../../api/index.js'
import { formatTime } from '../../utils/time'
import { useUserStore } from '../../store'

const router = useRouter()
const userStore = useUserStore()

const isVolunteer = computed(() => {
  const info = userStore.userInfo
  if (info && (info.roleName === '志愿者' || info.roleKey === 'volunteer')) return true
  return applicationList.value.some(item => item.status === 1)
})

const auditStatusMap = { 0: '待审核', 1: '审核通过', 2: '审核拒绝' }
const auditStatusTagType = { 0: 'warning', 1: 'success', 2: 'danger' }

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})
const appTotal = ref(0)
const applicationList = ref([])
const loading = ref(false)

const applyDialogVisible = ref(false)
const applyFormRef = ref(null)
const submitLoading = ref(false)
const applyForm = reactive({
  realName: '',
  phone: '',
  specialty: '',
  serviceTime: '',
  reason: ''
})

const applyRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  reason: [{ required: true, message: '请说明申请理由', trigger: 'blur' }]
}

const loadMyApplications = async () => {
  if (!userStore.userInfo) return
  loading.value = true
  try {
    const res = await getVolunteerPage({
      ...queryParams,
      userId: userStore.userInfo.id
    })
    if (res.code === 200) {
      applicationList.value = res.data?.records || []
      appTotal.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载申请记录失败', e)
  } finally {
    loading.value = false
  }
}

const openApplyDialog = () => {
  applyForm.realName = ''
  applyForm.phone = ''
  applyForm.specialty = ''
  applyForm.serviceTime = ''
  applyForm.reason = ''
  applyDialogVisible.value = true
}

const handleSubmitApply = async () => {
  if (!applyFormRef.value) return
  await applyFormRef.value.validate()
  submitLoading.value = true
  try {
    const res = await saveVolunteer({
      ...applyForm,
      userId: userStore.userInfo.id
    })
    if (res.code === 200) {
      ElMessage.success('志愿者申请已提交，请等待审核')
      applyDialogVisible.value = false
      loadMyApplications()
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
  loadMyApplications()
})
</script>

<style scoped>
.volunteer-page {
  min-height: calc(100vh - 64px);
  background: #faf8f5;
}
.page-inner {
  max-width: 1200px;
  margin: 0 auto;
}

.volunteer-banner {
  background: #f5ebe0;
  padding: 48px 20px;
  text-align: center;
}
.banner-title {
  font-size: 28px;
  font-weight: 600;
  color: #3d3d3d;
  margin-bottom: 10px;
}
.banner-desc {
  font-size: 14px;
  color: #888;
  line-height: 1.8;
  max-width: 600px;
  margin: 0 auto 24px;
}
.banner-features {
  display: flex;
  justify-content: center;
  gap: 28px;
  margin-bottom: 28px;
  flex-wrap: wrap;
}
.feature-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
  font-size: 13px;
}
.feature-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #d08c60;
}
.apply-btn {
  background: #d08c60;
  border-color: #d08c60;
  color: #fff;
  border-radius: 6px;
  padding: 10px 36px;
  font-size: 15px;
}
.apply-btn:hover {
  background: #c07a50;
  border-color: #c07a50;
  color: #fff;
}
.already-volunteer {
  margin-top: 4px;
}
.volunteer-badge {
  display: inline-block;
  padding: 8px 24px;
  background: #e8f5e9;
  color: #4caf50;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
}

.my-applications {
  padding: 44px 20px;
}
.section-title {
  font-size: 22px;
  font-weight: 600;
  color: #3d3d3d;
  text-align: center;
  margin-bottom: 6px;
}
.section-desc {
  font-size: 13px;
  color: #999;
  text-align: center;
  margin-bottom: 24px;
}
.applications-card {
  background: #fff;
  border: 1px solid #f0ece8;
  border-radius: 8px;
  padding: 20px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
