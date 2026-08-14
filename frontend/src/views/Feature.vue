<template>
  <div>
    <el-card shadow="never">
      <template #header><span>特征工程分析</span></template>
      <el-form inline>
        <el-form-item label="区域">
          <el-select v-model="region" style="width:120px">
            <el-option v-for="r in regions" :key="r" :label="r" :value="r" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadFeatures" :loading="loading">分析特征</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div v-if="features" style="margin-top:16px">
      <el-row :gutter="16">
        <el-col :span="12">
          <el-card shadow="never">
            <template #header><span>特征重要性排序</span></template>
            <div ref="importanceRef" style="height:400px"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="never">
            <template #header><span>特征相关性热力图</span></template>
            <div ref="heatmapRef" style="height:400px"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import * as echarts from 'echarts'
import api from '../api'

const regions = ['华东', '华北', '华南', '华中', '西北', '东北']
const region = ref('华东')
const loading = ref(false)
const features = ref(null)
const importanceRef = ref(null)
const heatmapRef = ref(null)

const loadFeatures = async () => {
    loading.value = true
    try {
        const res = await api.get('/prediction/features', { params: { region: region.value } })
        if (res.success) {
            features.value = res.data
            await nextTick()
            renderImportance(res.data)
            renderHeatmap(res.data)
        }
    } finally {
        loading.value = false
    }
}

const renderImportance = (data) => {
    const chart = echarts.init(importanceRef.value)
    const items = data.featureImportance || []
    chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: 100, right: 30, top: 20, bottom: 30 },
        xAxis: { type: 'value', name: '重要性' },
        yAxis: { type: 'category', data: items.map(i => i.name).reverse() },
        series: [{
            type: 'bar',
            data: items.map(i => i.importance).reverse(),
            itemStyle: {
                color: (params) => {
                    const colors = ['#0080ff', '#00c8ff', '#2ecc71', '#f5a623', '#e74c3c', '#9b59b6', '#1abc9c', '#34495e', '#e67e22']
                    return colors[params.dataIndex % colors.length]
                }
            }
        }]
    })
}

const renderHeatmap = (data) => {
    const chart = echarts.init(heatmapRef.value)
    const names = data.featureNames || []
    const matrix = data.correlationMatrix || []
    const heatData = []
    for (let i = 0; i < names.length; i++) {
        for (let j = 0; j < names.length; j++) {
            heatData.push([i, j, matrix[i]?.[j] || 0])
        }
    }
    chart.setOption({
        tooltip: { formatter: (p) => `${names[p.data[0]]} - ${names[p.data[1]]}: ${p.data[2].toFixed(2)}` },
        grid: { left: 90, right: 40, top: 20, bottom: 80 },
        xAxis: { type: 'category', data: names, axisLabel: { rotate: 45, fontSize: 10 } },
        yAxis: { type: 'category', data: names, axisLabel: { fontSize: 10 } },
        visualMap: { min: -1, max: 1, calculable: true, orient: 'horizontal', left: 'center', bottom: 0, inRange: { color: ['#3060cf', '#fffbbc', '#c4463a'] } },
        series: [{ type: 'heatmap', data: heatData, emphasis: { itemStyle: { shadowBlur: 10 } } }]
    })
}
</script>
