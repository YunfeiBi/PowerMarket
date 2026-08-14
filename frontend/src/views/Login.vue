<template>
  <div class="login-container">
    <div class="login-bg">
      <div class="grid-overlay"></div>
    </div>
    <div class="login-card">
      <div class="login-header">
        <div class="logo-icon">
          <el-icon :size="40"><Lightning /></el-icon>
        </div>
        <h1>智能电力市场预测管理系统</h1>
        <p>Intelligent Power Market Prediction System</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="form.username" prefix-icon="User" placeholder="请输入用户名" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" prefix-icon="Lock" type="password" placeholder="请输入密码" size="large" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">登 录</el-button>
      </el-form>
      <div class="login-footer">
        <span>默认账号: admin / admin123</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store'
import api from '../api'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
    await formRef.value.validate()
    loading.value = true
    try {
        const res = await api.post('/auth/login', form)
        if (res.success) {
            userStore.setUser(res.data)
            ElMessage.success('登录成功')
            router.push('/dashboard')
        } else {
            ElMessage.error(res.message)
        }
    } catch (e) {
        ElMessage.error('登录失败')
    } finally {
        loading.value = false
    }
}
</script>

<style scoped>
.login-container {
    width: 100vw; height: 100vh; display: flex; align-items: center; justify-content: center;
    background: linear-gradient(135deg, #0c1426 0%, #1a2940 50%, #0d2137 100%);
    position: relative; overflow: hidden;
}
.login-bg { position: absolute; inset: 0; }
.grid-overlay {
    position: absolute; inset: 0;
    background-image: linear-gradient(rgba(0,200,255,0.05) 1px, transparent 1px),
                      linear-gradient(90deg, rgba(0,200,255,0.05) 1px, transparent 1px);
    background-size: 40px 40px;
}
.login-card {
    background: rgba(15,25,45,0.85); border: 1px solid rgba(0,200,255,0.2);
    border-radius: 16px; padding: 50px 40px; width: 420px;
    backdrop-filter: blur(20px); box-shadow: 0 20px 60px rgba(0,0,0,0.5);
    z-index: 1;
}
.login-header { text-align: center; margin-bottom: 40px; }
.logo-icon { color: #00c8ff; margin-bottom: 15px; }
.login-header h1 { color: #e0f0ff; font-size: 22px; margin-bottom: 8px; }
.login-header p { color: #6090b0; font-size: 12px; letter-spacing: 1px; }
.login-btn { width: 100%; height: 46px; font-size: 16px; background: linear-gradient(135deg, #0080ff, #00c8ff); border: none; }
.login-btn:hover { background: linear-gradient(135deg, #0060dd, #00a8dd); }
.login-footer { text-align: center; margin-top: 20px; color: #5080a0; font-size: 12px; }
:deep(.el-input__wrapper) { background: rgba(0,50,100,0.3); border: 1px solid rgba(0,200,255,0.15); }
:deep(.el-input__inner) { color: #c0e0ff; }
</style>
