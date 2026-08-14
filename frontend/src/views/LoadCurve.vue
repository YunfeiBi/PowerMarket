<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>负荷曲线分析</span>
        <div>
          <el-select v-model="region" style="width:120px;margin-right:10px">
            <el-option v-for="r in regions" :key="r" :label="r" :value="r" />
          </el-select>
          <el-date-picker v-model="dateRange" type="daterange" range-separator="~" start-placeholder="开始" end-placeholder="结束" style="margin-right:10px" />
          <el-button type="primary" @click="loadCurve">查询</el-button>
        </div>
      </div>
    </template>
    <div ref="chartRef" style="height:500px"></div>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import api from '../api'

const regions = ['华东', '华北', '华南', '华中', '西北', '东北']
const region = ref('华东')
const dateRange = ref(null)
const chartRef = ref(null)

const loadCurve = async () => {
    const start = dateRange.value?.[0]?.toISOString() || new Date(Date.now() - 7 * 86400000).toISOString()
    const end = dateRange.value?.[1]?.toISOString() || new Date().toISOString()
    const res = await api.get('/data/load/curve', { params: { region: region.value, startTime: start, endTime: end } })
    if (res.success) renderChart(res.data)
}

const renderChart = (data) => {
    const chart = echarts.init(chartRef.value)
    chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['平均负荷', '峰值负荷', '谷值负荷'] },
        toolbox: { feature: { saveAsImage: {}, dataZoom: {}, restore: {} } },
        dataZoom: [{ type: 'inside' }, { type: 'slider' }],
        grid: { left: 70, right: 30, top: 60, bottom: 80 },
        xAxis: { type: 'category', data: (data || []).map(d => d.time?.substring(5, 16)), axisLabel: { rotate: 45 } },
        yAxis: { type: 'value', name: '负荷 (MW)' },
        series: [
            { name: '平均负荷', type: 'line', data: (data || []).map(d => d.avgLoad), smooth: true, areaStyle: { opacity: 0.15 }, lineStyle: { color: '#0080ff' }, itemStyle: { color: '#0080ff' } },
            { name: '峰值负荷', type: 'line', data: (data || []).map(d => d.maxLoad), smooth: true, lineStyle: { color: '#e74c3c', type: 'dashed' }, itemStyle: { color: '#e74c3c' } },
            { name: '谷值负荷', type: 'line', data: (data || []).map(d => d.minLoad), smooth: true, lineStyle: { color: '#2ecc71', type: 'dashed' }, itemStyle: { color: '#2ecc71' } }
        ]
    })
}

onMounted(loadCurve)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
