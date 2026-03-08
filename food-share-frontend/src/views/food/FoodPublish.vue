<script setup>
import { onMounted, reactive, ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Delete, Plus } from '@element-plus/icons-vue'
import { getCategories, getFoodDetail, publishFood, updateFood, uploadFoodImage } from '@/api/food'
import { usePageBackground } from '@/composables/usePageBackground'

const route = useRoute()
const router = useRouter()
const { backgroundStyle } = usePageBackground('food_publish_background')

const form = reactive(createDefaultForm())
const categories = ref([])
const loading = ref(false)
const pageLoading = ref(false)
const coverUrlInput = ref('')

const isEditMode = computed(() => Boolean(route.params.id))
const pageTitle = computed(() => (isEditMode.value ? '修改你的食谱' : '分享你的美味'))
const pageSubtitle = computed(() => (isEditMode.value ? '修改后会重新进入审核流程' : '让更多人感受到烹饪的乐趣'))
const submitText = computed(() => (isEditMode.value ? '保存修改' : '立即发布'))

onMounted(async () => {
  await loadCategories()
  if (isEditMode.value) {
    await loadFoodDetail(route.params.id)
  }
})

function createDefaultForm() {
  return {
    title: '',
    categoryId: '',
    description: '',
    cover: '',
    content: '',
    cookTime: null,
    difficulty: 1,
    tags: '',
    ingredients: [{ name: '', amount: '' }],
    steps: [{ img: '', desc: '' }]
  }
}

const loadCategories = async () => {
  try {
    categories.value = await getCategories()
  } catch (error) {
    ElMessage.error('获取分类失败')
  }
}

const loadFoodDetail = async (id) => {
  pageLoading.value = true
  try {
    const detail = await getFoodDetail(id)
    fillForm(detail)
  } catch (error) {
    ElMessage.error('获取食谱详情失败')
    router.push('/user/center')
  } finally {
    pageLoading.value = false
  }
}

const fillForm = (detail) => {
  form.title = detail.title || ''
  form.categoryId = detail.category_id || ''
  form.description = detail.description || ''
  form.cover = detail.cover || ''
  form.cookTime = detail.cook_time ?? null
  form.difficulty = detail.difficulty ?? 1
  form.tags = detail.tags || ''
  form.ingredients = detail.ingredients?.length ? detail.ingredients : [{ name: '', amount: '' }]
  form.content = buildContent(detail.steps || [])
  coverUrlInput.value = detail.cover || ''
}

const buildContent = (steps) => {
  const text = steps.map((step) => step.desc || '').filter(Boolean).join('\n\n').trim()
  return text
}

const addIngredient = () => {
  form.ingredients.push({ name: '', amount: '' })
}

const removeIngredient = (index) => {
  form.ingredients.splice(index, 1)
}

const buildSteps = () => {
  if (!form.content?.trim()) {
    return []
  }
  return [{ img: '', desc: form.content.trim() }]
}

const buildIngredients = () => {
  return form.ingredients
    .map((item) => ({ name: item.name?.trim() || '', amount: item.amount?.trim() || '' }))
    .filter((item) => item.name || item.amount)
}

const buildPayload = () => ({
  title: form.title,
  category_id: form.categoryId,
  description: form.description,
  cover: form.cover,
  cook_time: form.cookTime,
  difficulty: form.difficulty,
  tags: form.tags,
  ingredients: buildIngredients(),
  steps: buildSteps()
})

const handleSubmit = async () => {
  if (!form.title || !form.categoryId) {
    ElMessage.warning('请填写标题和分类')
    return
  }
  loading.value = true
  try {
    if (isEditMode.value) {
      await updateFood(route.params.id, buildPayload())
      ElMessage.success('修改成功，已重新提交审核')
    } else {
      await publishFood(buildPayload())
      ElMessage.success('发布成功，请等待管理员审核')
    }
    router.push('/user/center')
  } catch (error) {
    ElMessage.error(isEditMode.value ? '保存修改失败' : '发布失败')
  } finally {
    loading.value = false
  }
}

const handleCoverUpload = async (options) => {
  const rawFile = options?.file || options?.raw || options
  if (!rawFile) {
    ElMessage.error('未获取到上传文件')
    options?.onError?.(new Error('未获取到上传文件'))
    return
  }
  const formData = new FormData()
  formData.append('file', rawFile)
  try {
    const url = await uploadFoodImage(formData)
    form.cover = url
    coverUrlInput.value = url
    ElMessage.success('上传成功')
    options?.onSuccess?.(url)
  } catch (error) {
    ElMessage.error('上传失败')
    options?.onError?.(error)
  }
}

const applyCoverUrl = () => {
  const url = coverUrlInput.value.trim()
  if (!/^https?:\/\//i.test(url)) {
    ElMessage.warning('请输入有效的图片 URL')
    return
  }
  form.cover = url
  ElMessage.success('已使用网络图片')
}
</script>

<template>
  <div class="publish-container" :style="backgroundStyle" v-loading="pageLoading">
    <div class="publish-card">
      <div class="header">
        <h1>{{ pageTitle }}</h1>
        <p>{{ pageSubtitle }}</p>
      </div>

      <el-form :model="form" label-position="top">
        <section class="form-section">
          <h2 class="section-title">基本信息</h2>
          <el-form-item label="食谱标题">
            <el-input v-model="form.title" placeholder="给你的美食起个好听的名字" size="large" />
          </el-form-item>

          <el-form-item label="所属分类">
            <el-select v-model="form.categoryId" placeholder="请选择分类" size="large" style="width: 100%">
              <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
          </el-form-item>

          <el-form-item label="食谱简介">
            <el-input v-model="form.description" type="textarea" rows="3" placeholder="简单描述一下这道美食吧..." />
          </el-form-item>

          <el-form-item label="上传封面">
            <el-upload class="cover-uploader" :show-file-list="false" :http-request="handleCoverUpload">
              <div v-if="form.cover" class="preview">
                <img :src="form.cover" alt="封面预览" />
              </div>
              <div v-else class="upload-placeholder">
                <el-icon><Plus /></el-icon>
                <span>点击上传封面图</span>
              </div>
            </el-upload>
            <div class="cover-url">
              <el-input v-model="coverUrlInput" placeholder="或粘贴封面图片 URL">
                <template #append>
                  <el-button @click="applyCoverUrl">使用 URL</el-button>
                </template>
              </el-input>
            </div>
          </el-form-item>
        </section>

        <section class="form-section">
          <h2 class="section-title">详细做法 / 正文内容</h2>
          <el-form-item>
            <el-input v-model="form.content" type="textarea" rows="6" placeholder="请在这里填写详细做法或分享心得..." />
          </el-form-item>
        </section>

        <section class="form-section">
          <h2 class="section-title">食材清单（可选）</h2>
          <div v-for="(item, index) in form.ingredients" :key="index" class="ingredient-row">
            <el-input v-model="item.name" placeholder="食材名称" />
            <el-input v-model="item.amount" placeholder="用量（如 100g）" />
            <el-button type="danger" link :disabled="form.ingredients.length === 1" @click="removeIngredient(index)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
          <el-button type="primary" plain class="add-btn" @click="addIngredient">
            <el-icon><Plus /></el-icon>
            添加食材
          </el-button>
        </section>

        <div class="footer-actions">
          <el-button size="large" @click="router.push('/user/center')">返回个人中心</el-button>
          <el-button type="primary" size="large" :loading="loading" @click="handleSubmit">{{ submitText }}</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<style scoped src="./FoodPublish.css"></style>