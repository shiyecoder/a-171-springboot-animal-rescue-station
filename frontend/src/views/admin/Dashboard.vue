<template>
  <!-- 管理后台仪表盘 - 单屏展示所有统计信息和图表 -->
  <div class="dashboard-container">
    <!-- 顶部统计卡片 -->
    <div class="stat-row">
      <div class="stat-card" style="background: linear-gradient(135deg, #2b5ea2, #3a7bd5)">
        <div class="stat-icon">
          <el-icon :size="28"><svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg"><path d="M456.5 197.2c-47.6 0-86.2 50.5-86.2 112.8s38.6 112.8 86.2 112.8 86.2-50.5 86.2-112.8-38.6-112.8-86.2-112.8zm111 0c47.6 0 86.2 50.5 86.2 112.8s-38.6 112.8-86.2 112.8m-222 112.8C250.8 422.8 176 508 176 612c0 72 36 135.6 90.8 173.6 12.8 8.8 28 13.6 43.8 13.6h402.8c15.8 0 31-4.8 43.8-13.6C812 747.6 848 684 848 612c0-104-74.8-189.2-167.2-189.2" fill="currentColor"/></svg></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.animalTotal }}</span>
          <span class="stat-label">动物总数</span>
        </div>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #1a8a7a, #20b2aa)">
        <div class="stat-icon">
          <el-icon :size="28"><FirstAidKit /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.rescueTotal }}</span>
          <span class="stat-label">救助总数</span>
        </div>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #27ae60, #2ecc71)">
        <div class="stat-icon">
          <el-icon :size="28"><House /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.adoptionTotal }}</span>
          <span class="stat-label">领养总数</span>
        </div>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #1a3a5c, #2b5ea2)">
        <div class="stat-icon">
          <el-icon :size="28"><UserFilled /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.volunteerTotal }}</span>
          <span class="stat-label">志愿者人数</span>
        </div>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #c0392b, #e74c3c)">
        <div class="stat-icon">
          <el-icon :size="28"><Coin /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">¥{{ stats.donationTotal }}</span>
          <span class="stat-label">捐赠总额</span>
        </div>
      </div>
    </div>

    <!-- 中间图表行：救助趋势 / 领养趋势 / 捐赠趋势 -->
    <el-row :gutter="12" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">救助趋势</div>
          <div ref="rescueChartRef" class="chart-body"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">领养趋势</div>
          <div ref="adoptionChartRef" class="chart-body"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">捐赠金额趋势</div>
          <div ref="donationChartRef" class="chart-body"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 底部图表行：动物状态分布 / 动物分类统计 / 救助与领养对比 -->
    <el-row :gutter="12" class="chart-row">
      <el-col :span="7">
        <div class="chart-card">
          <div class="chart-title">动物状态分布</div>
          <div ref="statusChartRef" class="chart-body"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">动物分类统计</div>
          <div ref="categoryChartRef" class="chart-body"></div>
        </div>
      </el-col>
      <el-col :span="9">
        <div class="chart-card">
          <div class="chart-title">救助与领养对比</div>
          <div ref="compareChartRef" class="chart-body"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 管理后台仪表盘
 * 展示系统核心数据统计和可视化图表
 * 所有内容在单屏内展示，不需要滚动
 */
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { FirstAidKit, House, UserFilled, Coin } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  getAnimalCountTotal,
  getRescueCountTotal,
  getAdoptionCountTotal,
  getDonationSumTotal,
  getAnimalCountByStatus,
  getAnimalCountByCategory,
  getRescueCountByMonth,
  getAdoptionCountByMonth,
  getDonationCountByMonth,
  getPortalStats
} from '../../api'

/* ==================== 全局配色 ==================== */
const colorPalette = ['#2b5ea2', '#1a8a7a', '#3498db', '#2ecc71', '#e74c3c', '#34495e']

/* ==================== 统计数据 ==================== */
const stats = reactive({
  animalTotal: 0,
  rescueTotal: 0,
  adoptionTotal: 0,
  volunteerTotal: 0,
  donationTotal: '0.00'
})

/* ==================== 图表DOM引用 ==================== */
const rescueChartRef = ref(null)
const adoptionChartRef = ref(null)
const donationChartRef = ref(null)
const statusChartRef = ref(null)
const categoryChartRef = ref(null)
const compareChartRef = ref(null)

/* 保存ECharts实例，用于销毁和自适应 */
const chartInstances = []

/* ==================== 加载统计卡片数据 ==================== */
const loadStats = async () => {
  try {
    const [animalRes, rescueRes, adoptionRes, donationRes, portalRes] = await Promise.all([
      getAnimalCountTotal(),
      getRescueCountTotal(),
      getAdoptionCountTotal(),
      getDonationSumTotal(),
      getPortalStats()
    ])
    stats.animalTotal = animalRes.data ?? 0
    stats.rescueTotal = rescueRes.data ?? 0
    stats.adoptionTotal = adoptionRes.data ?? 0
    stats.donationTotal = Number(donationRes.data ?? 0).toFixed(2)
    stats.volunteerTotal = portalRes.data?.volunteerTotal ?? 0
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
}

/* ==================== 通用图表基础配置 ==================== */
const baseGrid = { top: 30, right: 16, bottom: 24, left: 46, containLabel: false }
const baseTextStyle = { fontFamily: 'Microsoft YaHei, sans-serif', fontSize: 11 }

/* ==================== 初始化：救助趋势折线图 ==================== */
const initRescueChart = async () => {
  try {
    const res = await getRescueCountByMonth()
    const data = res.data || []
    const months = data.map(d => d.month)
    const counts = data.map(d => d.count)

    const chart = echarts.init(rescueChartRef.value)
    chartInstances.push(chart)
    chart.setOption({
      color: colorPalette,
      textStyle: baseTextStyle,
      tooltip: { trigger: 'axis', textStyle: { fontSize: 12 } },
      grid: baseGrid,
      xAxis: { type: 'category', data: months, axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 10 } },
      series: [{
        name: '救助数量',
        type: 'line',
        smooth: true,
        data: counts,
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(43,94,162,0.35)' },
          { offset: 1, color: 'rgba(43,94,162,0.05)' }
        ]) },
        lineStyle: { width: 2, color: '#2b5ea2' },
        itemStyle: { color: '#2b5ea2' },
        symbol: 'circle',
        symbolSize: 5
      }]
    })
  } catch (e) {
    console.error('加载救助趋势失败', e)
  }
}

/* ==================== 初始化：领养趋势柱状图 ==================== */
const initAdoptionChart = async () => {
  try {
    const res = await getAdoptionCountByMonth()
    const data = res.data || []
    const months = data.map(d => d.month)
    const counts = data.map(d => d.count)

    const chart = echarts.init(adoptionChartRef.value)
    chartInstances.push(chart)
    chart.setOption({
      color: colorPalette,
      textStyle: baseTextStyle,
      tooltip: { trigger: 'axis', textStyle: { fontSize: 12 } },
      grid: baseGrid,
      xAxis: { type: 'category', data: months, axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 10 } },
      series: [{
        name: '领养数量',
        type: 'bar',
        data: counts,
        barWidth: '50%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#1a8a7a' },
            { offset: 1, color: '#20b2aa' }
          ]),
          borderRadius: [3, 3, 0, 0]
        }
      }]
    })
  } catch (e) {
    console.error('加载领养趋势失败', e)
  }
}

/* ==================== 初始化：捐赠金额趋势（柱状+折线组合） ==================== */
const initDonationChart = async () => {
  try {
    const res = await getDonationCountByMonth()
    const data = res.data || []
    const months = data.map(d => d.month)
    const totals = data.map(d => Number(d.total))

    const chart = echarts.init(donationChartRef.value)
    chartInstances.push(chart)
    chart.setOption({
      color: colorPalette,
      textStyle: baseTextStyle,
      tooltip: { trigger: 'axis', textStyle: { fontSize: 12 }, valueFormatter: v => '¥' + (v ?? 0).toFixed(2) },
      grid: baseGrid,
      xAxis: { type: 'category', data: months, axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [
        {
          name: '捐赠金额',
          type: 'bar',
          data: totals,
          barWidth: '45%',
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#e74c3c' },
              { offset: 1, color: '#c0392b' }
            ]),
            borderRadius: [3, 3, 0, 0]
          }
        },
        {
          name: '趋势线',
          type: 'line',
          data: totals,
          smooth: true,
          lineStyle: { width: 2, color: '#34495e' },
          itemStyle: { color: '#34495e' },
          symbol: 'circle',
          symbolSize: 5
        }
      ]
    })
  } catch (e) {
    console.error('加载捐赠趋势失败', e)
  }
}

/* ==================== 初始化：动物状态分布饼图 ==================== */
const animalStatusLabel = { 1: '待救助', 2: '救助中', 3: '待领养', 4: '已领养' }
const initStatusChart = async () => {
  try {
    const res = await getAnimalCountByStatus()
    const data = (res.data || []).map(d => ({ name: animalStatusLabel[d.status] || `状态${d.status}`, value: d.count }))

    const chart = echarts.init(statusChartRef.value)
    chartInstances.push(chart)
    chart.setOption({
      color: colorPalette,
      textStyle: baseTextStyle,
      tooltip: { trigger: 'item', textStyle: { fontSize: 12 } },
      legend: { bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 10 } },
      series: [{
        type: 'pie',
        radius: ['35%', '62%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: true,
        label: { show: true, fontSize: 10, formatter: '{b}\n{d}%' },
        labelLine: { length: 8, length2: 6 },
        data
      }]
    })
  } catch (e) {
    console.error('加载状态分布失败', e)
  }
}

/* ==================== 初始化：动物分类统计横向柱状图 ==================== */
const initCategoryChart = async () => {
  try {
    const res = await getAnimalCountByCategory()
    const data = res.data || []
    const names = data.map(d => d.categoryName)
    const counts = data.map(d => d.count)

    const chart = echarts.init(categoryChartRef.value)
    chartInstances.push(chart)
    chart.setOption({
      color: colorPalette,
      textStyle: baseTextStyle,
      tooltip: { trigger: 'axis', textStyle: { fontSize: 12 } },
      grid: { top: 10, right: 20, bottom: 10, left: 10, containLabel: true },
      xAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 10 } },
      yAxis: { type: 'category', data: names, axisLabel: { fontSize: 10 }, inverse: true },
      series: [{
        type: 'bar',
        data: counts,
        barWidth: '55%',
        itemStyle: {
          color: (params) => {
            const colors = ['#2b5ea2', '#1a8a7a', '#3498db', '#2ecc71', '#34495e', '#e74c3c']
            return colors[params.dataIndex % colors.length]
          },
          borderRadius: [0, 3, 3, 0]
        }
      }]
    })
  } catch (e) {
    console.error('加载分类统计失败', e)
  }
}

/* ==================== 初始化：救助与领养对比分组柱状图 ==================== */
const initCompareChart = async () => {
  try {
    const [rescueRes, adoptionRes] = await Promise.all([
      getRescueCountByMonth(),
      getAdoptionCountByMonth()
    ])
    const rescueData = rescueRes.data || []
    const adoptionData = adoptionRes.data || []

    /* 合并月份轴 */
    const monthSet = new Set([
      ...rescueData.map(d => d.month),
      ...adoptionData.map(d => d.month)
    ])
    const months = Array.from(monthSet).sort()
    const rescueMap = Object.fromEntries(rescueData.map(d => [d.month, d.count]))
    const adoptionMap = Object.fromEntries(adoptionData.map(d => [d.month, d.count]))

    const chart = echarts.init(compareChartRef.value)
    chartInstances.push(chart)
    chart.setOption({
      color: ['#2b5ea2', '#1a8a7a'],
      textStyle: baseTextStyle,
      tooltip: { trigger: 'axis', textStyle: { fontSize: 12 } },
      legend: { top: 0, itemWidth: 12, itemHeight: 8, textStyle: { fontSize: 10 } },
      grid: { top: 24, right: 16, bottom: 24, left: 46, containLabel: false },
      xAxis: { type: 'category', data: months, axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 10 } },
      series: [
        {
          name: '救助数',
          type: 'bar',
          data: months.map(m => rescueMap[m] || 0),
          barWidth: '35%',
          itemStyle: { borderRadius: [3, 3, 0, 0] }
        },
        {
          name: '领养数',
          type: 'bar',
          data: months.map(m => adoptionMap[m] || 0),
          barWidth: '35%',
          itemStyle: { borderRadius: [3, 3, 0, 0] }
        }
      ]
    })
  } catch (e) {
    console.error('加载救助领养对比失败', e)
  }
}

/* ==================== 窗口自适应 ==================== */
const handleResize = () => {
  chartInstances.forEach(c => c?.resize())
}

/* 监听每个图表容器自身尺寸变化（如移动端布局延迟、字体加载等导致的尺寸变更） */
let resizeObserver = null
const observeChartContainers = () => {
  if (typeof ResizeObserver === 'undefined') return
  resizeObserver = new ResizeObserver(() => {
    chartInstances.forEach(c => c?.resize())
  })
  ;[rescueChartRef, adoptionChartRef, donationChartRef, statusChartRef, categoryChartRef, compareChartRef]
    .forEach(r => r.value && resizeObserver.observe(r.value))
}

/* ==================== 生命周期 ==================== */
onMounted(async () => {
  await loadStats()
  await nextTick()
  /* 并行初始化所有图表 */
  await Promise.all([
    initRescueChart(),
    initAdoptionChart(),
    initDonationChart(),
    initStatusChart(),
    initCategoryChart(),
    initCompareChart()
  ])
  window.addEventListener('resize', handleResize)
  /* 启动尺寸监听 */
  observeChartContainers()
  /* 兜底：下一帧 + 100ms 各 resize 一次，避免移动端首屏 0 尺寸问题 */
  requestAnimationFrame(() => handleResize())
  setTimeout(() => handleResize(), 150)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  resizeObserver?.disconnect()
  chartInstances.forEach(c => c?.dispose())
})
</script>

<style scoped>
/* 仪表盘容器 - 单屏展示 */
.dashboard-container {
  height: calc(100vh - 60px);
  padding: 12px 12px 8px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  gap: 10px;
  background: #f0f2f5;
  overflow: hidden;
}

/* ==================== 统计卡片行 ==================== */
.stat-row {
  flex-shrink: 0;
  display: flex;
  gap: 12px;
}

.stat-card {
  flex: 1;
  min-width: 0;
  height: 88px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
  transition: transform 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-icon {
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  margin-left: 14px;
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.2;
}

.stat-label {
  font-size: 12px;
  opacity: 0.88;
  margin-top: 4px;
}

/* ==================== 图表行 ==================== */
.chart-row {
  flex: 1;
  min-height: 0;
}

.chart-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 10px 12px 8px;
  box-sizing: border-box;
}

.chart-title {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  flex-shrink: 0;
  padding-bottom: 4px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 4px;
}

.chart-body {
  flex: 1;
  min-height: 0;
  width: 100%;
}
</style>
