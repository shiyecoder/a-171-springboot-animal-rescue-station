<template>
  <!-- 爱心捐赠页 - 捐赠表单和公开捐赠列表 -->
  <div class="donate-page">
    <div class="page-container">
      <!-- 捐赠横幅 -->
      <section class="donate-banner">
        <div class="banner-content">
          <el-icon :size="48" class="banner-icon"><Present /></el-icon>
          <h1 class="banner-title">爱心捐赠</h1>
          <p class="banner-desc">您的每一份爱心，都将为流浪动物带来温暖与希望</p>
        </div>
      </section>

      <!-- 捐赠表单 -->
      <el-card class="donate-form-card" shadow="never">
        <template #header>
          <div class="card-header">
            <el-icon :size="20"><EditPen /></el-icon>
            <h2>提交捐赠</h2>
          </div>
        </template>

        <el-form
          ref="formRef"
          :model="donateForm"
          :rules="donateRules"
          label-width="100px"
          label-position="right"
          class="donate-form"
        >
          <el-row :gutter="24">
            <el-col :xs="24" :sm="12">
              <el-form-item label="捐赠人姓名" prop="donorName">
                <el-input v-model="donateForm.donorName" placeholder="请输入您的姓名" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="捐赠类型" prop="donationType">
            <el-radio-group v-model="donateForm.donationType">
              <el-radio :label="0">资金捐赠</el-radio>
              <el-radio :label="1">物资捐赠</el-radio>
            </el-radio-group>
          </el-form-item>

          <!-- 资金捐赠 - 显示金额 -->
          <el-form-item
            v-if="donateForm.donationType === 0"
            label="捐赠金额"
            prop="amount"
          >
            <el-input-number
              v-model="donateForm.amount"
              :min="1"
              :max="999999"
              :precision="2"
              :step="10"
              placeholder="请输入金额"
              style="width: 220px"
            />
            <span class="amount-unit">元</span>
          </el-form-item>

          <!-- 物资捐赠 - 显示物资描述 -->
          <el-form-item
            v-if="donateForm.donationType === 1"
            label="物资描述"
            prop="goodsDesc"
          >
            <el-input
              v-model="donateForm.goodsDesc"
              type="textarea"
              :rows="3"
              placeholder="请描述捐赠物资的种类、数量等信息..."
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="备注说明">
            <el-input
              v-model="donateForm.remark"
              type="textarea"
              :rows="3"
              placeholder="如有特殊说明可填写（选填）"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
              <el-icon><Check /></el-icon> 提交捐赠
            </el-button>
            <el-button size="large" @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 公开捐赠列表 -->
      <el-card class="donation-list-card" shadow="never">
        <template #header>
          <div class="card-header">
            <el-icon :size="20"><List /></el-icon>
            <h2>爱心捐赠榜</h2>
          </div>
        </template>

        <el-table
          :data="donationList"
          v-loading="listLoading"
          stripe
          class="donation-table"
          empty-text="暂无捐赠记录"
        >
          <el-table-column label="捐赠人" min-width="120">
            <template #default="{ row }">
              {{ maskName(row.donorName) }}
            </template>
          </el-table-column>
          <el-table-column label="捐赠类型" width="120">
            <template #default="{ row }">
              <el-tag :type="row.donationType === 0 ? 'success' : 'primary'" size="small">
                {{ row.donationType === 0 ? '资金' : '物资' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="金额/描述" min-width="150">
            <template #default="{ row }">
              <span v-if="row.donationType === 0" class="amount-text">¥{{ row.amount }}</span>
              <span v-else>{{ row.goodsDesc || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrap" v-if="total > 0">
          <el-pagination
            v-model:current-page="listParams.pageNum"
            v-model:page-size="listParams.pageSize"
            :total="total"
            :page-sizes="[10, 20, 30]"
            layout="total, sizes, prev, pager, next"
            background
            small
            @size-change="loadDonations"
            @current-change="loadDonations"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
/**
 * 爱心捐赠页组件
 * 提供捐赠表单和公开捐赠记录查看
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { addDonation, getPublicDonations } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat'

// 提交状态
const submitting = ref(false)
// 列表加载状态
const listLoading = ref(false)
// 捐赠列表
const donationList = ref([])
// 总数
const total = ref(0)
// 表单引用
const formRef = ref(null)

// 捐赠表单
const donateForm = reactive({
  donorName: '',
  donationType: 0,
  amount: undefined,
  goodsDesc: '',
  remark: ''
})

// 列表查询参数
const listParams = reactive({
  pageNum: 1,
  pageSize: 10
})

// 表单验证规则
const donateRules = {
  donorName: [
    { required: true, message: '请输入您的姓名', trigger: 'blur' }
  ],
  donationType: [
    { required: true, message: '请选择捐赠类型', trigger: 'change' }
  ],
  amount: [
    { required: true, message: '请输入捐赠金额', trigger: 'blur' }
  ],
  goodsDesc: [
    { required: true, message: '请描述捐赠物资', trigger: 'blur' }
  ]
}

/**
 * 姓名脱敏处理（隐私保护）
 */
function maskName(name) {
  if (!name) return '匿名'
  if (name.length <= 1) return name + '**'
  return name[0] + '*'.repeat(name.length - 1)
}

/**
 * 提交捐赠
 */
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await addDonation(donateForm)
    ElMessage.success('捐赠提交成功，感谢您的爱心！')
    resetForm()
    loadDonations()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '提交失败，请重试')
  } finally {
    submitting.value = false
  }
}

/**
 * 重置表单
 */
function resetForm() {
  formRef.value?.resetFields()
  donateForm.donationType = 0
  donateForm.amount = undefined
  donateForm.goodsDesc = ''
  donateForm.remark = ''
}

/**
 * 加载公开捐赠列表
 */
async function loadDonations() {
  listLoading.value = true
  try {
    const res = await getPublicDonations(listParams)
    donationList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('加载捐赠列表失败:', err)
  } finally {
    listLoading.value = false
  }
}

onMounted(() => {
  loadDonations()
})
</script>

<style scoped>
/* ===== 页面容器 ===== */
.donate-page {
  background-color: #F5F7FA;
  min-height: 100vh;
  padding-bottom: 40px;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* ===== 捐赠横幅 ===== */
.donate-banner {
  background: linear-gradient(135deg, #1B3A5C 0%, #2196F3 100%);
  border-radius: 16px;
  padding: 50px 30px;
  text-align: center;
  margin-top: 30px;
  margin-bottom: 30px;
}

.banner-icon {
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 16px;
}

.banner-title {
  font-size: 32px;
  color: #fff;
  font-weight: 700;
  margin-bottom: 12px;
}

.banner-desc {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.8);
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

/* ===== 捐赠表单卡片 ===== */
.donate-form-card {
  border-radius: 16px;
  border: none;
  margin-bottom: 30px;
}

.donate-form {
  max-width: 700px;
}

.amount-unit {
  margin-left: 8px;
  color: #666;
  font-size: 14px;
}

.amount-text {
  color: #e74c3c;
  font-weight: 600;
  font-size: 15px;
}

/* ===== 捐赠列表卡片 ===== */
.donation-list-card {
  border-radius: 16px;
  border: none;
  margin-bottom: 30px;
}

.donation-table {
  border-radius: 8px;
}

/* ===== 分页 ===== */
.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 20px 0 0;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .donate-banner {
    padding: 30px 20px;
    margin-top: 16px;
  }

  .banner-title {
    font-size: 24px;
  }

  .donate-form {
    max-width: 100%;
  }
}
</style>
