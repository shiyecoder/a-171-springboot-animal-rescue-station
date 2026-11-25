<template>
  <div class="donate-page">
    <div class="page-inner">
      <!-- 捐赠横幅 -->
      <div class="donate-banner">
        <h1 class="banner-title">爱心捐赠</h1>
        <p class="banner-desc">您的每一份善意，都是流浪动物生命中的一束光。<br>所有捐赠将用于动物救助、医疗和日常照护。</p>
        <div class="total-amount">
          <span class="total-label">累计爱心捐赠</span>
          <span class="total-value">¥{{ donationTotal }}</span>
        </div>
        <el-button size="large" class="donate-btn" @click="handleDonate">我要捐赠</el-button>
      </div>

      <!-- 捐赠记录列表 -->
      <div class="records-section">
        <h2 class="section-title">捐赠记录</h2>
        <p class="section-desc">感谢每一位爱心人士的慷慨奉献</p>

        <div class="records-list" v-loading="loading">
          <template v-if="donationList.length > 0">
            <div class="record-grid">
              <div class="record-card" v-for="item in donationList" :key="item.id">
                <div class="record-header">
                  <div class="record-avatar">{{ (item.donorName || '匿名')[0] }}</div>
                  <div class="record-user">
                    <span class="record-name">{{ item.donorName || '匿名爱心人士' }}</span>
                    <span class="record-time">{{ formatTime(item.donationTime) }}</span>
                  </div>
                  <span class="record-amount">¥{{ item.amount }}</span>
                </div>
                <p class="record-desc" v-if="item.description">{{ item.description }}</p>
              </div>
            </div>
          </template>
          <el-empty v-else-if="!loading" description="暂无捐赠记录，成为第一个爱心捐赠者吧" />
        </div>

        <div class="pagination-wrap" v-if="total > 0">
          <el-pagination
            v-model:current-page="queryParams.pageNum"
            v-model:page-size="queryParams.pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next"
            @size-change="loadData"
            @current-change="loadData"
            background
          />
        </div>
      </div>
    </div>

    <!-- 捐赠对话框 -->
    <el-dialog v-model="donateDialogVisible" title="爱心捐赠" width="480px" destroy-on-close>
      <el-form ref="donateFormRef" :model="donateForm" :rules="donateRules" label-width="90px">
        <el-form-item label="捐赠者" prop="donorName">
          <el-input v-model="donateForm.donorName" placeholder="请输入您的名字" />
        </el-form-item>
        <el-form-item label="捐赠金额" prop="amount">
          <el-input-number
            v-model="donateForm.amount"
            :min="1"
            :max="999999"
            :precision="2"
            controls-position="right"
            style="width: 200px"
          />
          <span style="margin-left: 8px; color: #999">元</span>
        </el-form-item>
        <el-form-item label="留言" prop="description">
          <el-input v-model="donateForm.description" type="textarea" :rows="3" placeholder="写下您的祝福（选填）" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="donateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitDonate" :loading="submitLoading">确认捐赠</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPortalDonations, getDonationSumTotal, saveDonation } from '../../api/index.js'
import { formatTime } from '../../utils/time'
import { useUserStore } from '../../store'

const router = useRouter()
const userStore = useUserStore()

const donationTotal = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})
const total = ref(0)
const donationList = ref([])
const loading = ref(false)

const donateDialogVisible = ref(false)
const donateFormRef = ref(null)
const submitLoading = ref(false)
const donateForm = reactive({
  donorName: '',
  amount: 100,
  description: ''
})

const donateRules = {
  donorName: [{ required: true, message: '请输入捐赠者名字', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入捐赠金额', trigger: 'blur' }]
}

const loadTotal = async () => {
  try {
    const res = await getDonationSumTotal()
    if (res.code === 200) {
      donationTotal.value = res.data || 0
    }
  } catch (e) {
    console.error('加载捐赠总额失败', e)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPortalDonations(queryParams)
    if (res.code === 200) {
      donationList.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载捐赠记录失败', e)
  } finally {
    loading.value = false
  }
}

const handleDonate = () => {
  if (!userStore.userInfo) {
    ElMessage.warning('请先登录后再进行捐赠')
    router.push('/login')
    return
  }
  donateForm.donorName = userStore.userInfo.nickname || userStore.userInfo.username || ''
  donateForm.amount = 100
  donateForm.description = ''
  donateDialogVisible.value = true
}

const handleSubmitDonate = async () => {
  if (!donateFormRef.value) return
  await donateFormRef.value.validate()
  submitLoading.value = true
  try {
    const res = await saveDonation({
      ...donateForm,
      userId: userStore.userInfo.id
    })
    if (res.code === 200) {
      ElMessage.success('捐赠成功，感谢您的爱心！')
      donateDialogVisible.value = false
      loadTotal()
      loadData()
    } else {
      ElMessage.error(res.message || '捐赠失败')
    }
  } catch (e) {
    ElMessage.error('捐赠失败，请稍后重试')
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadTotal()
  loadData()
})
</script>

<style scoped>
.donate-page {
  min-height: calc(100vh - 64px);
  background: #faf8f5;
}
.page-inner {
  max-width: 1200px;
  margin: 0 auto;
}

.donate-banner {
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
  line-height: 1.7;
  margin-bottom: 24px;
}
.total-amount {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24px;
}
.total-label {
  font-size: 13px;
  color: #aaa;
  margin-bottom: 4px;
}
.total-value {
  font-size: 36px;
  font-weight: 700;
  color: #d08c60;
}
.donate-btn {
  background: #d08c60;
  border-color: #d08c60;
  color: #fff;
  border-radius: 6px;
  padding: 10px 36px;
  font-size: 15px;
}
.donate-btn:hover {
  background: #c07a50;
  border-color: #c07a50;
  color: #fff;
}

.records-section {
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
  margin-bottom: 28px;
}

.record-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
}
.record-card {
  background: #fff;
  border: 1px solid #f0ece8;
  border-radius: 8px;
  padding: 16px;
}
.record-header {
  display: flex;
  align-items: center;
  gap: 10px;
}
.record-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #f5ebe0;
  color: #d08c60;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}
.record-user {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}
.record-name {
  font-size: 14px;
  font-weight: 500;
  color: #3d3d3d;
}
.record-time {
  font-size: 11px;
  color: #bbb;
}
.record-amount {
  font-size: 18px;
  font-weight: 700;
  color: #d08c60;
}
.record-desc {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #f5f0eb;
  font-size: 13px;
  color: #888;
  line-height: 1.5;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}
</style>
