<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Bowl } from '@element-plus/icons-vue'
import { login } from '@/api/user'
import { usePageBackground } from '@/composables/usePageBackground'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const { backgroundStyle } = usePageBackground('login_background')

const loginForm = reactive({
  username: '',
  password: ''
})

const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  loading.value = true
  try {
    const loginRes = await login({
      username: loginForm.username,
      password: loginForm.password
    })
    userStore.setUserInfo(loginRes.user, loginRes.token)
    ElMessage.success('登录成功')
    router.push('/')
  } catch {
    ElMessage.error('登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-container" :style="backgroundStyle">
    <div class="login-card">
      <div class="login-header">
        <el-icon size="40" color="#4f46e5"><Bowl /></el-icon>
        <h1>欢迎回来</h1>
        <p>登录 FoodShare 探索美食世界</p>
      </div>

      <el-form :model="loginForm" label-position="top" size="large">
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="User" />
        </el-form-item>

        <el-form-item label="密码">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <div class="form-footer">
          <el-checkbox>记住我</el-checkbox>
          <el-button link type="primary" @click="router.push('/forgot-password')">忘记密码？</el-button>
        </div>

        <el-button type="primary" class="submit-btn" :loading="loading" @click="handleLogin">
          立即登录
        </el-button>
      </el-form>

      <div class="register-link">
        还没有账号？ <router-link to="/register">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.login-card {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.05);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.login-header h1 {
  font-size: 24px;
  margin: 16px 0 8px;
  color: #1f2937;
}

.login-header p {
  color: #6b7280;
  font-size: 14px;
}

.form-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
}

.register-link {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: #6b7280;
}

.register-link a {
  color: var(--primary-color);
  text-decoration: none;
  font-weight: 600;
}
</style>