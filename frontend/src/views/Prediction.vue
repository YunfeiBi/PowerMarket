<template>
  <div>
    <el-card shadow="never">
      <template #header><span>智能预测引擎</span></template>
      <el-form :model="form" label-width="100px" inline>
        <el-form-item label="预测模型">
          <el-select v-model="form.modelType" style="width:180px">
            <el-option label="随机森林 (RF)" value="RANDOM_FOREST" />
            <el-option label="LSTM 神经网络" value="LSTM" />
            <el-option label="CNN 卷积网络" value="CNN" />
          </el-select>
        </el-form-item>
        <el-form-item label="预测类型">
          <el-select v-model="form.predictionType" style="width:150px">
            <el-option label="负荷预测" value="LOAD" />
            <el-option label="电价预测" value="PRICE" />
            <el-option label="需求预测" value="DEMAND" />
          </el-select>
        </el-form-item>
        <el-form-item label="预测时长">
          <el-select v-model="form.hours" style="width:120px">
            <el-option :label="'6小时'" :value="6" />
            <el-option :label="'12小时'" :value="12" />
            <el-option :label="'24小时'" :value="24" />
            <el-option :label="'48小时'" :value="48" />
          </el-select>
        </el-form-item>
        <el-form-item label="区域">
          <el-select v-model="form.region" style="width:120px">
            <el-option v-for="r in regions" :key="r" :label="r" :value="r" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="executePrediction" :loading="loading">
            <el-icon><MagicStick /></el-icon> 执行预测
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 预测结果 -->
    <div v-if="result" style="margin-top:16px">
      <el-row :gutter="16">
        <el-col :span="6" v-for="item in metrics" :key="item.label">
          <el-card shadow="never" class="metric-card">
            <div class="metric-value" :style="{ color: item.color }">{{ item.value }}</div>
            <div class="metric-label">{{ item.label }}</div>
          </el-card>
        </el-col>
      </el-row>
      <el-card shadow="never" style="margin-top:16px">
        <template #header>
          <div style="display:flex;justify-content:space-between;align-items:center">
            <span>预测结果对比图</span>
            <el-button type="warning" @click="getAiSuggestion" :loading="aiLoading" size="small">
              <el-icon><ChatDotRound /></el-icon> AI智能建议
            </el-button>
          </div>
        </template>
        <div ref="chartRef" style="height:400px"></div>
      </el-card>

      <!-- AI建议弹窗 -->
      <el-dialog v-model="aiDialogVisible" title="千问大模型 - AI智能分析建议" width="600px" top="10vh">
        <div v-if="aiLoading" style="text-align:center;padding:40px 0">
          <el-icon class="is-loading" :size="32" color="#0080ff"><Loading /></el-icon>
          <div style="margin-top:12px;color:#888">AI正在分析预测数据，请稍候...</div>
        </div>
        <div v-else class="ai-suggestion-content">
          <div class="ai-badge">
            <el-tag type="warning" size="small">千问大模型</el-tag>
            <span class="ai-model-name">Qwen3.5-Plus</span>
          </div>
          <div class="ai-text" v-html="formatAiText(aiSuggestion)"></div>
        </div>
        <template #footer>
          <el-button @click="aiDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="getAiSuggestion" :loading="aiLoading">重新分析</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import api from '../api'

const regions = ['华东', '华北', '华南', '华中', '西北', '东北']
const form = reactive({ modelType: 'LSTM', predictionType: 'LOAD', hours: 24, region: '华东' })
const loading = ref(false)
const result = ref(null)
const chartRef = ref(null)
const aiLoading = ref(false)
const aiDialogVisible = ref(false)
const aiSuggestion = ref('')

const metrics = computed(() => {
    if (!result.value) return []
    return [
        { label: '预测准确率(%)', value: result.value.accuracy, color: '#0080ff' },
        { label: '平均误差率(%)', value: result.value.avgError, color: '#e74c3c' },
        { label: 'MAE', value: result.value.avgMae, color: '#f5a623' },
        { label: 'RMSE', value: result.value.avgRmse, color: '#9b59b6' }
    ]
})

const executePrediction = async () => {
    loading.value = true
    try {
        const res = await api.post('/prediction/execute', form)
        if (res.success) {
            result.value = res.data
            ElMessage.success('预测完成')
            await nextTick()
            renderChart()
        }
    } finally {
        loading.value = false
    }
}

const getAiSuggestion = async () => {
    if (!result.value) return
    aiLoading.value = true
    aiDialogVisible.value = true
    try {
        const res = await api.post('/ai/suggestion', result.value, { timeout: 90000 })
        if (res.success) {
            aiSuggestion.value = res.data
        } else {
            aiSuggestion.value = res.message || 'AI分析失败，请重试'
        }
    } catch (e) {
        aiSuggestion.value = 'AI服务请求失败: ' + (e.message || '网络异常')
    } finally {
        aiLoading.value = false
    }
}

const formatAiText = (text) => {
    if (!text) return ''
    return text
        .replace(/\n/g, '<br>')
        .replace(/(\d+)\.\s/g, '<strong>$1. </strong>')
        .replace(/【(.+?)】/g, '<strong style="color:#0080ff">【$1】</strong>')
}

const renderChart = () => {
    const chart = echarts.init(chartRef.value)
    const preds = result.value.predictions || []
    const unitMap = { 'LOAD': 'MW', 'PRICE': '元/MWh', 'DEMAND': 'MW' }
    chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['预测值', '实际值', '误差率'] },
        grid: { left: 60, right: 60, top: 50, bottom: 40 },
        xAxis: { type: 'category', data: preds.map(p => p.time?.substring(11, 16)), axisLabel: { rotate: 30 } },
        yAxis: [
            { type: 'value', name: unitMap[form.predictionType] },
            { type: 'value', name: '误差率(%)', position: 'right' }
        ],
        series: [
            { name: '预测值', type: 'line', data: preds.map(p => p.predicted), smooth: true, lineStyle: { color: '#0080ff', width: 2 }, itemStyle: { color: '#0080ff' } },
            { name: '实际值', type: 'line', data: preds.map(p => p.actual), smooth: true, lineStyle: { color: '#2ecc71', type: 'dashed' }, itemStyle: { color: '#2ecc71' } },
            { name: '误差率', type: 'bar', yAxisIndex: 1, data: preds.map(p => p.error), itemStyle: { color: 'rgba(231,76,60,0.4)' } }
        ]
    })
}
</script>

<style scoped>
.metric-card { text-align: center; padding: 10px; }
.metric-value { font-size: 28px; font-weight: bold; }
.metric-label { font-size: 13px; color: #888; margin-top: 5px; }
.ai-suggestion-content { padding: 8px 0; }
.ai-badge { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.ai-model-name { font-size: 12px; color: #999; }
.ai-text { line-height: 1.8; font-size: 14px; color: #333; padding: 12px 16px; background: #f8f9fa; border-radius: 8px; border-left: 3px solid #e6a23c; }
</style>
