<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>异常监测管理</span>
          <div>
            <el-select v-model="query.severity" placeholder="严重程度" clearable style="width:120px;margin-right:10px">
              <el-option label="低" value="LOW" /><el-option label="中" value="MEDIUM" />
              <el-option label="高" value="HIGH" /><el-option label="严重" value="CRITICAL" />
            </el-select>
            <el-select v-model="query.isHandled" placeholder="状态" clearable style="width:120px;margin-right:10px">
              <el-option label="未处理" :value="0" /><el-option label="已处理" :value="1" />
            </el-select>
            <el-button type="primary" @click="loadData">查询</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" stripe border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="anomalyType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ typeMap[row.anomalyType] || row.anomalyType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="anomalyTime" label="时间" width="170" />
        <el-table-column prop="anomalyValue" label="异常值" width="120" />
        <el-table-column prop="normalRange" label="正常范围" width="120" />
        <el-table-column prop="deviation" label="偏差" width="100" />
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="severityType[row.severity]">{{ severityMap[row.severity] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="region" label="区域" width="80" />
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isHandled ? 'success' : 'danger'">{{ row.isHandled ? '已处理' : '未处理' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button v-if="!row.isHandled" type="primary" size="small" link @click="handleAnomaly(row.id)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:16px;justify-content:flex-end" v-model:current-page="query.page"
        v-model:page-size="query.size" :total="total" layout="total,sizes,prev,pager,next" @change="loadData" />
    </el-card>

    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <el-card shadow="never"><template #header><span>严重程度分布</span></template>
          <div ref="severityChartRef" style="height:300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never"><template #header><span>异常类型分布</span></template>
          <div ref="typeChartRef" style="height:300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import api from '../api'

const typeMap = { LOAD_SPIKE: '负荷突增', PRICE_SURGE: '电价飙升', DEMAND_DROP: '需求骤降' }
const severityMap = { LOW: '低', MEDIUM: '中', HIGH: '高', CRITICAL: '严重' }
const severityType = { LOW: 'info', MEDIUM: 'warning', HIGH: 'danger', CRITICAL: 'danger' }

const tableData = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, severity: '', isHandled: null })
const severityChartRef = ref(null)
const typeChartRef = ref(null)

const loadData = async () => {
    const params = { page: query.page, size: query.size }
    if (query.severity) params.severity = query.severity
    if (query.isHandled !== null && query.isHandled !== '') params.isHandled = query.isHandled
    const res = await api.get('/data/anomaly/list', { params })
    if (res.success) { tableData.value = res.data; total.value = res.total }
}

const handleAnomaly = async (id) => {
    const res = await api.put(`/data/anomaly/handle/${id}`, null, { params: { handledBy: 'admin' } })
    if (res.success) { ElMessage.success('处理成功'); loadData() }
}

const loadStats = async () => {
    const res = await api.get('/data/anomaly/stats')
    if (res.success) {
        const d = res.data
        echarts.init(severityChartRef.value).setOption({
            tooltip: { trigger: 'item' },
            series: [{ type: 'pie', radius: ['40%', '70%'], data: (d.severityDistribution || []).map(i => ({ name: severityMap[i.severity] || i.severity, value: i.cnt })) }]
        })
        echarts.init(typeChartRef.value).setOption({
            tooltip: { trigger: 'item' },
            series: [{ type: 'pie', radius: '65%', data: (d.typeDistribution || []).map(i => ({ name: typeMap[i.anomaly_type] || i.anomaly_type, value: i.cnt })) }]
        })
    }
}

onMounted(() => { loadData(); loadStats() })
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
