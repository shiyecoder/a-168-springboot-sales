<template>
  <!-- 首页概览 - 数据看板（按角色区分展示内容） -->
  <div class="page-container dashboard-page">
    <!-- ========== 角色提示 ========== -->
    <div class="role-tip">
      <el-icon><InfoFilled /></el-icon>
      <span>{{ roleTip }}</span>
    </div>

    <!-- ========== 顶部统计卡片（按角色动态生成） ========== -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="card in cards" :key="card.title">
        <div class="stat-card">
          <div class="stat-icon" :style="{ background: card.gradient }">
            <el-icon :size="28"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <h4>{{ card.title }}</h4>
            <div class="stat-value">{{ card.prefix }}{{ card.value }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- ========== 图表区域（前两行所有角色都有，标题按角色变化） ========== -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <h4 class="chart-title">{{ chartTitles.sales }}</h4>
          <div ref="salesChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h4 class="chart-title">{{ chartTitles.order }}</h4>
          <div ref="orderChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <h4 class="chart-title">{{ chartTitles.category }}</h4>
          <div ref="categoryChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h4 class="chart-title">{{ chartTitles.stock }}</h4>
          <div ref="stockChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- ========== 仅管理员可见的全平台图表 ========== -->
    <el-row :gutter="16" class="chart-row" v-if="isAdmin">
      <el-col :span="12">
        <div class="chart-card">
          <h4 class="chart-title">采购金额趋势</h4>
          <div ref="purchaseChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h4 class="chart-title">用户增长趋势</h4>
          <div ref="userChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { useUserStore } from '../stores/user'
import {
  getTodayStats,
  getSalesChart,
  getOrderChart,
  getCategoryChart,
  getStockWarningChart,
  getPurchaseChart,
  getUserGrowthChart
} from '../api/dashboard'

// 图表颜色方案：蓝色、绿色、青色、灰色系列，不含紫色和橙色
const chartColors = ['#2b5ce7', '#52c41a', '#13c2c2', '#1890ff', '#36cfc9', '#69c0ff', '#95de64', '#5cdbd3']

const userStore = useUserStore()
// 当前用户角色ID：1-管理员 2-商家 3-供应商
const role = computed(() => userStore.userInfo.roleId)
const isAdmin = computed(() => role.value === 1)
const isMerchant = computed(() => role.value === 2)
const isSupplier = computed(() => role.value === 3)

// 统计数据
const stats = ref({})

// 角色提示文案
const roleTip = computed(() => {
  if (isMerchant.value) return '商家工作台：以下仅展示您自己的采购经营数据'
  if (isSupplier.value) return '供应商工作台：以下仅展示您自己的商品与供货数据'
  return '管理员工作台：以下展示全平台的整体运营数据'
})

// 顶部统计卡片配置（按角色动态生成）
const cards = computed(() => {
  const s = stats.value || {}
  if (isMerchant.value) {
    return [
      { title: '我的采购单', value: s.purchaseCount || 0, prefix: '', icon: 'Tickets', gradient: 'linear-gradient(135deg, #2b5ce7, #5b8def)' },
      { title: '采购总金额', value: s.purchaseAmount || '0.00', prefix: '¥', icon: 'Money', gradient: 'linear-gradient(135deg, #52c41a, #73d13d)' },
      { title: '采购商品种类', value: s.purchaseProductKinds || 0, prefix: '', icon: 'Goods', gradient: 'linear-gradient(135deg, #1890ff, #40a9ff)' },
      { title: '待确认采购单', value: s.pendingPurchase || 0, prefix: '', icon: 'WarningFilled', gradient: 'linear-gradient(135deg, #f56c6c, #f89898)' }
    ]
  }
  if (isSupplier.value) {
    return [
      { title: '我的商品数', value: s.productCount || 0, prefix: '', icon: 'Goods', gradient: 'linear-gradient(135deg, #2b5ce7, #5b8def)' },
      { title: '收到采购单', value: s.supplyOrderCount || 0, prefix: '', icon: 'Tickets', gradient: 'linear-gradient(135deg, #1890ff, #40a9ff)' },
      { title: '供货总金额', value: s.supplyAmount || '0.00', prefix: '¥', icon: 'Money', gradient: 'linear-gradient(135deg, #52c41a, #73d13d)' },
      { title: '库存预警数', value: s.stockWarning || 0, prefix: '', icon: 'WarningFilled', gradient: 'linear-gradient(135deg, #f56c6c, #f89898)' }
    ]
  }
  // 管理员
  return [
    { title: '订单总数', value: s.todayOrders || 0, prefix: '', icon: 'ShoppingCart', gradient: 'linear-gradient(135deg, #2b5ce7, #5b8def)' },
    { title: '销售总额', value: s.todaySales || '0.00', prefix: '¥', icon: 'Money', gradient: 'linear-gradient(135deg, #52c41a, #73d13d)' },
    { title: '总商品数', value: s.totalProducts || 0, prefix: '', icon: 'Goods', gradient: 'linear-gradient(135deg, #1890ff, #40a9ff)' },
    { title: '库存预警数', value: s.stockWarning || 0, prefix: '', icon: 'WarningFilled', gradient: 'linear-gradient(135deg, #f56c6c, #f89898)' }
  ]
})

// 图表标题（按角色变化）
const chartTitles = computed(() => {
  if (isMerchant.value) {
    return { sales: '我的采购金额趋势', order: '我的采购单数量趋势', category: '按供应商采购占比', stock: '采购单状态分布' }
  }
  if (isSupplier.value) {
    return { sales: '我的供货金额趋势', order: '收到采购单数量趋势', category: '我的商品分类占比', stock: '我的库存预警统计' }
  }
  return { sales: '销售额趋势', order: '订单数量趋势', category: '商品分类销售占比', stock: '库存预警统计' }
})

// 主题色（按角色区分整体配色）
const themeColor = computed(() => (isSupplier.value ? '#52c41a' : (isMerchant.value ? '#13c2c2' : '#2b5ce7')))

// 图表 DOM 引用
const salesChartRef = ref(null)
const orderChartRef = ref(null)
const categoryChartRef = ref(null)
const stockChartRef = ref(null)
const purchaseChartRef = ref(null)
const userChartRef = ref(null)

// 图表实例集合，用于销毁和resize
let chartInstances = []

// 初始化折线图通用配置
const initLineChart = (domRef, data, color = '#2b5ce7') => {
  if (!domRef) return null
  const chart = echarts.init(domRef)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { top: 10, right: 16, bottom: 24, left: 46 },
    xAxis: {
      type: 'category',
      data: data.labels || [],
      axisLabel: { fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { fontSize: 11 }
    },
    series: [{
      data: data.values || [],
      type: 'line',
      smooth: true,
      lineStyle: { color, width: 2 },
      itemStyle: { color },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: color + '40' },
          { offset: 1, color: color + '05' }
        ])
      }
    }]
  })
  chartInstances.push(chart)
  return chart
}

// 初始化柱状图
const initBarChart = (domRef, data, color = '#2b5ce7') => {
  if (!domRef) return null
  const chart = echarts.init(domRef)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { top: 10, right: 16, bottom: 24, left: 46 },
    xAxis: {
      type: 'category',
      data: data.labels || [],
      axisLabel: { fontSize: 11, rotate: data.labels && data.labels.length > 6 ? 30 : 0 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { fontSize: 11 }
    },
    series: [{
      data: data.values || [],
      type: 'bar',
      barWidth: '40%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color },
          { offset: 1, color: color + '80' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
  chartInstances.push(chart)
  return chart
}

// 初始化饼图
const initPieChart = (domRef, data) => {
  if (!domRef) return null
  const chart = echarts.init(domRef)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      textStyle: { fontSize: 11 }
    },
    color: chartColors,
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['40%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 13, fontWeight: 'bold' }
      },
      data: data || []
    }]
  })
  chartInstances.push(chart)
  return chart
}

// 加载统计数据
const loadStats = async () => {
  try {
    const res = await getTodayStats()
    stats.value = res.data || {}
  } catch {
    stats.value = {}
  }
}

// 加载所有图表数据（按角色加载对应图表）
const loadCharts = async () => {
  await nextTick()
  const color = themeColor.value

  // 金额趋势（折线图）：管理员=销售额，商家=采购金额，供应商=供货金额
  try {
    const res = await getSalesChart()
    initLineChart(salesChartRef.value, res.data, color)
  } catch {
    initLineChart(salesChartRef.value, { labels: [], values: [] }, color)
  }

  // 数量趋势（柱状图）：管理员=订单数，商家/供应商=采购单数
  try {
    const res = await getOrderChart()
    initBarChart(orderChartRef.value, res.data, '#52c41a')
  } catch {
    initBarChart(orderChartRef.value, { labels: [], values: [] }, '#52c41a')
  }

  // 占比（饼图）：管理员=分类销售，商家=供应商占比，供应商=商品分类占比
  try {
    const res = await getCategoryChart()
    initPieChart(categoryChartRef.value, res.data)
  } catch {
    initPieChart(categoryChartRef.value, [])
  }

  // 库存/状态（柱状图）：管理员=库存预警，商家=采购单状态分布，供应商=自身库存预警
  try {
    const res = await getStockWarningChart()
    initBarChart(stockChartRef.value, res.data, '#f56c6c')
  } catch {
    initBarChart(stockChartRef.value, { labels: [], values: [] }, '#f56c6c')
  }

  // 以下两个图表仅管理员可见
  if (isAdmin.value) {
    try {
      const res = await getPurchaseChart()
      initLineChart(purchaseChartRef.value, res.data, '#13c2c2')
    } catch {
      initLineChart(purchaseChartRef.value, { labels: [], values: [] }, '#13c2c2')
    }
    try {
      const res = await getUserGrowthChart()
      initLineChart(userChartRef.value, res.data, '#1890ff')
    } catch {
      initLineChart(userChartRef.value, { labels: [], values: [] }, '#1890ff')
    }
  }
}

// 窗口大小变化时自适应图表
const handleResize = () => {
  chartInstances.forEach(chart => chart && chart.resize())
}

onMounted(() => {
  loadStats()
  loadCharts()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(chart => chart && chart.dispose())
  chartInstances = []
})
</script>

<style scoped>
.dashboard-page {
  padding: 20px;
}

/* ========== 角色提示条 ========== */
.role-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #eef4ff;
  color: #2b5ce7;
  border-radius: 8px;
  padding: 10px 16px;
  font-size: 13px;
  margin-bottom: 16px;
}

/* ========== 统计卡片样式 ========== */
.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  background: #ffffff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s;
}

.stat-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ffffff;
  flex-shrink: 0;
}

.stat-info h4 {
  font-size: 13px;
  color: #909399;
  font-weight: 400;
  margin-bottom: 6px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

/* ========== 图表区域 ========== */
.chart-row {
  margin-bottom: 16px;
}

.chart-card {
  background: #ffffff;
  border-radius: 4px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.chart-container {
  height: 220px;
  width: 100%;
}
</style>
