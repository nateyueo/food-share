<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { importAvatarByUrl, uploadAvatar } from '@/api/user'

const CROP_SIZE = 280
const MAX_ZOOM = 3
const MIN_ZOOM = 1
const DEFAULT_FILE_NAME = 'avatar.png'
const TEXT = {
  title: '\u4fee\u6539\u5934\u50cf',
  uploadTab: '\u672c\u5730\u4e0a\u4f20',
  uploadDesc: '\u62d6\u62fd\u56fe\u7247\u5230\u8fd9\u91cc\uff0c\u6216\u70b9\u51fb\u9009\u62e9\u672c\u5730\u56fe\u7247',
  uploadSupport: '\u652f\u6301 PNG / JPG / WEBP / GIF',
  urlTab: '\u7f51\u7edc\u56fe\u7247',
  urlPlaceholder: '\u8bf7\u8f93\u5165\u5934\u50cf\u56fe\u7247 URL',
  importButton: '\u5bfc\u5165\u5e76\u88c1\u526a',
  zoomTitle: '\u7f29\u653e\u8c03\u6574',
  resetButton: '\u91cd\u7f6e\u4f4d\u7f6e',
  previewText: '\u62d6\u52a8\u56fe\u7247\u8c03\u6574\u4f4d\u7f6e\uff0c\u6700\u7ec8\u4f1a\u6309\u5706\u5f62\u5934\u50cf\u5c55\u793a',
  cancel: '\u53d6\u6d88',
  save: '\u4fdd\u5b58\u5934\u50cf',
  loadError: '\u56fe\u7247\u52a0\u8f7d\u5931\u8d25\uff0c\u8bf7\u66f4\u6362\u56fe\u7247\u540e\u91cd\u8bd5',
  noFile: '\u672a\u83b7\u53d6\u5230\u56fe\u7247\u6587\u4ef6',
  readError: '\u8bfb\u53d6\u56fe\u7247\u5931\u8d25',
  invalidUrl: '\u8bf7\u8f93\u5165\u6709\u6548\u7684\u56fe\u7247 URL',
  importSuccess: '\u56fe\u7247\u5df2\u5bfc\u5165\uff0c\u8bf7\u7ee7\u7eed\u88c1\u526a',
  importError: '\u5bfc\u5165\u56fe\u7247\u5931\u8d25',
  blobError: '\u751f\u6210\u5934\u50cf\u5931\u8d25',
  selectFirst: '\u8bf7\u5148\u9009\u62e9\u6216\u5bfc\u5165\u56fe\u7247',
  saveSuccess: '\u5934\u50cf\u5df2\u66f4\u65b0',
  saveError: '\u4fdd\u5b58\u5934\u50cf\u5931\u8d25'
}

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  currentAvatar: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const activeTab = ref('upload')
const urlInput = ref('')
const workingImage = ref('')
const canvasRef = ref(null)
const imageRef = ref(null)
const baseScale = ref(1)
const zoom = ref(1)
const offsetX = ref(0)
const offsetY = ref(0)
const importing = ref(false)
const saving = ref(false)
const dragging = ref(false)
const dragStart = ref({ x: 0, y: 0 })

watch(dialogVisible, (visible) => {
  if (!visible) {
    resetEditor()
    return
  }
  if (props.currentAvatar) setWorkingImage(props.currentAvatar)
})

watch([zoom, offsetX, offsetY], () => {
  clampOffsets()
  drawCanvas()
})

const resetEditor = () => {
  activeTab.value = 'upload'
  urlInput.value = ''
  workingImage.value = ''
  imageRef.value = null
  baseScale.value = 1
  zoom.value = 1
  offsetX.value = 0
  offsetY.value = 0
  dragging.value = false
}

const setWorkingImage = (source) => {
  const image = new Image()
  if (/^https?:\/\//i.test(source)) image.crossOrigin = 'anonymous'
  image.onload = () => {
    imageRef.value = image
    workingImage.value = source
    fitImage()
  }
  image.onerror = () => ElMessage.error(TEXT.loadError)
  image.src = source
}

const fitImage = () => {
  if (!imageRef.value) return
  baseScale.value = Math.max(CROP_SIZE / imageRef.value.width, CROP_SIZE / imageRef.value.height)
  zoom.value = 1
  offsetX.value = (CROP_SIZE - imageRef.value.width * baseScale.value) / 2
  offsetY.value = (CROP_SIZE - imageRef.value.height * baseScale.value) / 2
  drawCanvas()
}

const getScaledSize = () => {
  if (!imageRef.value) return { width: 0, height: 0, scale: 1 }
  const scale = baseScale.value * zoom.value
  return { scale, width: imageRef.value.width * scale, height: imageRef.value.height * scale }
}

const clampOffsets = () => {
  const { width, height } = getScaledSize()
  if (!width || !height) return
  offsetX.value = Math.min(0, Math.max(Math.min(0, CROP_SIZE - width), offsetX.value))
  offsetY.value = Math.min(0, Math.max(Math.min(0, CROP_SIZE - height), offsetY.value))
}

const drawCanvas = () => {
  if (!canvasRef.value || !imageRef.value) return
  const context = canvasRef.value.getContext('2d')
  const { scale } = getScaledSize()
  context.clearRect(0, 0, CROP_SIZE, CROP_SIZE)
  context.fillStyle = '#f8fafc'
  context.fillRect(0, 0, CROP_SIZE, CROP_SIZE)
  context.drawImage(imageRef.value, offsetX.value, offsetY.value, imageRef.value.width * scale, imageRef.value.height * scale)
}

const handleLocalChange = (uploadFile) => {
  const file = uploadFile.raw
  if (!file) {
    ElMessage.error(TEXT.noFile)
    return
  }
  const reader = new FileReader()
  reader.onload = (event) => setWorkingImage(event.target?.result || '')
  reader.onerror = () => ElMessage.error(TEXT.readError)
  reader.readAsDataURL(file)
}

const handleImportUrl = async () => {
  const url = urlInput.value.trim()
  if (!/^https?:\/\//i.test(url)) {
    ElMessage.warning(TEXT.invalidUrl)
    return
  }
  importing.value = true
  try {
    const localUrl = await importAvatarByUrl(url)
    activeTab.value = 'upload'
    setWorkingImage(localUrl)
    ElMessage.success(TEXT.importSuccess)
  } catch {
    ElMessage.error(TEXT.importError)
  } finally {
    importing.value = false
  }
}

const handlePointerDown = (event) => {
  if (!workingImage.value) return
  dragging.value = true
  dragStart.value = { x: event.clientX, y: event.clientY }
}

const handlePointerMove = (event) => {
  if (!dragging.value) return
  offsetX.value += event.clientX - dragStart.value.x
  offsetY.value += event.clientY - dragStart.value.y
  dragStart.value = { x: event.clientX, y: event.clientY }
}

const stopDragging = () => {
  dragging.value = false
}

const canvasToBlob = () => new Promise((resolve, reject) => {
  canvasRef.value?.toBlob((blob) => {
    if (blob) {
      resolve(blob)
      return
    }
    reject(new Error(TEXT.blobError))
  }, 'image/png')
})

const handleSave = async () => {
  if (!workingImage.value) {
    ElMessage.warning(TEXT.selectFirst)
    return
  }
  saving.value = true
  try {
    const blob = await canvasToBlob()
    const formData = new FormData()
    formData.append('file', new File([blob], DEFAULT_FILE_NAME, { type: 'image/png' }))
    const avatar = await uploadAvatar(formData)
    emit('success', avatar)
    dialogVisible.value = false
    ElMessage.success(TEXT.saveSuccess)
  } catch {
    ElMessage.error(TEXT.saveError)
  } finally {
    saving.value = false
  }
}

window.addEventListener('pointermove', handlePointerMove)
window.addEventListener('pointerup', stopDragging)

onBeforeUnmount(() => {
  window.removeEventListener('pointermove', handlePointerMove)
  window.removeEventListener('pointerup', stopDragging)
})
</script>

<template>
  <el-dialog v-model="dialogVisible" :title="TEXT.title" width="760px" destroy-on-close>
    <div class="editor-layout">
      <div class="source-panel">
        <el-tabs v-model="activeTab">
          <el-tab-pane :label="TEXT.uploadTab" name="upload">
            <el-upload drag :auto-upload="false" :show-file-list="false" accept="image/*" :on-change="handleLocalChange">
              <div class="upload-copy">
                <div>{{ TEXT.uploadDesc }}</div>
                <p>{{ TEXT.uploadSupport }}</p>
              </div>
            </el-upload>
          </el-tab-pane>
          <el-tab-pane :label="TEXT.urlTab" name="url">
            <el-input v-model="urlInput" :placeholder="TEXT.urlPlaceholder" clearable />
            <el-button class="url-btn" type="primary" :loading="importing" @click="handleImportUrl">{{ TEXT.importButton }}</el-button>
          </el-tab-pane>
        </el-tabs>
        <div class="slider-block">
          <div class="slider-title">{{ TEXT.zoomTitle }}</div>
          <el-slider v-model="zoom" :min="MIN_ZOOM" :max="MAX_ZOOM" :step="0.01" />
          <el-button text @click="fitImage">{{ TEXT.resetButton }}</el-button>
        </div>
      </div>
      <div class="preview-panel">
        <div class="preview-copy">{{ TEXT.previewText }}</div>
        <canvas ref="canvasRef" class="crop-canvas" :width="CROP_SIZE" :height="CROP_SIZE" @pointerdown="handlePointerDown" />
        <div class="preview-ring" />
      </div>
    </div>
    <template #footer>
      <el-button @click="dialogVisible = false">{{ TEXT.cancel }}</el-button>
      <el-button type="primary" :loading="saving" @click="handleSave">{{ TEXT.save }}</el-button>
    </template>
  </el-dialog>
</template>

<style scoped src="./AvatarEditorDialog.css"></style>