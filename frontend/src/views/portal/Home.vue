<template>
  <div class="home-page">
    <!-- 顶部横幅 -->
    <section class="hero-banner">
      <div class="hero-overlay"></div>
      <div class="hero-content">
        <h1 class="hero-title">让每一个生命都被温柔以待</h1>
        <p class="hero-subtitle">
          我们致力于救助流浪动物，为它们寻找温暖的家。<br>
          每一次领养，都是一段新生活的开始。
        </p>
        <div class="hero-actions">
          <el-button size="large" class="btn-browse" @click="router.push('/animals')">浏览动物</el-button>
          <el-button size="large" class="btn-adopt" @click="router.push('/animals')">我要领养</el-button>
        </div>
      </div>
    </section>

    <!-- 统计数据 -->
    <section class="stats-section">
      <div class="section-inner">
        <div class="stats-grid">
          <div class="stat-card" v-for="(stat, index) in statsList" :key="index">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 最新待领养动物 -->
    <section class="animals-section">
      <div class="section-inner">
        <div class="section-header">
          <h2 class="section-title">等待领养的小伙伴</h2>
          <p class="section-desc">它们正在等待一个温暖的家</p>
        </div>
        <el-row :gutter="20" v-loading="animalsLoading">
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
                <span class="animal-status-tag" :class="'status-' + animal.status">
                  {{ statusMap[animal.status] }}
                </span>
              </div>
              <div class="animal-info">
                <h3 class="animal-name">{{ animal.name }}</h3>
                <p class="animal-breed">{{ animal.categoryName || '未知品种' }}</p>
                <div class="animal-meta">
                  <span>{{ genderMap[animal.gender] || '未知' }}</span>
                  <span v-if="animal.age">· {{ animal.age }}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
        <div class="section-more" v-if="animalList.length > 0">
          <el-button text class="more-btn" @click="router.push('/animals')">
            查看更多 →
          </el-button>
        </div>
      </div>
    </section>

    <!-- 最新公告 -->
    <section class="notices-section">
      <div class="section-inner">
        <div class="section-header">
          <h2 class="section-title">最新公告</h2>
          <p class="section-desc">了解驿站的最新动态</p>
        </div>
        <div class="notices-list" v-loading="noticesLoading">
          <div v-if="noticeList.length > 0" class="notice-items">
            <div class="notice-item" v-for="notice in noticeList" :key="notice.id">
              <div class="notice-date">{{ formatTime(notice.createTime) }}</div>
              <div class="notice-body">
                <h4 class="notice-title">{{ notice.title }}</h4>
                <p class="notice-content">{{ notice.content }}</p>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无公告" />
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPortalStats, getPortalAnimals, getPortalNotices } from '../../api/index.js'
import { formatTime } from '../../utils/time'

const router = useRouter()

const genderMap = { 0: '未知', 1: '公', 2: '母' }
const statusMap = { 1: '待救助', 2: '救助中', 3: '待领养', 4: '已领养' }

const statsList = reactive([
  { label: '已救助动物', value: '0 只' },
  { label: '成功领养', value: '0 只' },
  { label: '爱心志愿者', value: '0 人' },
  { label: '累计捐赠', value: '¥0' }
])

const animalList = ref([])
const animalsLoading = ref(false)
const noticeList = ref([])
const noticesLoading = ref(false)

const loadStats = async () => {
  try {
    const res = await getPortalStats()
    if (res.code === 200) {
      const data = res.data || {}
      statsList[0].value = `${data.rescueTotal || 0} 只`
      statsList[1].value = `${data.adoptionTotal || 0} 只`
      statsList[2].value = `${data.volunteerTotal || 0} 人`
      statsList[3].value = `¥${data.donationTotal || 0}`
    }
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
}

const loadAnimals = async () => {
  animalsLoading.value = true
  try {
    const res = await getPortalAnimals({ pageNum: 1, pageSize: 4, status: 3 })
    if (res.code === 200) {
      animalList.value = res.data?.records || []
    }
  } catch (e) {
    console.error('加载动物列表失败', e)
  } finally {
    animalsLoading.value = false
  }
}

const loadNotices = async () => {
  noticesLoading.value = true
  try {
    const res = await getPortalNotices({ pageNum: 1, pageSize: 5 })
    if (res.code === 200) {
      noticeList.value = res.data?.records || []
    }
  } catch (e) {
    console.error('加载公告失败', e)
  } finally {
    noticesLoading.value = false
  }
}

onMounted(() => {
  loadStats()
  loadAnimals()
  loadNotices()
})
</script>

<style scoped>
/* 横幅 */
.hero-banner {
  position: relative;
  height: 420px;
  background: url('../../assets/login-bg.jpg') no-repeat center center / cover;
  display: flex;
  align-items: center;
  justify-content: center;
}
.hero-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
}
.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 600px;
  padding: 0 20px;
}
.hero-title {
  font-size: 34px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 16px;
  letter-spacing: 1px;
}
.hero-subtitle {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.85);
  line-height: 1.8;
  margin-bottom: 28px;
}
.hero-actions {
  display: flex;
  gap: 14px;
  justify-content: center;
}
.btn-browse {
  background: #d08c60;
  border-color: #d08c60;
  color: #fff;
  border-radius: 6px;
  padding: 10px 28px;
  font-size: 15px;
}
.btn-browse:hover {
  background: #c07a50;
  border-color: #c07a50;
  color: #fff;
}
.btn-adopt {
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.6);
  color: #fff;
  border-radius: 6px;
  padding: 10px 28px;
  font-size: 15px;
}
.btn-adopt:hover {
  background: rgba(255, 255, 255, 0.15);
  border-color: #fff;
  color: #fff;
}

/* 通用 */
.section-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}
.section-header {
  text-align: center;
  margin-bottom: 32px;
}
.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #3d3d3d;
  margin-bottom: 6px;
}
.section-desc {
  font-size: 14px;
  color: #999;
}

/* 统计 */
.stats-section {
  padding: 40px 20px;
  background: #fff;
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}
.stat-card {
  text-align: center;
  padding: 24px 16px;
  border: 1px solid #f0ece8;
  border-radius: 8px;
  background: #fdfbf9;
}
.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #d08c60;
  margin-bottom: 6px;
}
.stat-label {
  font-size: 13px;
  color: #888;
}

/* 动物列表 */
.animals-section {
  padding: 48px 20px;
  background: #faf8f5;
}
.animal-card {
  cursor: pointer;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
  border: 1px solid #f0ece8;
  margin-bottom: 16px;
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
.animal-status-tag {
  position: absolute;
  top: 8px;
  right: 8px;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
  color: #fff;
  background: #d08c60;
}
.animal-status-tag.status-1 { background: #aaa; }
.animal-status-tag.status-2 { background: #e6a23c; }
.animal-status-tag.status-3 { background: #d08c60; }
.animal-status-tag.status-4 { background: #67c23a; }
.animal-info {
  padding: 14px;
}
.animal-name {
  font-size: 15px;
  font-weight: 600;
  color: #3d3d3d;
  margin-bottom: 4px;
}
.animal-breed {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}
.animal-meta {
  font-size: 12px;
  color: #bbb;
}
.section-more {
  text-align: center;
  margin-top: 20px;
}
.more-btn {
  color: #d08c60;
  font-size: 14px;
}
.more-btn:hover {
  color: #c07a50;
}

/* 公告 */
.notices-section {
  padding: 48px 20px;
  background: #fff;
}
.notices-list {
  max-width: 800px;
  margin: 0 auto;
}
.notice-item {
  display: flex;
  gap: 20px;
  padding: 18px 0;
  border-bottom: 1px solid #f0ece8;
}
.notice-item:last-child {
  border-bottom: none;
}
.notice-date {
  flex-shrink: 0;
  font-size: 12px;
  color: #aaa;
  width: 90px;
  padding-top: 2px;
}
.notice-body {
  flex: 1;
  min-width: 0;
}
.notice-title {
  font-size: 15px;
  font-weight: 600;
  color: #3d3d3d;
  margin-bottom: 6px;
}
.notice-content {
  font-size: 13px;
  color: #777;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
</style>
