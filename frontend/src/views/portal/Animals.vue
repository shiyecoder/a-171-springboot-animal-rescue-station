<template>
  <div class="animals-page">
    <div class="page-inner">
      <div class="page-header">
        <h1 class="page-title">动物浏览</h1>
        <p class="page-desc">在这里找到你的命中注定</p>
      </div>

      <!-- 筛选栏 -->
      <div class="filter-bar">
        <el-form :inline="true" :model="queryParams">
          <el-form-item label="分类">
            <el-select v-model="queryParams.categoryId" placeholder="全部分类" clearable style="width: 160px">
              <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 140px">
              <el-option label="待救助" :value="1" />
              <el-option label="救助中" :value="2" />
              <el-option label="待领养" :value="3" />
              <el-option label="已领养" :value="4" />
            </el-select>
          </el-form-item>
          <el-form-item label="关键词">
            <el-input v-model="queryParams.name" placeholder="搜索动物名称" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="btn-search" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 动物卡片网格 -->
      <div class="animals-grid" v-loading="loading">
        <el-row :gutter="20" v-if="animalList.length > 0">
          <el-col :span="6" v-for="animal in animalList" :key="animal.id">
            <div class="animal-card" @click="router.push(`/animals/${animal.id}`)">
              <div class="animal-img-wrap">
                <el-image :src="animal.image" fit="cover" class="animal-img">
                  <template #error>
                    <div class="image-placeholder">
                      <el-icon :size="36"><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
                <span class="status-tag" :class="'status-' + animal.status">
                  {{ statusMap[animal.status] }}
                </span>
              </div>
              <div class="animal-info">
                <h3 class="animal-name">{{ animal.name }}</h3>
                <p class="animal-category">{{ animal.categoryName || '未知品种' }}</p>
                <div class="animal-meta">
                  <span class="meta-item">{{ genderMap[animal.gender] || '未知' }}</span>
                  <span class="meta-item" v-if="animal.age">· {{ animal.age }}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
        <el-empty v-else-if="!loading" description="暂无符合条件的动物" />
      </div>

      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[8, 12, 16, 24]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
          background
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPortalAnimals, getPortalCategories } from '../../api/index.js'

const router = useRouter()

const genderMap = { 0: '未知', 1: '公', 2: '母' }
const statusMap = { 1: '待救助', 2: '救助中', 3: '待领养', 4: '已领养' }

const queryParams = reactive({
  pageNum: 1,
  pageSize: 8,
  categoryId: undefined,
  status: undefined,
  name: ''
})
const total = ref(0)
const animalList = ref([])
const loading = ref(false)
const categoryList = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPortalAnimals(queryParams)
    if (res.code === 200) {
      animalList.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载动物列表失败', e)
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    const res = await getPortalCategories()
    if (res.code === 200) {
      categoryList.value = res.data || []
    }
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.categoryId = undefined
  queryParams.status = undefined
  queryParams.name = ''
  queryParams.pageNum = 1
  loadData()
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style scoped>
.animals-page {
  min-height: calc(100vh - 64px);
  background: #faf8f5;
  padding: 36px 20px;
}
.page-inner {
  max-width: 1200px;
  margin: 0 auto;
}
.page-header {
  text-align: center;
  margin-bottom: 28px;
}
.page-title {
  font-size: 26px;
  font-weight: 600;
  color: #3d3d3d;
  margin-bottom: 6px;
}
.page-desc {
  font-size: 14px;
  color: #999;
}

.filter-bar {
  background: #fff;
  border: 1px solid #f0ece8;
  border-radius: 8px;
  padding: 16px 20px 4px;
  margin-bottom: 24px;
}
.btn-search {
  background: #d08c60;
  border-color: #d08c60;
}
.btn-search:hover {
  background: #c07a50;
  border-color: #c07a50;
}

.animal-card {
  cursor: pointer;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
  border: 1px solid #f0ece8;
  margin-bottom: 20px;
  transition: box-shadow 0.2s;
}
.animal-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}
.animal-img-wrap {
  position: relative;
  height: 200px;
  overflow: hidden;
}
.animal-img {
  width: 100%;
  height: 100%;
}
.image-placeholder {
  width: 100%;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0ece8;
  color: #ccc;
}
.status-tag {
  position: absolute;
  top: 8px;
  right: 8px;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
  color: #fff;
  background: #d08c60;
}
.status-tag.status-1 { background: #aaa; }
.status-tag.status-2 { background: #e6a23c; }
.status-tag.status-3 { background: #d08c60; }
.status-tag.status-4 { background: #67c23a; }
.animal-info {
  padding: 14px;
}
.animal-name {
  font-size: 15px;
  font-weight: 600;
  color: #3d3d3d;
  margin-bottom: 4px;
}
.animal-category {
  font-size: 12px;
  color: #999;
  margin-bottom: 6px;
}
.animal-meta {
  display: flex;
  gap: 4px;
  font-size: 12px;
  color: #bbb;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}
</style>
