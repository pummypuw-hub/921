<template>
  <div class="dashboard-page">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card sales-card">
          <div class="stat-content">
            <div class="stat-icon">
            <el-icon size="32"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ salesStats.todaySales?.toFixed(2) || '0.00' }}</div>
              <div class="stat-label">今日销售额</div>
            </div>
          </div>
          <div class="stat-footer">
            较昨日 <span class="up">+12.5%</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card orders-card">
          <div class="stat-content">
            <div class="stat-icon">
            <el-icon size="32"><List /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ orderStats.todayOrders || 0 }}</div>
              <div class="stat-label">今日订单数</div>
            </div>
          </div>
          <div class="stat-footer">
            待处理 <span class="highlight">{{ orderStats.pendingPayment || 0 }}</span> 笔
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card users-card">
          <div class="stat-content">
            <div class="stat-icon">
            <el-icon size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ userStats.totalUsers || 0 }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
          <div class="stat-footer">
            活跃用户 <span class="highlight">{{ Math.round(userStats.activeUsers || 0) }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card products-card">
          <div class="stat-content">
            <div class="stat-icon">
            <el-icon size="32"><Goods /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ productStats.totalProducts || 0 }}</div>
              <div class="stat-label">商品总数</div>
            </div>
          </div>
          <div class="stat-footer">
            在售 <span class="highlight">{{ productStats.onSaleProducts || 0 }}</span> 件
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="chart-card">
          <template #header>
            <span>销售趋势</span>
          </template>
          <div ref="salesChartRef" class="chart-container" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <span>热销商品 TOP 10</span>
          </template>
          <div ref="hotProductsChartRef" class="chart-container" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>分类销售占比</span>
          </template>
          <div ref="categoryChartRef" class="chart-container" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>订单状态分布</span>
          </template>
          <div ref="orderStatusChartRef" class="chart-container" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { Money, List, User, Goods } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getSalesStats, getOrderStats, getUserStats, getProductStats, getSalesTrend, getHotProducts, getCategorySales } from '@/api/dashboard'

const salesChartRef = ref(null)
const hotProductsChartRef = ref(null)
const categoryChartRef = ref(null)
const orderStatusChartRef = ref(null)

let salesChart = null
let hotProductsChart = null
let categoryChart = null
let orderStatusChart = null

const salesStats = ref({ todaySales: 125680, monthSales: 2568900 })
const orderStats = ref({ todayOrders: 156, pendingPayment: 23, pendingShip: 45, pendingReceive: 67, completed: 1234 })
const userStats = ref({ totalUsers: 8567, activeUsers: 5123 })
const productStats = ref({ totalProducts: 456, onSaleProducts: 389 })

onMounted(async () => {
  await fetchStats()
  initCharts()
  
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (salesChart) salesChart.dispose()
  if (hotProductsChart) hotProductsChart.dispose()
  if (categoryChart) categoryChart.dispose()
  if (orderStatusChart) orderStatusChart.dispose()
})

async function fetchStats() {
  try {
    const [salesRes, orderRes, userRes, productRes, trendRes, hotRes, categoryRes] = await Promise.all([
      getSalesStats(),
      getOrderStats(),
      getUserStats(),
      getProductStats(),
      getSalesTrend(7),
      getHotProducts(10),
      getCategorySales()
    ])
    
    if (salesRes.data) salesStats.value = salesRes.data
    if (orderRes.data) orderStats.value = orderRes.data
    if (userRes.data) userStats.value = userRes.data
    if (productRes.data) productStats.value = productRes.data
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

function handleResize() {
  if (salesChart) salesChart.resize()
  if (hotProductsChart) hotProductsChart.resize()
  if (categoryChart) categoryChart.resize()
  if (orderStatusChart) orderStatusChart.resize()
}

function initCharts() {
  initSalesChart()
  initHotProductsChart()
  initCategoryChart()
  initOrderStatusChart()
}

function initSalesChart() {
  if (!salesChartRef.value) return
  
  salesChart = echarts.init(salesChartRef.value)
  
  const dates = []
  const now = new Date()
  for (let i = 6; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}-${date.getDate()}`)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['销售额', '订单数']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
    },
    yAxis: [
      {
        type: 'value',
        name: '销售额',
        axisLabel: {
          formatter: '{value}'
        }
      },
      {
        type: 'value',
        name: '订单数',
        axisLabel: {
          formatter: '{value}'
        }
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
            { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
          ])
        },
        data: [85680, 92340, 78560, 105680, 112340, 98760, 125680]
      },
      {
        name: '订单数',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        data: [120, 135, 98, 156, 168, 142, 156]
      }
    ]
  }
  
  salesChart.setOption(option)
}

function initHotProductsChart() {
  if (!hotProductsChartRef.value) return
  
  hotProductsChart = echarts.init(hotProductsChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
      type: 'shadow'
    }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      axisLabel: {
        formatter: '{value}'
      }
    },
    yAxis: {
      type: 'category',
      data: ['商品10', '商品9', '商品8', '商品7', '商品6', '商品5', '商品4', '商品3', '商品2', '商品1']
    },
    series: [
      {
        type: 'bar',
        data: [320, 380, 420, 480, 520, 580, 620, 680, 750, 820],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ])
        }
      }
    ]
  }
  
  hotProductsChart.setOption(option)
}

function initCategoryChart() {
  if (!categoryChartRef.value) return
  
  categoryChart = echarts.init(categoryChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      bottom: '5%',
      left: 'center'
    },
    series: [
      {
        name: '销售占比',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}: {c} ({d}%)'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: [
          { value: 35, name: '数码产品' },
          { value: 25, name: '服装鞋帽' },
          { value: 20, name: '家居用品' },
          { value: 12, name: '食品饮料' },
          { value: 8, name: '其他' }
        ]
      }
    ]
  }
  
  categoryChart.setOption(option)
}

function initOrderStatusChart() {
  if (!orderStatusChartRef.value) return
  
  orderStatusChart = echarts.init(orderStatusChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
      type: 'shadow'
    }
    },
    legend: {
      data: ['订单数']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['待付款', '待发货', '已发货', '已完成', '已取消']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        type: 'bar',
        barWidth: '60%',
        data: [
          { value: 23, itemStyle: { color: '#e6a23c' } },
          { value: 45, itemStyle: { color: '#409eff' } },
          { value: 67, itemStyle: { color: '#909399' } },
          { value: 1234, itemStyle: { color: '#67c23a' } },
          { value: 12, itemStyle: { color: '#f56c6c' } }
        ]
      }
    ]
  }
  
  orderStatusChart.setOption(option)
}
</script>

<style lang="scss" scoped>
.dashboard-page {
  .stats-row {
    margin-bottom: 20px;
  }
  
  .stat-card {
    border: none;
    border-radius: 8px;
    
    &.sales-card {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: #fff;
    }
    
    &.orders-card {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      color: #fff;
    }
    
    &.users-card {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      color: #fff;
    }
    
    &.products-card {
      background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      color: #fff;
    }
    
    :deep(.el-card__body) {
      padding: 20px;
    }
    
    .stat-content {
      display: flex;
      align-items: center;
      gap: 15px;
      margin-bottom: 15px;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.2);
        display: flex;
        align-items: center;
        justify-content: center;
      }
      
      .stat-info {
        .stat-value {
          font-size: 28px;
          font-weight: bold;
        }
        
        .stat-label {
          font-size: 14px;
          opacity: 0.9;
        }
      }
    }
    
    .stat-footer {
      font-size: 12px;
      padding-top: 15px;
      border-top: 1px solid rgba(255, 255, 255, 0.2);
      
      .up {
        color: #67c23a;
        font-weight: bold;
      }
      
      .highlight {
        font-weight: bold;
      }
    }
  }
  
  .chart-card {
    :deep(.el-card__header) {
      font-weight: bold;
    }
    
    .chart-container {
      height: 300px;
    }
  }
}
</style>
