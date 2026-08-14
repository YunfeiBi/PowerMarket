<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>负荷数据管理</span>
        <div>
          <el-select v-model="query.region" placeholder="区域" clearable style="width:120px;margin-right:10px">
            <el-option v-for="r in regions" :key="r" :label="r" :value="r" />
          </el-select>
          <el-date-picker v-model="query.dateRange" type="daterange" range-separator="~" start-placeholder="开始" end-placeholder="结束" style="margin-right:10px" />
          <el-button type="primary" @click="loadData">查询</el-button>
        </div>
      </div>
    </template>
    <el-table :data="tableData" stripe border style="width:100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="recordTime" label="记录时间" width="170" />
      <el-table-column prop="loadValue" label="负荷(MW)" width="120" />
      <el-table-column prop="temperature" label="温度(℃)" width="100" />
      <el-table-column prop="humidity" label="湿度(%)" width="100" />
      <el-table-column prop="windSpeed" label="风速(m/s)" width="110" />
      <el-table-column prop="dayOfWeek" label="星期" width="80" />
      <el-table-column prop="region" label="区域" width="100" />
      <el-table-column prop="dataSource" label="来源" />
      <el-table-column label="操作" width="80" fixed="right">
        <template #default="{ row }">
          <el-popconfirm title="确认删除?" @confirm="handleDelete(row.id)">
            <template #reference><el-button type="danger" size="small" link>删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:16px;justify-content:flex-end" v-model:current-page="query.page"
      v-model:page-size="query.size" :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="loadData" />
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const regions = ['华东', '华北', '华南', '华中', '西北', '东北']
const tableData = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 20, region: '', dateRange: null })

const loadData = async () => {
    const params = { page: query.page, size: query.size }
    if (query.region) params.region = query.region
    if (query.dateRange) {
        params.startTime = query.dateRange[0].toISOString()
        params.endTime = query.dateRange[1].toISOString()
    }
    const res = await api.get('/data/load/list', { params })
    if (res.success) { tableData.value = res.data; total.value = res.total }
}

const handleDelete = async (id) => {
    const res = await api.delete(`/data/load/delete/${id}`)
    if (res.success) { ElMessage.success('删除成功'); loadData() }
}

onMounted(loadData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
