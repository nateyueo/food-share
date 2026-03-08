<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Picture, UploadFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getAdminBackgroundConfigs, updateBackgroundConfig } from '@/api/admin'

const userStore = useUserStore()
const loading = ref(false)
const configs = ref([])

const uploadUrl = computed(() => {
  const base = import.meta.env.VITE_API_BASE_URL || '/api'
  return base.endsWith('/')
    ? `${base}admin/site-config/background/upload`
    : `${base}/admin/site-config/background/upload`
})

const uploadHeaders = computed(() => {
  if (!userStore.token) {
    return {}
  }
  return { Authorization: `Bearer ${userStore.token}` }
})

const fetchConfigs = async () => {
  loading.value = true
  try {
    const res = await getAdminBackgroundConfigs()
    configs.value = (Array.isArray(res) ? res : []).map((item) => ({
      ...item,
      draftValue: item.config_value || ''
    }))
  } catch (error) {
    ElMessage.error('获取背景配置失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchConfigs()
})

const handleUploadSuccess = (item, response) => {
  if (response?.code !== 200 || !response.data) {
    ElMessage.error(response?.message || '上传失败')
    return
  }
  item.draftValue = response.data
  ElMessage.success('上传成功，请记得保存')
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

const handleSave = async (item) => {
  try {
    const res = await updateBackgroundConfig({
      config_key: item.config_key,
      config_value: item.draftValue || ''
    })
    item.config_value = res.config_value || ''
    item.draftValue = item.config_value
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleReset = async (item) => {
  item.draftValue = ''
  await handleSave(item)
}
</script>

<template>
  <div class="background-manage" v-loading="loading">
    <div class="page-header">
      <div>
        <h2>页面背景管理</h2>
        <p>支持上传本地图片或填写网络图片 URL，保存后对应页面会自动使用新背景。</p>
      </div>
    </div>

    <div class="background-grid">
      <div v-for="item in configs" :key="item.config_key" class="background-card">
        <div class="preview-box">
          <img v-if="item.draftValue" :src="item.draftValue" :alt="item.label" />
          <div v-else class="preview-empty">
            <el-icon size="28"><Picture /></el-icon>
            <span>未设置背景图</span>
          </div>
        </div>

        <div class="card-content">
          <div class="card-title">{{ item.label }}</div>
          <div class="card-key">{{ item.config_key }}</div>

          <el-upload
            name="file"
            accept="image/*"
            :show-file-list="false"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="(response) => handleUploadSuccess(item, response)"
            :on-error="handleUploadError"
          >
            <el-button plain>
              <el-icon><UploadFilled /></el-icon>
              上传图片
            </el-button>
          </el-upload>

          <el-input
            v-model="item.draftValue"
            placeholder="请输入图片 URL 或使用上传功能"
            clearable
          />

          <div class="card-actions">
            <el-button @click="handleReset(item)">恢复默认</el-button>
            <el-button type="primary" @click="handleSave(item)">保存配置</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0 0 8px;
  font-size: 24px;
  color: #111827;
}

.page-header p {
  margin: 0;
  color: #6b7280;
}

.background-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.background-card {
  background: white;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.preview-box {
  height: 180px;
  background: #f3f4f6;
}

.preview-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-empty {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #9ca3af;
}

.card-content {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.card-key {
  font-size: 12px;
  color: #9ca3af;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
