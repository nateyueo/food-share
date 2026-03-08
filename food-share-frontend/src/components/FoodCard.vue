<script setup>
import { useRouter } from 'vue-router'
import { User, View, Star } from '@element-plus/icons-vue'

const props = defineProps({
  food: {
    type: Object,
    required: true
  },
  clickable: {
    type: Boolean,
    default: true
  },
  onClick: {
    type: Function,
    default: null
  }
})

const router = useRouter()

const handleClick = () => {
  if (!props.clickable) {
    return
  }
  if (props.onClick) {
    props.onClick(props.food)
    return
  }
  router.push(`/food/detail/${props.food.id}`)
}
</script>

<template>
  <div class="food-card" @click="handleClick">
    <div class="cover-box">
      <el-image :src="food.cover" fit="cover" lazy>
        <template #placeholder>
          <div class="image-placeholder">加载中...</div>
        </template>
      </el-image>
      <div class="category-tag" v-if="food.category_name">{{ food.category_name }}</div>
    </div>
    <div class="content">
      <h3 class="title">{{ food.title }}</h3>
      <div class="info">
        <span class="author">
          <el-icon><User /></el-icon>
          {{ food.user_nickname }}
        </span>
        <div class="stats">
          <span>
            <el-icon><View /></el-icon>
            {{ food.view_count }}
          </span>
          <span>
            <el-icon><Star /></el-icon>
            {{ food.like_count }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.food-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  cursor: pointer;
}

.food-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
}

.cover-box {
  height: 200px;
  position: relative;
  overflow: hidden;
}

.cover-box :deep(.el-image) {
  width: 100%;
  height: 100%;
  transition: transform 0.5s;
}

.food-card:hover :deep(.el-image) {
  transform: scale(1.05);
}

.image-placeholder {
  width: 100%;
  height: 100%;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
}

.category-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  backdrop-filter: blur(4px);
}

.content {
  padding: 16px;
}

.title {
  margin: 0 0 12px;
  font-size: 18px;
  color: #1f2937;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #6b7280;
}

.author {
  display: flex;
  align-items: center;
  gap: 4px;
}

.stats {
  display: flex;
  gap: 12px;
}

.stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
