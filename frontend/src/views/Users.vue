<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>用户管理</span>
        <el-input v-model="keyword" placeholder="搜索用户" style="width:200px" @keyup.enter="loadData" clearable>
          <template #append><el-button @click="loadData"><el-icon><Search /></el-icon></el-button></template>
        </el-input>
      </div>
    </template>
    <el-table :data="tableData" stripe border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="realName" label="姓名" width="120" />
      <el-table-column prop="email" label="邮箱" width="200" />
      <el-table-column prop="phone" label="电话" width="140" />
      <el-table-column prop="role" label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'">{{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" link @click="editUser(row)">编辑</el-button>
          <el-popconfirm title="确认删除?" @confirm="deleteUser(row.id)">
            <template #reference><el-button type="danger" size="small" link>删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:16px;justify-content:flex-end" v-model:current-page="page"
      v-model:page-size="size" :total="total" layout="total,sizes,prev,pager,next" @change="loadData" />
  </el-card>

  <el-dialog v-model="dialogVisible" :title="editForm.id ? '编辑用户' : '新增用户'" width="450px">
    <el-form :model="editForm" label-width="80px">
      <el-form-item label="用户名"><el-input v-model="editForm.username" /></el-form-item>
      <el-form-item label="姓名"><el-input v-model="editForm.realName" /></el-form-item>
      <el-form-item label="邮箱"><el-input v-model="editForm.email" /></el-form-item>
      <el-form-item label="电话"><el-input v-model="editForm.phone" /></el-form-item>
      <el-form-item label="角色">
        <el-select v-model="editForm.role"><el-option label="管理员" value="ADMIN" /><el-option label="普通用户" value="USER" /></el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-switch v-model="editForm.status" :active-value="1" :inactive-value="0" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="saveUser">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const tableData = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const keyword = ref('')
const dialogVisible = ref(false)
const editForm = reactive({ id: null, username: '', realName: '', email: '', phone: '', role: 'USER', status: 1 })

const loadData = async () => {
    const res = await api.get('/admin/user/list', { params: { page: page.value, size: size.value, keyword: keyword.value } })
    if (res.success) { tableData.value = res.data; total.value = res.total }
}

const editUser = (row) => {
    Object.assign(editForm, row)
    dialogVisible.value = true
}

const saveUser = async () => {
    const res = await api.put('/admin/user/update', editForm)
    if (res.success) { ElMessage.success('保存成功'); dialogVisible.value = false; loadData() }
}

const deleteUser = async (id) => {
    const res = await api.delete(`/admin/user/delete/${id}`)
    if (res.success) { ElMessage.success('删除成功'); loadData() }
}

onMounted(loadData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
