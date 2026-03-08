import { computed, onMounted, ref } from 'vue'
import { getBackgroundConfigs } from '@/api/site'

const backgroundConfigs = ref({})
let loadingPromise = null

const buildBackgroundStyle = (backgroundUrl) => {
  if (!backgroundUrl) {
    return {}
  }
  return {
    backgroundImage: `linear-gradient(rgba(255, 255, 255, 0.78), rgba(255, 255, 255, 0.78)), url("${backgroundUrl}")`,
    backgroundSize: 'cover',
    backgroundPosition: 'center',
    backgroundRepeat: 'no-repeat'
  }
}

export const loadBackgroundConfigs = async (force = false) => {
  if (!force && Object.keys(backgroundConfigs.value).length > 0) {
    return backgroundConfigs.value
  }
  if (!loadingPromise || force) {
    loadingPromise = getBackgroundConfigs()
      .then((res) => {
        backgroundConfigs.value = res && typeof res === 'object' ? res : {}
        return backgroundConfigs.value
      })
      .catch((error) => {
        if (force) {
          backgroundConfigs.value = {}
        }
        throw error
      })
      .finally(() => {
        loadingPromise = null
      })
  }
  return loadingPromise
}

export const usePageBackground = (configKey) => {
  const backgroundStyle = computed(() => buildBackgroundStyle(backgroundConfigs.value[configKey]))

  onMounted(() => {
    loadBackgroundConfigs().catch(() => {})
  })

  return { backgroundStyle }
}
