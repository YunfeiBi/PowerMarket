<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo" @click="isCollapse = !isCollapse">
        <el-icon :size="24"><Lightning /></el-icon>
        <span v-show="!isCollapse">电力预测系统</span>
      </div>
      <el-menu :default-active="$route.path" router :collapse="isCollapse" background-color="#0c1a2e"
               text-color="#8ab4d6" active-text-color="#00c8ff" class="side-menu">
        <el-menu-item index="/dashboard"><el-icon><DataAnalysis /></el-icon><span>系统首页</span></el-menu-item>
        <el-sub-menu index="data">
          <template #title><el-icon><Folder /></el-icon><span>数据管理</span></template>
          <el-menu-item index="/load-data"><el-icon><Histogram /></el-icon>负荷数据</el-menu-item>
          <el-menu-item index="/price-data"><el-icon><Money /></el-icon>电价数据</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="analysis">
          <template #title><el-icon><TrendCharts /></el-icon><span>数据分析</span></template>
          <el-menu-item index="/load-curve"><el-icon><DataLine /></el-icon>负荷曲线</el-menu-item>
          <el-menu-item index="/price-curve"><el-icon><PriceTag /></el-icon>电价曲线</el-menu-item>
          <el-menu-item index="/market"><el-icon><OfficeBuilding /></el-icon>市场态势</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="predict">
          <template #title><el-icon><Cpu /></el-icon><span>智能预测</span></template>
          <el-menu-item index="/prediction"><el-icon><MagicStick /></el-icon>预测执行</el-menu-item>
          <el-menu-item index="/model-compare"><el-icon><Odometer /></el-icon>模型对比</el-menu-item>
          <el-menu-item index="/feature"><el-icon><SetUp /></el-icon>特征工程</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/anomaly"><el-icon><WarningFilled /></el-icon><span>异常监测</span></el-menu-item>
        <el-menu-item index="/users" v-if="userStore.role === 'ADMIN'"><el-icon><UserFilled /></el-icon><span>用户管理</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <span class="welcome">欢迎，{{ userStore.realName || userStore.username }}</span>
          <el-dropdown @command="handleCommand">
            <el-avatar :size="36" style="background:#0080ff;cursor:pointer">
              {{ (userStore.realName || userStore.username || 'U').charAt(0) }}
            </el-avatar>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <!-- 修改密码对话框 -->
  <el-dialog v-model="pwdVisible" title="修改密码" width="400px">
    <el-form :model="pwdForm" label-width="80px">
      <el-form-item label="原密码"><el-input v-model="pwdForm.oldPassword" type="password" show-password /></el-form-item>
      <el-form-item label="新密码"><el-input v-model="pwdForm.newPassword" type="password" show-password /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="pwdVisible = false">取消</el-button>
      <el-button type="primary" @click="changePwd">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store'
import api from '../api'

const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)
const pwdVisible = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '' })

const handleCommand = (cmd) => {
    if (cmd === 'logout') {
        userStore.logout()
        router.push('/login')
    } else if (cmd === 'password') {
        pwdVisible.value = true
    }
}

const changePwd = async () => {
    const res = await api.post('/user/change-password', pwdForm)
    if (res.success) {
        ElMessage.success('密码修改成功')
        pwdVisible.value = false
    } else {
        ElMessage.error(res.message)
    }
}
</script>

<style scoped>
.layout-container { height: 100vh; }
.sidebar { background: #0c1a2e; border-right: 1px solid rgba(0,200,255,0.1); transition: width 0.3s; overflow: hidden; }
.logo { height: 60px; display: flex; align-items: center; justify-content: center; gap: 10px;
        color: #00c8ff; font-size: 16px; font-weight: bold; cursor: pointer; border-bottom: 1px solid rgba(0,200,255,0.1); }
.side-menu { border-right: none; }
:deep(.el-menu-item.is-active) { background: rgba(0,200,255,0.1) !important; border-right: 3px solid #00c8ff; }
.header { display: flex; align-items: center; justify-content: space-between; background: #fff;
          border-bottom: 1px solid #e8e8e8; box-shadow: 0 1px 4px rgba(0,0,0,0.05); }
.header-right { display: flex; align-items: center; gap: 15px; }
.welcome { color: #666; font-size: 14px; }
.main-content { background: #f0f2f5; padding: 20px; }
</style>
