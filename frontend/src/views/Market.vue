<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>市场态势总览</span>
        <el-select v-model="region" style="width:120px" @change="loadData">
          <el-option label="全部" value="" /><el-option v-for="r in regions" :key="r" :label="r" :value="r" />
        </el-select>
      </div>
    </template>
    <el-table :data="tableData" stripe border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="statisticDate" label="统计日期" width="170" />
      <el-table-column prop="totalLoad" label="总负荷(MW)" width="130" />
      <el-table-column prop="avgPrice" label="均价(元)" width="110" />
      <el-table-column prop="peakLoad" label="峰值(MW)" width="120" />
      <el-table-column prop="valleyLoad" label="谷值(MW)" width="120" />
      <el-table-column prop="totalTrade" label="交易量(MWh)" width="140" />
      <el-table-column prop="renewableRatio" label="新能源占比(%)" width="140" />
      <el-table-column prop="region" label="区域" />
    </el-table>
    <el-pagination style="margin-top:16px;justify-content:flex-end" v-model:current-page="page"
      v-model:page-size="size" :total="total" layout="total,sizes,prev,pager,next" @change="loadData" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const regions = ['华东', '华北', '华南', '华中', '西北', '东北']
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(20)
const region = ref('')

const loadData = async () => {
    const params = { page: page.value, size: size.value }
    if (region.value) params.region = region.value
    const res = await api.get('/data/market/list', { params })
    if (res.success) { tableData.value = res.data; total.value = res.total }
}

onMounted(loadData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
