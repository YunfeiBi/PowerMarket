<template>
  <div class="dashboard">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="4" v-for="item in statCards" :key="item.label">
        <div class="stat-card" :style="{ borderTop: `3px solid ${item.color}` }">
          <div class="stat-icon" :style="{ color: item.color }"><el-icon :size="28"><component :is="item.icon" /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="16">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="card-title">负荷趋势 (近7天)</span></template>
          <div ref="loadChartRef" style="height:350px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="card-title">区域负荷分布</span></template>
          <div ref="regionChartRef" style="height:350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="card-title">电价趋势</span></template>
          <div ref="priceChartRef" style="height:300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="card-title">异常类型分布</span></template>
          <div ref="anomalyChartRef" style="height:300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import * as echarts from 'echarts'
import api from '../api'

const loadChartRef = ref(null)
const regionChartRef = ref(null)
const priceChartRef = ref(null)
const anomalyChartRef = ref(null)
const dashboard = ref({})

const statCards = computed(() => [
    { label: '当前负荷(MW)', value: dashboard.value.currentLoad || '--', icon: 'Lightning', color: '#0080ff' },
    { label: '平均电价(元)', value: dashboard.value.avgPrice || '--', icon: 'Money', color: '#f5a623' },
    { label: '峰值负荷(MW)', value: dashboard.value.peakLoad || '--', icon: 'Top', color: '#e74c3c' },
    { label: '总交易量(MWh)', value: dashboard.value.totalTrade || '--', icon: 'DataAnalysis', color: '#2ecc71' },
    { label: '新能源占比(%)', value: dashboard.value.renewableRatio || '--', icon: 'Sunny', color: '#9b59b6' },
    { label: '预测准确率(%)', value: dashboard.value.predictionAccuracy || '--', icon: 'Aim', color: '#00c8ff' }
])

const initLoadChart = (data) => {
    const chart = echarts.init(loadChartRef.value)
    const times = (data || []).map(d => d.time?.substring(5, 16))
    chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['平均负荷', '峰值负荷', '谷值负荷'] },
        grid: { left: 60, right: 20, top: 40, bottom: 30 },
        xAxis: { type: 'category', data: times, axisLabel: { rotate: 30 } },
        yAxis: { type: 'value', name: 'MW' },
        series: [
            { name: '平均负荷', type: 'line', data: (data || []).map(d => d.avgLoad), smooth: true, lineStyle: { color: '#0080ff' }, itemStyle: { color: '#0080ff' } },
            { name: '峰值负荷', type: 'line', data: (data || []).map(d => d.maxLoad), smooth: true, lineStyle: { color: '#e74c3c', type: 'dashed' }, itemStyle: { color: '#e74c3c' } },
            { name: '谷值负荷', type: 'line', data: (data || []).map(d => d.minLoad), smooth: true, lineStyle: { color: '#2ecc71', type: 'dashed' }, itemStyle: { color: '#2ecc71' } }
        ]
    })
}

const initRegionChart = (data) => {
    const chart = echarts.init(regionChartRef.value)
    chart.setOption({
        tooltip: { trigger: 'item' },
        series: [{
            type: 'pie', radius: ['40%', '70%'],
            data: (data || []).map(d => ({ name: d.region, value: parseFloat(d.avgLoad) })),
            emphasis: { itemStyle: { shadowBlur: 10 } },
            label: { formatter: '{b}\n{d}%' }
        }]
    })
}

const initPriceChart = (data) => {
    const chart = echarts.init(priceChartRef.value)
    const times = (data || []).map(d => d.time?.substring(5, 16))
    chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['电价', '需求量', '供应量'] },
        grid: { left: 60, right: 60, top: 40, bottom: 30 },
        xAxis: { type: 'category', data: times, axisLabel: { rotate: 30 } },
        yAxis: [
            { type: 'value', name: '元/MWh' },
            { type: 'value', name: 'MW', position: 'right' }
        ],
        series: [
            { name: '电价', type: 'line', data: (data || []).map(d => d.avgPrice), smooth: true, itemStyle: { color: '#f5a623' } },
            { name: '需求量', type: 'bar', yAxisIndex: 1, data: (data || []).map(d => d.avgDemand), itemStyle: { color: 'rgba(0,128,255,0.3)' } },
            { name: '供应量', type: 'bar', yAxisIndex: 1, data: (data || []).map(d => d.avgSupply), itemStyle: { color: 'rgba(46,204,113,0.3)' } }
        ]
    })
}

const initAnomalyChart = (data) => {
    const chart = echarts.init(anomalyChartRef.value)
    const typeMap = { 'LOAD_SPIKE': '负荷突增', 'PRICE_SURGE': '电价飙升', 'DEMAND_DROP': '需求骤降' }
    chart.setOption({
        tooltip: { trigger: 'item' },
        series: [{
            type: 'pie', radius: '65%',
            data: (data || []).map(d => ({ name: typeMap[d.anomaly_type] || d.anomaly_type, value: d.cnt })),
            emphasis: { itemStyle: { shadowBlur: 10 } }
        }]
    })
}

onMounted(async () => {
    try {
        const res = await api.get('/data/dashboard')
        if (res.success) {
            dashboard.value = res.data
            initLoadChart(res.data.loadTrend)
            initRegionChart(res.data.regionDistribution)
            initPriceChart(res.data.priceTrend)
            initAnomalyChart(res.data.anomalyDistribution)
        }
    } catch (e) {
        console.error('Dashboard load error:', e)
    }
})
</script>

<style scoped>
.stat-cards { }
.stat-card {
    background: #fff; border-radius: 8px; padding: 20px; display: flex; align-items: center; gap: 15px;
    box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}
.stat-value { font-size: 22px; font-weight: bold; color: #1a1a2e; }
.stat-label { font-size: 13px; color: #888; margin-top: 4px; }
.chart-card { border-radius: 8px; }
.card-title { font-weight: 600; color: #1a1a2e; }
</style>
