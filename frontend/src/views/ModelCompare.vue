<template>
  <el-card shadow="never">
    <template #header><span>模型性能对比</span></template>
    <el-row :gutter="16">
      <el-col :span="12"><div ref="barChartRef" style="height:400px"></div></el-col>
      <el-col :span="12"><div ref="radarChartRef" style="height:400px"></div></el-col>
    </el-row>
    <el-table :data="tableData" stripe border style="margin-top:16px">
      <el-table-column prop="model_type" label="模型" width="150">
        <template #default="{ row }">
          <el-tag>{{ modelMap[row.model_type] || row.model_type }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="avgError" label="平均误差率(%)" />
      <el-table-column prop="avgMae" label="平均MAE" />
      <el-table-column prop="avgRmse" label="平均RMSE" />
      <el-table-column prop="cnt" label="预测次数" />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import api from '../api'

const modelMap = { RANDOM_FOREST: '随机森林', LSTM: 'LSTM', CNN: 'CNN' }
const tableData = ref([])
const barChartRef = ref(null)
const radarChartRef = ref(null)

onMounted(async () => {
    const res = await api.get('/data/model/comparison')
    if (res.success) {
        tableData.value = res.data || []
        renderCharts(res.data || [])
    }
})

const renderCharts = (data) => {
    // 柱状对比图
    const barChart = echarts.init(barChartRef.value)
    const models = data.map(d => modelMap[d.model_type] || d.model_type)
    barChart.setOption({
        title: { text: '误差指标对比', left: 'center' },
        tooltip: { trigger: 'axis' },
        legend: { bottom: 0, data: ['误差率(%)', 'MAE', 'RMSE'] },
        grid: { left: 60, right: 20, top: 50, bottom: 50 },
        xAxis: { type: 'category', data: models },
        yAxis: { type: 'value' },
        series: [
            { name: '误差率(%)', type: 'bar', data: data.map(d => d.avgError), itemStyle: { color: '#e74c3c' } },
            { name: 'MAE', type: 'bar', data: data.map(d => d.avgMae), itemStyle: { color: '#f5a623' } },
            { name: 'RMSE', type: 'bar', data: data.map(d => d.avgRmse), itemStyle: { color: '#9b59b6' } }
        ]
    })

    // 雷达图
    const radarChart = echarts.init(radarChartRef.value)
    const maxError = Math.max(...data.map(d => parseFloat(d.avgError) || 10)) * 1.5
    const maxMae = Math.max(...data.map(d => parseFloat(d.avgMae) || 1000)) * 1.5
    const maxRmse = Math.max(...data.map(d => parseFloat(d.avgRmse) || 1000)) * 1.5
    const maxCnt = Math.max(...data.map(d => parseInt(d.cnt) || 50)) * 1.5
    radarChart.setOption({
        title: { text: '多维度性能雷达', left: 'center' },
        tooltip: {},
        legend: { bottom: 0, data: models },
        radar: {
            indicator: [
                { name: '准确率', max: 100 },
                { name: '误差率', max: maxError },
                { name: 'MAE', max: maxMae },
                { name: 'RMSE', max: maxRmse },
                { name: '样本数', max: maxCnt }
            ]
        },
        series: [{
            type: 'radar',
            data: data.map(d => ({
                name: modelMap[d.model_type] || d.model_type,
                value: [100 - (parseFloat(d.avgError) || 0), parseFloat(d.avgError) || 0, parseFloat(d.avgMae) || 0, parseFloat(d.avgRmse) || 0, parseInt(d.cnt) || 0]
            }))
        }]
    })
}
</script>
