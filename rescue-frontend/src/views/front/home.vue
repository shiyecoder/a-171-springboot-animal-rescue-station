<template>
  <!-- 前台首页 - 包含英雄横幅、公告、最新动物、求助信息和统计 -->
  <div class="home-page">
    <!-- 英雄横幅区域 -->
    <section class="hero-banner">
      <div class="hero-content">
        <h1 class="hero-title">流浪动物救助驿站</h1>
        <p class="hero-subtitle">给每一个流浪的生命一个温暖的家</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" round @click="$router.push('/animals')">
            <el-icon><Search /></el-icon>浏览动物
          </el-button>
          <el-button size="large" round class="btn-outline" @click="scrollToAbout">
            <el-icon><InfoFilled /></el-icon>了解更多
          </el-button>
        </div>
      </div>
      <!-- 装饰波浪 -->
      <div class="hero-wave">
        <svg viewBox="0 0 1440 120" preserveAspectRatio="none">
          <path d="M0,64 C360,120 720,0 1440,64 L1440,120 L0,120 Z" fill="#F5F7FA"/>
        </svg>
      </div>
    </section>

    <!-- 最新公告区域 -->
    <section class="section notice-section">
      <div class="section-container">
        <div class="section-header">
          <h2 class="section-title">
            <el-icon><Bell /></el-icon> 最新公告
          </h2>
        </div>
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" v-for="item in noticeList" :key="item.id">
            <el-card shadow="hover" class="notice-card">
              <template #header>
                <div class="notice-card-header">
                  <el-icon class="notice-icon"><Notification /></el-icon>
                  <span class="notice-title">{{ item.title }}</span>
                </div>
              </template>
              <p class="notice-content">{{ item.content }}</p>
              <div class="notice-time">
                <el-icon><Clock /></el-icon>
                {{ formatTime(item.createTime) }}
              </div>
            </el-card>
          </el-col>
        </el-row>
        <!-- 无公告提示 -->
        <el-empty v-if="noticeList.length === 0" description="暂无公告" />
      </div>
    </section>

    <!-- 最新待领养动物区域 -->
    <section class="section animals-section" id="about">
      <div class="section-container">
        <div class="section-header">
          <h2 class="section-title">
            <el-icon><Sunny /></el-icon> 最新待领养动物
          </h2>
          <el-button text type="primary" @click="$router.push('/animals')">
            查看全部 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <el-row :gutter="20">
          <el-col :xs="12" :sm="8" :md="6" v-for="animal in animalList" :key="animal.id">
            <el-card shadow="hover" class="animal-card" @click="$router.push(`/animal/${animal.id}`)">
              <div class="animal-img-wrap">
                <img
                  :src="getImageUrl(animal.image)"
                  :alt="animal.animalName"
                  class="animal-img"
                />
                <el-tag class="animal-status-tag" type="success" size="small">待领养</el-tag>
              </div>
              <div class="animal-info">
                <h3 class="animal-name">{{ animal.animalName }}</h3>
                <p class="animal-breed">{{ animal.breed || '未知品种' }}</p>
                <p class="animal-age">
                  <el-icon><Calendar /></el-icon>
                  {{ animal.age ? animal.age + '岁' : '年龄未知' }}
                </p>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-if="animalList.length === 0" description="暂无待领养动物" />
      </div>
    </section>

    <!-- 最新求助信息区域 -->
    <section class="section help-section">
      <div class="section-container">
        <div class="section-header">
          <h2 class="section-title">
            <el-icon><ChatLineSquare /></el-icon> 最新求助信息
          </h2>
          <el-button text type="primary" @click="$router.push('/help-list')">
            查看全部 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" v-for="item in helpList" :key="item.id">
            <el-card shadow="hover" class="help-card">
              <div class="help-card-body">
                <div class="help-info">
                  <h3 class="help-title">{{ item.title }}</h3>
                  <p class="help-address">
                    <el-icon><Location /></el-icon> {{ item.location || '未知地点' }}
                  </p>
                  <p class="help-time">
                    <el-icon><Clock /></el-icon> {{ formatTime(item.createTime) }}
                  </p>
                </div>
                <el-tag :type="item.status === 1 ? 'success' : 'warning'" size="small">
                  {{ item.status === 1 ? '已解决' : '未解决' }}
                </el-tag>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-if="helpList.length === 0" description="暂无求助信息" />
      </div>
    </section>

    <!-- 统计数据区域 -->
    <section class="section stats-section">
      <div class="section-container">
        <el-row :gutter="30">
          <el-col :xs="12" :sm="6" v-for="(stat, idx) in stats" :key="idx">
            <div class="stat-item">
              <el-icon class="stat-icon" :size="40"><component :is="stat.icon" /></el-icon>
              <div class="stat-number">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>
  </div>
</template>

<script setup>
/**
 * 前台首页组件
 * 展示英雄横幅、最新公告、待领养动物、求助信息和统计数据
 */
import { ref, onMounted, markRaw } from 'vue'
import { getPublishedNotices, getLatestAnimals, getLatestHelps } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat'
import { FirstAidKit, House, User, Present } from '@element-plus/icons-vue'

// 公告列表
const noticeList = ref([])
// 动物列表
const animalList = ref([])
// 求助列表
const helpList = ref([])

// 统计数据（展示占位数据）
const stats = ref([
  { icon: markRaw(FirstAidKit), value: '500+', label: '已救助动物' },
  { icon: markRaw(House), value: '300+', label: '成功领养' },
  { icon: markRaw(User), value: '200+', label: '志愿者' },
  { icon: markRaw(Present), value: '100+', label: '爱心捐赠' }
])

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
 * 滚动到了解更多区域
 */
function scrollToAbout() {
  const el = document.getElementById('about')
  if (el) {
    el.scrollIntoView({ behavior: 'smooth' })
  }
}

/**
 * 加载首页数据
 */
async function loadData() {
  try {
    const noticeRes = await getPublishedNotices(5)
    console.log('公告接口返回:', noticeRes)
    noticeList.value = noticeRes.data || []
  } catch (err) {
    console.error('公告加载失败:', err)
  }
  try {
    const animalRes = await getLatestAnimals(8)
    animalList.value = animalRes.data || []
  } catch (err) {
    console.error('动物数据加载失败:', err)
  }
  try {
    const helpRes = await getLatestHelps(4)
    helpList.value = helpRes.data || []
  } catch (err) {
    console.error('求助数据加载失败:', err)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* ===== 英雄横幅 ===== */
.hero-banner {
  position: relative;
  background: linear-gradient(135deg, #1B3A5C 0%, #2196F3 100%);
  padding: 100px 20px 120px;
  text-align: center;
  overflow: hidden;
}

.hero-banner::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.05) 0%, transparent 70%);
  animation: heroShimmer 15s ease-in-out infinite;
}

@keyframes heroShimmer {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(5%, 3%); }
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 800px;
  margin: 0 auto;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 16px;
  letter-spacing: 4px;
}

.hero-subtitle {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 40px;
  letter-spacing: 2px;
}

.hero-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.hero-actions .el-button--primary {
  background-color: #fff;
  color: #1B3A5C;
  border-color: #fff;
  font-weight: 600;
  padding: 12px 32px;
}

.hero-actions .el-button--primary:hover {
  background-color: rgba(255, 255, 255, 0.9);
}

.btn-outline {
  background: transparent !important;
  color: #fff !important;
  border: 2px solid rgba(255, 255, 255, 0.6) !important;
  font-weight: 600;
  padding: 12px 32px;
}

.btn-outline:hover {
  border-color: #fff !important;
  background: rgba(255, 255, 255, 0.1) !important;
}

.hero-wave {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  line-height: 0;
}

.hero-wave svg {
  width: 100%;
  height: 80px;
}

/* ===== 通用区域样式 ===== */
.section {
  padding: 60px 20px;
}

.section-container {
  max-width: 1200px;
  margin: 0 auto;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #1B3A5C;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* ===== 公告区域 ===== */
.notice-section {
  background-color: #F5F7FA;
}

.notice-card {
  margin-bottom: 20px;
  border-radius: 12px;
  transition: transform 0.3s;
}

.notice-card:hover {
  transform: translateY(-4px);
}

.notice-card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #1B3A5C;
}

.notice-icon {
  color: #2196F3;
}

.notice-title {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-content {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 12px;
}

.notice-time {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
}

/* ===== 动物区域 ===== */
.animals-section {
  background-color: #fff;
}

.animal-card {
  margin-bottom: 20px;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.animal-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 24px rgba(27, 58, 92, 0.12);
}

.animal-card :deep(.el-card__body) {
  padding: 0;
}

.animal-img-wrap {
  position: relative;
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

.animal-status-tag {
  position: absolute;
  top: 10px;
  right: 10px;
}

.animal-info {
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
}

/* ===== 求助区域 ===== */
.help-section {
  background-color: #F5F7FA;
}

.help-card {
  margin-bottom: 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: transform 0.3s;
}

.help-card:hover {
  transform: translateY(-4px);
}

.help-card-body {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.help-info {
  flex: 1;
  min-width: 0;
}

.help-title {
  font-size: 16px;
  font-weight: 600;
  color: #1B3A5C;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.help-address,
.help-time {
  font-size: 13px;
  color: #888;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 4px;
}

/* ===== 统计区域 ===== */
.stats-section {
  background: linear-gradient(135deg, #1B3A5C 0%, #2196F3 100%);
  padding: 80px 20px;
}

.stat-item {
  text-align: center;
  padding: 30px 0;
}

.stat-icon {
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 16px;
}

.stat-number {
  font-size: 36px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.75);
}

/* ===== 响应式适配 ===== */
@media (max-width: 768px) {
  .hero-title {
    font-size: 32px;
  }

  .hero-subtitle {
    font-size: 16px;
  }

  .hero-banner {
    padding: 60px 20px 80px;
  }

  .section {
    padding: 40px 16px;
  }

  .section-title {
    font-size: 20px;
  }

  .stat-number {
    font-size: 28px;
  }

  .hero-actions {
    flex-direction: column;
    align-items: center;
  }
}
</style>
