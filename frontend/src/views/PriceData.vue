<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>电价数据管理</span>
        <div>
          <el-select v-model="query.marketType" placeholder="市场类型" clearable style="width:140px;margin-right:10px">
            <el-option label="日前市场" value="DAY_AHEAD" />
            <el-option label="实时市场" value="REAL_TIME" />
          </el-select>
          <el-button type="primary" @click="loadData">查询</el-button>
        </div>
      </div>
    </template>
    <el-table :data="tableData" stripe border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="priceTime" label="时间" width="170" />
      <el-table-column prop="price" label="电价(元/MWh)" width="140" />
      <el-table-column prop="demandValue" label="需求量(MW)" width="140" />
      <el-table-column prop="supplyValue" label="供应量(MW)" width="140" />
      <el-table-column prop="marketType" label="市场类型" width="120">
        <template #default="{ row }">
          <el-tag :type="row.marketType === 'DAY_AHEAD' ? 'primary' : 'success'">
            {{ row.marketType === 'DAY_AHEAD' ? '日前' : '实时' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="region" label="区域" />
    </el-table>
    <el-pagination style="margin-top:16px;justify-content:flex-end" v-model:current-page="query.page"
      v-model:page-size="query.size" :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="loadData" />
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../api'

const tableData = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 20, marketType: '' })

const loadData = async () => {
    const params = { page: query.page, size: query.size }
    if (query.marketType) params.marketType = query.marketType
    const res = await api.get('/data/price/list', { params })
    if (res.success) { tableData.value = res.data; total.value = res.total }
}

onMounted(loadData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
