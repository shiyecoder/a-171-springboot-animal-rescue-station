<template>
  <!-- 仪表盘首页 - 统计卡片 + 7个ECharts图表 -->
  <div class="dashboard-container">
    <!-- 统计卡片区域 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6" v-for="(card, index) in statCards" :key="index">
        <el-card shadow="hover" class="stat-card" :style="{ borderTop: `3px solid ${card.color}` }">
          <div class="stat-card-body">
            <div class="stat-info">
              <div class="stat-title">{{ card.title }}</div>
              <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
            </div>
            <el-icon class="stat-icon" :style="{ color: card.color }"><component :is="card.icon" /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表第一行: 救助趋势 + 动物分类 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="16">
        <el-card shadow="hover" class="chart-card">
          <template #header><span class="chart-title">近12个月救助趋势</span></template>
          <div ref="rescueChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header><span class="chart-title">动物分类分布</span></template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表第二行: 领养统计 + 捐赠趋势 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header><span class="chart-title">近6个月领养统计</span></template>
          <div ref="adoptionChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header><span class="chart-title">近12个月捐赠趋势</span></template>
          <div ref="donationChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表第三行: 健康状况 + 志愿者趋势 + 求助解决率 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header><span class="chart-title">动物健康状况</span></template>
          <div ref="healthChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header><span class="chart-title">志愿者增长趋势</span></template>
          <div ref="volunteerChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header><span class="chart-title">求助解决率</span></template>
          <div ref="helpChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 仪表盘首页组件
 * 展示系统核心数据统计和可视化图表
 */
import { ref, reactive, onMounted, onBeforeUnmount, nextTick, markRaw } from 'vue'
import * as echarts from 'echarts'
import { getDashboardStats, getDashboardCharts } from '@/api/index.js'
import { TrendCharts, DataAnalysis, Coin, User } from '@element-plus/icons-vue'

// ==================== 统计卡片数据 ====================
const statCards = reactive([
  { title: '动物总数', value: 0, icon: markRaw(DataAnalysis), color: '#2196F3' },
  { title: '本月救助', value: 0, icon: markRaw(TrendCharts), color: '#4CAF50' },
  { title: '待审领养', value: 0, icon: markRaw(User), color: '#FF9800' },
  { title: '本月捐赠(元)', value: 0, icon: markRaw(Coin), color: '#F44336' }
])

// ==================== 图表DOM引用 ====================
const rescueChartRef = ref(null)
const categoryChartRef = ref(null)
const adoptionChartRef = ref(null)
const donationChartRef = ref(null)
const healthChartRef = ref(null)
const volunteerChartRef = ref(null)
const helpChartRef = ref(null)

// 图表实例
let chartInstances = []

/**
 * 加载统计卡片数据
 */
const loadStats = async () => {
  try {
    const res = await getDashboardStats()
    if (res.code === 200) {
      const data = res.data
      statCards[0].value = data.animalTotal || 0
      statCards[1].value = data.rescueThisMonth || 0
      statCards[2].value = data.pendingAdoption || 0
      statCards[3].value = data.donationThisMonth || 0
    }
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
}

/**
 * 加载图表数据并渲染
 */
const loadCharts = async () => {
  try {
    const res = await getDashboardCharts()
    if (res.code === 200) {
      const data = res.data
      await nextTick()
      initRescueChart(data.rescueTrend || [])
      initCategoryChart(data.categoryPie || [])
      // 领养数据需要按月聚合（后端按month+auditStatus分组返回）
      initAdoptionChart(processAdoptionData(data.adoptionBar || []))
      initDonationChart(data.donationArea || [])
      initHealthChart(data.healthRing || [])
      initVolunteerChart(data.volunteerLine || [])
      // 求助解决率需要从total和solved计算百分比
      const hr = data.helpRate || {}
      const helpRateVal = hr.total > 0 ? Math.round(hr.solved / hr.total * 100) : 0
      initHelpChart(helpRateVal)
    }
  } catch (e) {
    console.error('加载图表数据失败', e)
    // 即使接口失败也初始化空图表
    await nextTick()
    initRescueChart([])
    initCategoryChart([])
    initAdoptionChart([])
    initDonationChart([])
    initHealthChart([])
    initVolunteerChart([])
    initHelpChart(0)
  }
}

/**
 * 处理领养数据 - 将后端按(month, auditStatus)分组的数据聚合为前端所需的{month, applyCount, passCount}格式
 */
const processAdoptionData = (rawData) => {
  const monthMap = {}
  rawData.forEach(item => {
    const m = item.month || ''
    if (!monthMap[m]) monthMap[m] = { month: m, applyCount: 0, passCount: 0 }
    monthMap[m].applyCount += (item.count || 0)
    if (item.auditStatus === 1) monthMap[m].passCount += (item.count || 0)
  })
  return Object.values(monthMap).sort((a, b) => a.month.localeCompare(b.month))
}

/**
 * 1. 救助趋势折线图 - 展示近12个月的救助数量变化
 */
const initRescueChart = (data) => {
  const chart = echarts.init(rescueChartRef.value)
  chartInstances.push(chart)
  const months = data.map(item => item.month || '')
  const counts = data.map(item => item.count || 0)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: months, boundaryGap: false },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: '救助数量',
      type: 'line',
      smooth: true,
      data: counts,
      areaStyle: { color: 'rgba(33, 150, 243, 0.15)' },
      lineStyle: { color: '#2196F3', width: 3 },
      itemStyle: { color: '#2196F3' },
      symbol: 'circle',
      symbolSize: 8
    }]
  })
}

/**
 * 2. 动物分类饼图 - 展示各分类动物数量占比
 */
const initCategoryChart = (data) => {
  const chart = echarts.init(categoryChartRef.value)
  chartInstances.push(chart)
  const pieData = data.map(item => ({ name: item.name || '未知', value: item.value || 0 }))
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', right: '5%', top: 'center' },
    color: ['#2196F3', '#4CAF50', '#FF9800', '#F44336', '#9C27B0', '#00BCD4', '#795548', '#607D8B', '#E91E63', '#3F51B5'],
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['40%', '50%'],
      avoidLabelOverlap: true,
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      labelLine: { show: false },
      data: pieData
    }]
  })
}

/**
 * 3. 领养统计柱状图 - 展示近6个月领养申请和通过数量
 */
const initAdoptionChart = (data) => {
  const chart = echarts.init(adoptionChartRef.value)
  chartInstances.push(chart)
  const months = data.map(item => item.month || '')
  const applyCount = data.map(item => item.applyCount || 0)
  const passCount = data.map(item => item.passCount || 0)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['申请数', '通过数'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: '申请数',
        type: 'bar',
        barWidth: '30%',
        itemStyle: { color: '#2196F3', borderRadius: [4, 4, 0, 0] },
        data: applyCount
      },
      {
        name: '通过数',
        type: 'bar',
        barWidth: '30%',
        itemStyle: { color: '#4CAF50', borderRadius: [4, 4, 0, 0] },
        data: passCount
      }
    ]
  })
}

/**
 * 4. 捐赠趋势面积图 - 展示近12个月捐赠金额
 */
const initDonationChart = (data) => {
  const chart = echarts.init(donationChartRef.value)
  chartInstances.push(chart)
  const months = data.map(item => item.month || '')
  const amounts = data.map(item => item.totalAmount || 0)
  chart.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>捐赠金额: ¥{c}' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: months, boundaryGap: false },
    yAxis: { type: 'value' },
    series: [{
      name: '捐赠金额',
      type: 'line',
      smooth: true,
      data: amounts,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(76, 175, 80, 0.4)' },
          { offset: 1, color: 'rgba(76, 175, 80, 0.05)' }
        ])
      },
      lineStyle: { color: '#4CAF50', width: 3 },
      itemStyle: { color: '#4CAF50' }
    }]
  })
}

/**
 * 5. 动物健康状况环形图 - 展示不同健康状态的动物数量
 */
const initHealthChart = (data) => {
  const chart = echarts.init(healthChartRef.value)
  chartInstances.push(chart)
  
  const statusMap = {
    '0': '待检查',
    '1': '健康',
    '2': '治疗中',
    '3': '已康复'
  }
  const colorMap = { '待检查': '#9E9E9E', '健康': '#4CAF50', '治疗中': '#F44336', '已康复': '#2196F3' }
  
  const pieData = data.map(item => {
    const statusName = statusMap[item.name] || item.name || '未知'
    return {
      name: statusName,
      value: item.value || 0,
      itemStyle: { color: colorMap[statusName] || '#607D8B' }
    }
  })
  
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '45%'],
      label: { show: true, position: 'outside', formatter: '{b}\n{c}只' },
      data: pieData
    }]
  })
}

/**
 * 6. 志愿者增长趋势折线图 - 展示近12个月志愿者申请趋势
 */
const initVolunteerChart = (data) => {
  const chart = echarts.init(volunteerChartRef.value)
  chartInstances.push(chart)
  const months = data.map(item => item.month || '')
  const counts = data.map(item => item.count || 0)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: months, boundaryGap: false },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: '志愿者申请',
      type: 'line',
      smooth: true,
      data: counts,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(156, 39, 176, 0.3)' },
          { offset: 1, color: 'rgba(156, 39, 176, 0.02)' }
        ])
      },
      lineStyle: { color: '#9C27B0', width: 3 },
      itemStyle: { color: '#9C27B0' }
    }]
  })
}

/**
 * 7. 求助解决率仪表盘 - 展示求助帖的整体解决率
 */
const initHelpChart = (rate) => {
  const chart = echarts.init(helpChartRef.value)
  chartInstances.push(chart)
  chart.setOption({
    series: [{
      type: 'gauge',
      startAngle: 200,
      endAngle: -20,
      min: 0,
      max: 100,
      splitNumber: 10,
      itemStyle: { color: '#2196F3' },
      progress: { show: true, width: 20 },
      pointer: { show: true, length: '60%', width: 5 },
      axisLine: { lineStyle: { width: 20, color: [[1, '#E0E0E0']] } },
      axisTick: { show: false },
      splitLine: { show: false },
      axisLabel: { show: false },
      title: { offsetCenter: [0, '70%'], fontSize: 14, color: '#666' },
      detail: {
        fontSize: 28,
        offsetCenter: [0, '40%'],
        valueAnimation: true,
        formatter: '{value}%',
        color: '#2196F3'
      },
      data: [{ value: rate, name: '解决率' }]
    }]
  })
}

/**
 * 窗口大小改变时重新调整图表尺寸
 */
const handleResize = () => {
  chartInstances.forEach(chart => chart && chart.resize())
}

// 组件挂载后加载数据
onMounted(() => {
  loadStats()
  loadCharts()
  window.addEventListener('resize', handleResize)
})

// 组件卸载前清理图表实例
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(chart => chart && chart.dispose())
  chartInstances = []
})
</script>

<style scoped>
/* 仪表盘容器 */
.dashboard-container {
  padding: 10px;
  height: calc(100vh - 100px);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* ===== 统计卡片样式 ===== */
.stat-cards {
  margin-bottom: 10px;
  flex-shrink: 0;
}

.stat-card {
  border-radius: 8px;
}

.stat-card :deep(.el-card__body) {
  padding: 15px;
}

.stat-card-body {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-info {
  flex: 1;
}

.stat-title {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
}

.stat-icon {
  font-size: 40px;
  opacity: 0.3;
}

/* ===== 图表区域样式 ===== */
.chart-row {
  margin-bottom: 10px;
  flex: 1;
  display: flex;
}

.chart-row .el-col {
  display: flex;
  flex-direction: column;
}

.chart-card {
  border-radius: 8px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.chart-card :deep(.el-card__header) {
  padding: 10px 15px;
  border-bottom: 1px solid #ebeef5;
}

.chart-card :deep(.el-card__body) {
  padding: 10px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.chart-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.chart-container {
  flex: 1;
  width: 100%;
  min-height: 0; /* 允许 flex 子项缩小 */
}
</style>
