<template>
  <!-- 动物浏览页 - 筛选+网格展示 -->
  <div class="animals-page">
    <div class="page-container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">动物浏览</h1>
        <p class="page-desc">在这里寻找您的新伙伴，给它一个温暖的家</p>
      </div>

      <!-- 筛选栏 -->
      <el-card class="filter-card" shadow="never">
        <el-row :gutter="16" align="middle">
          <el-col :xs="24" :sm="6" :md="5">
            <el-select
              v-model="queryParams.categoryId"
              placeholder="动物分类"
              clearable
              style="width: 100%"
              @change="handleSearch"
            >
              <el-option
                v-for="cat in categoryList"
                :key="cat.id"
                :label="cat.categoryName"
                :value="cat.id"
              />
            </el-select>
          </el-col>
          <el-col :xs="12" :sm="6" :md="5">
            <el-select
              v-model="queryParams.healthStatus"
              placeholder="健康状态"
              clearable
              style="width: 100%"
              @change="handleSearch"
            >
              <el-option label="健康" :value="0" />
              <el-option label="受伤" :value="1" />
              <el-option label="生病" :value="2" />
              <el-option label="康复中" :value="3" />
            </el-select>
          </el-col>
          <el-col :xs="12" :sm="6" :md="5">
            <el-select
              v-model="queryParams.adoptStatus"
              placeholder="领养状态"
              clearable
              style="width: 100%"
              @change="handleSearch"
            >
              <el-option label="待领养" :value="0" />
              <el-option label="已领养" :value="1" />
              <el-option label="不可领养" :value="2" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="6" :md="9">
            <el-input
              v-model="queryParams.keyword"
              placeholder="搜索动物名称/品种"
              clearable
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button :icon="Search" @click="handleSearch" />
              </template>
            </el-input>
          </el-col>
        </el-row>
      </el-card>

      <!-- 动物列表网格 -->
      <el-row :gutter="20" class="animal-grid" v-loading="loading">
        <el-col :xs="12" :sm="8" :md="6" v-for="animal in animalList" :key="animal.id">
          <el-card shadow="hover" class="animal-card" @click="goDetail(animal.id)">
            <div class="animal-img-wrap">
              <img :src="getImageUrl(animal.image)" :alt="animal.animalName" class="animal-img" />
            </div>
            <div class="animal-body">
              <h3 class="animal-name">{{ animal.animalName }}</h3>
              <p class="animal-breed">{{ animal.breed || '未知品种' }}</p>
              <p class="animal-age">
                <el-icon><Calendar /></el-icon>
                {{ animal.age ? animal.age + '岁' : '年龄未知' }}
              </p>
              <div class="animal-tags">
                <el-tag size="small" :type="healthTagType(animal.healthStatus)">
                  {{ healthLabel(animal.healthStatus) }}
                </el-tag>
                <el-tag size="small" :type="adoptionTagType(animal.adoptStatus)">
                  {{ adoptionLabel(animal.adoptStatus) }}
                </el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 无数据 -->
      <el-empty v-if="!loading && animalList.length === 0" description="暂无符合条件的动物" />

      <!-- 分页 -->
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[8, 12, 16, 24]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 动物浏览页组件
 * 包含筛选条件和动物网格展示，支持分类/状态/关键词搜索
 */
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAnimalList, getAllCategories } from '@/api/index.js'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()

// 加载状态
const loading = ref(false)
// 动物列表
const animalList = ref([])
// 分类列表
const categoryList = ref([])
// 总数
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 12,
  categoryId: undefined,
  healthStatus: undefined,
  adoptStatus: undefined,
  keyword: ''
})

/**
 * 获取图片完整URL
 */
function getImageUrl(path) {
  if (!path) return 'https://via.placeholder.com/300x200?text=暂无图片'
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
 * 跳转动物详情
 */
function goDetail(id) {
  router.push(`/animal/${id}`)
}

/**
 * 搜索按钮处理
 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/**
 * 加载动物数据
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getAnimalList(queryParams)
    animalList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    console.error('加载动物列表失败:', err)
  } finally {
    loading.value = false
  }
}

/**
 * 加载分类列表
 */
async function loadCategories() {
  try {
    const res = await getAllCategories()
    categoryList.value = res.data || []
  } catch (err) {
    console.error('加载分类失败:', err)
  }
}

onMounted(() => {
  loadCategories()
  loadData()
})
</script>

<style scoped>
/* ===== 页面容器 ===== */
.animals-page {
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

/* ===== 动物网格 ===== */
.animal-grid {
  min-height: 200px;
}

.animal-card {
  margin-bottom: 20px;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  border: none;
}

.animal-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 24px rgba(27, 58, 92, 0.12);
}

.animal-card :deep(.el-card__body) {
  padding: 0;
}

.animal-img-wrap {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.animal-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s;
}

.animal-card:hover .animal-img {
  transform: scale(1.05);
}

.animal-body {
  padding: 14px;
}

.animal-name {
  font-size: 16px;
  font-weight: 600;
  color: #1B3A5C;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.animal-breed {
  font-size: 13px;
  color: #888;
  margin-bottom: 4px;
}

.animal-age {
  font-size: 13px;
  color: #888;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 8px;
}

.animal-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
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

  .animal-img-wrap {
    height: 150px;
  }

  .page-header {
    padding: 24px 0 16px;
  }
}
</style>
