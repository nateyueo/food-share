<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Bowl } from '@element-plus/icons-vue'
import { register } from '@/api/user'
import { usePageBackground } from '@/composables/usePageBackground'

const EMAIL_MARK = '@'

const router = useRouter()
const loading = ref(false)
const { backgroundStyle } = usePageBackground('register_background')

const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  nickname: ''
})

const handleRegister = async () => {
  const username = registerForm.username.trim()
  const email = registerForm.email.trim()
  const password = registerForm.password.trim()
  const confirmPassword = registerForm.confirmPassword.trim()
  const nickname = registerForm.nickname.trim()

  if (!username || !email || !password || !confirmPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }

  if (!email.includes(EMAIL_MARK)) {
    ElMessage.warning('邮箱格式不正确')
    return
  }

  if (password !== confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }

  loading.value = true
  try {
    await register({
      username,
      email,
      password,
      confirm_password: confirmPassword,
      nickname
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch {
    ElMessage.error('注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="register-container" :style="backgroundStyle">
    <div class="register-card">
      <div class="register-header">
        <el-icon size="40" color="#4f46e5"><Bowl /></el-icon>
        <h1>加入 FoodShare</h1>
        <p>开启你的美食分享之旅</p>
      </div>

      <el-form :model="registerForm" label-position="top" size="large">
        <el-form-item label="用户名">
          <el-input v-model.trim="registerForm.username" placeholder="建议使用英文或数字" prefix-icon="User" />
        </el-form-item>

        <el-form-item label="邮箱">
          <el-input v-model.trim="registerForm.email" placeholder="请输入邮箱，如 111@qq.com" prefix-icon="Message" />
        </el-form-item>

        <el-form-item label="昵称">
          <el-input v-model.trim="registerForm.nickname" placeholder="大家如何称呼你" prefix-icon="Edit" />
        </el-form-item>

        <el-form-item label="密码">
          <el-input
            v-model.trim="registerForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-form-item label="确认密码">
          <el-input
            v-model.trim="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">
          立即注册
        </el-button>
      </el-form>

      <div class="login-link">
        已有账号？<router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.register-card {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.05);
}

.register-header {
  text-align: center;
  margin-bottom: 32px;
}

.register-header h1 {
  font-size: 24px;
  margin: 16px 0 8px;
  color: #1f2937;
}

.register-header p {
  color: #6b7280;
  font-size: 14px;
}

.submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  margin-top: 12px;
}

.login-link {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: #6b7280;
}

.login-link a {
  color: var(--primary-color);
  text-decoration: none;
  font-weight: 600;
}
</style>