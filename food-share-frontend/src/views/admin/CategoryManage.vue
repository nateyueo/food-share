<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getCategoryList, createCategory, updateCategory, deleteCategory } from '@/api/admin'

const userStore = useUserStore()
const categories = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)
const iconUrlInput = ref('')

const form = reactive({
  name: '',
  icon: '',
  sort: 0,
  status: 1,
  parent_id: 0
})

const parentOptions = computed(() => {
  const list = categories.value || []
  const filtered = currentId.value ? list.filter((item) => item.id !== currentId.value) : list
  return [{ id: 0, name: '无' }, ...filtered]
})

const uploadUrl = computed(() => {
  const base = import.meta.env.VITE_API_BASE_URL || '/api'
  return base.endsWith('/') ? `${base}admin/category/icon` : `${base}/admin/category/icon`
})

const uploadHeaders = computed(() => {
  if (!userStore.token) {
    return {}
  }
  return { Authorization: `Bearer ${userStore.token}` }
})

const resetForm = () => {
  form.name = ''
  form.icon = ''
  form.sort = 0
  form.status = 1
  form.parent_id = 0
  iconUrlInput.value = ''
}

const fetchCategories = async () => {
  loading.value = true
  try {
    const res = await getCategoryList()
    categories.value = Array.isArray(res) ? res : []
  } catch (error) {
    ElMessage.error('获取分类失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCategories()
})

const openCreate = () => {
  isEdit.value = false
  currentId.value = null
  resetForm()
  dialogVisible.value = true
}

const openEdit = (row) => {
  isEdit.value = true
  currentId.value = row.id
  form.name = row.name || ''
  form.icon = row.icon || ''
  form.sort = row.sort ?? 0
  form.status = row.status ?? 1
  form.parent_id = row.parent_id ?? 0
  iconUrlInput.value = row.icon || ''
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该分类吗？', '提示', { type: 'warning' })
    await deleteCategory(row.id)
    ElMessage.success('删除成功')
    fetchCategories()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSave = async () => {
  if (!form.name.trim()) {
    ElMessage.warning('请填写分类名称')
    return
  }

  const payload = {
    name: form.name.trim(),
    icon: form.icon.trim() || null,
    sort: form.sort,
    status: form.status,
    parent_id: form.parent_id
  }

  try {
    if (isEdit.value && currentId.value) {
      await updateCategory(currentId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await createCategory(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchCategories()
  } catch (error) {
    ElMessage.error(isEdit.value ? '更新失败' : '新增失败')
  }
}

const handleUploadSuccess = (response) => {
  if (response?.code === 200 && response.data) {
    form.icon = response.data
    iconUrlInput.value = response.data
    ElMessage.success('上传成功')
    return
  }
  ElMessage.error(response?.message || '上传失败')
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

const applyIconUrl = () => {
  const url = iconUrlInput.value.trim()
  if (!url) {
    ElMessage.warning('请输入图片URL')
    return
  }
  if (!/^https?:\/\//i.test(url) && !url.startsWith('/')) {
    ElMessage.warning('请输入有效的URL')
    return
  }
  form.icon = url
  ElMessage.success('已使用网络图片')
}
</script>

<template>
  <div class="category-manage">
    <div class="toolbar">
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>
        新增分类
      </el-button>
    </div>

    <el-table :data="categories" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名称" />
      <el-table-column label="图标" width="120">
        <template #default="{ row }">
          <el-image v-if="row.icon" :src="row.icon" style="width: 40px; height: 40px" fit="cover" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="parent_id" label="父级" width="80" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="560px">
      <el-form label-position="top">
        <el-form-item label="分类名称">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>

        <el-form-item label="图标">
          <el-upload
            class="icon-uploader"
            name="file"
            accept="image/*"
            :show-file-list="false"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
          >
            <div v-if="form.icon" class="preview">
              <img :src="form.icon" alt="图标预览" />
            </div>
            <div v-else class="upload-placeholder">
              <el-icon><Plus /></el-icon>
              <span>点击上传图标</span>
            </div>
          </el-upload>
          <div class="icon-url">
            <el-input v-model="iconUrlInput" placeholder="或粘贴图片URL">
              <template #append>
                <el-button @click="applyIconUrl">使用URL</el-button>
              </template>
            </el-input>
          </div>
        </el-form-item>

        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="父级分类">
          <el-select v-model="form.parent_id" style="width: 100%">
            <el-option v-for="item in parentOptions" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.icon-uploader {
  width: 100%;
  height: 120px;
  border: 2px dashed #e5e7eb;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  overflow: hidden;
}

.icon-uploader:hover {
  border-color: var(--primary-color);
  background-color: #f5f7ff;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #9ca3af;
}

.preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.icon-url {
  margin-top: 12px;
}
</style>
