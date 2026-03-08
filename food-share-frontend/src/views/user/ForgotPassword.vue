<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Key, Message } from '@element-plus/icons-vue'
import { resetForgotPassword, verifyForgotPassword } from '@/api/user'
import { usePageBackground } from '@/composables/usePageBackground'

const EMAIL_MARK = '@'

const router = useRouter()
const { backgroundStyle } = usePageBackground('login_background')
const loading = ref(false)
const activeStep = ref(1)
const resetTicket = ref('')
const verifyForm = reactive({ username: '', email: '' })
const resetForm = reactive({ newPassword: '', confirmPassword: '' })

const stepTitle = computed(() => (activeStep.value === 1 ? '验证账号信息' : '设置新密码'))

const handleVerify = async () => {
  if (!verifyForm.username || !verifyForm.email) {
    ElMessage.warning('请输入用户名和绑定邮箱')
    return
  }
  if (!verifyForm.email.includes(EMAIL_MARK)) {
    ElMessage.warning('邮箱格式不正确')
    return
  }
  loading.value = true
  try {
    resetTicket.value = await verifyForgotPassword({ ...verifyForm })
    activeStep.value = 2
    ElMessage.success('验证通过，请设置新密码')
  } catch {
    ElMessage.error('账号验证失败')
  } finally {
    loading.value = false
  }
}

const handleReset = async () => {
  if (!resetForm.newPassword || !resetForm.confirmPassword) {
    ElMessage.warning('请输入新密码和确认密码')
    return
  }
  loading.value = true
  try {
    await resetForgotPassword({
      reset_ticket: resetTicket.value,
      new_password: resetForm.newPassword,
      confirm_password: resetForm.confirmPassword
    })
    ElMessage.success('密码已重置，请重新登录')
    router.push('/login')
  } catch {
    ElMessage.error('密码重置失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="forgot-container" :style="backgroundStyle">
    <div class="forgot-card">
      <div class="header">
        <el-icon size="42" color="#2563eb"><Key /></el-icon>
        <h1>忘记密码</h1>
        <p>{{ stepTitle }}</p>
      </div>

      <el-steps :active="activeStep - 1" simple class="steps">
        <el-step title="验证账号" />
        <el-step title="重置密码" />
      </el-steps>

      <div v-if="activeStep === 1">
        <el-form label-position="top" size="large">
          <el-form-item label="用户名">
            <el-input v-model="verifyForm.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="绑定邮箱">
            <el-input v-model="verifyForm.email" placeholder="请输入绑定邮箱" :prefix-icon="Message" />
          </el-form-item>
        </el-form>
        <div class="actions">
          <el-button @click="router.push('/login')">返回登录</el-button>
          <el-button type="primary" :loading="loading" @click="handleVerify">下一步</el-button>
        </div>
      </div>

      <div v-else>
        <el-alert title="账号验证通过，请设置新密码。" type="success" :closable="false" show-icon />
        <el-form label-position="top" size="large" class="reset-form">
          <el-form-item label="新密码">
            <el-input v-model="resetForm.newPassword" type="password" show-password placeholder="请输入新密码" />
          </el-form-item>
          <el-form-item label="确认密码">
            <el-input v-model="resetForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
          </el-form-item>
        </el-form>
        <div class="actions">
          <el-button @click="activeStep = 1">上一步</el-button>
          <el-button type="primary" :loading="loading" @click="handleReset">确认重置</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.forgot-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.forgot-card {
  width: 460px;
  max-width: 100%;
  background: rgba(255, 255, 255, 0.96);
  border-radius: 24px;
  padding: 36px;
  box-shadow: 0 20px 60px rgba(15, 23, 42, 0.14);
}

.header {
  text-align: center;
  margin-bottom: 24px;
}

.header h1 {
  margin: 14px 0 8px;
  font-size: 28px;
  color: #0f172a;
}

.header p {
  margin: 0;
  color: #64748b;
}

.steps {
  margin-bottom: 28px;
}

.reset-form {
  margin-top: 20px;
}

.actions {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-top: 24px;
}
</style>