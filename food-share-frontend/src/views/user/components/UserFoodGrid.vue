<script setup>
import { computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import FoodCard from '@/components/FoodCard.vue'

const props = defineProps({
  mode: {
    type: String,
    required: true
  },
  foods: {
    type: Array,
    default: () => []
  },
  selectedIds: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits([
  'add',
  'open',
  'edit',
  'off-shelf',
  'uncollect',
  'batch-uncollect',
  'update:selectedIds'
])

const selectedProxy = computed({
  get: () => props.selectedIds,
  set: (value) => emit('update:selectedIds', value)
})

const allSelected = computed({
  get: () => props.foods.length > 0 && props.selectedIds.length === props.foods.length,
  set: (value) => emit('update:selectedIds', value ? props.foods.map((item) => item.id) : [])
})

const hasSelected = computed(() => props.selectedIds.length > 0)

const statusMap = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '已发布', type: 'success' },
  2: { label: '已拒绝', type: 'danger' },
  3: { label: '已下架', type: 'info' }
}

const getStatus = (status) => {
  return statusMap[status] || { label: '未知状态', type: 'info' }
}
</script>

<template>
  <div>
    <div v-if="mode === 'collections'" class="toolbar">
      <el-checkbox v-model="allSelected">全选</el-checkbox>
      <el-button type="danger" plain :disabled="!hasSelected" @click="emit('batch-uncollect')">批量取消收藏</el-button>
    </div>

    <div v-if="foods.length > 0" class="grid-layout">
      <div v-for="food in foods" :key="food.id" class="food-item">
        <div v-if="mode === 'collections'" class="collection-check" @click.stop>
          <el-checkbox v-model="selectedProxy" :label="food.id" />
        </div>

        <div class="status-pill">
          <el-tag :type="getStatus(food.status).type">{{ getStatus(food.status).label }}</el-tag>
        </div>

        <FoodCard :food="food" :on-click="() => emit('open', food)" />

        <div v-if="mode === 'posts'" class="action-bar">
          <el-button size="small" @click.stop="emit('edit', food)">修改</el-button>
          <el-button v-if="food.status === 1" size="small" type="warning" @click.stop="emit('off-shelf', food)">下架</el-button>
        </div>

        <el-button
          v-if="mode === 'collections'"
          class="uncollect-btn"
          size="small"
          @click.stop="emit('uncollect', food)"
        >
          取消收藏
        </el-button>
      </div>

      <button v-if="mode === 'posts'" class="add-card" type="button" @click="emit('add')">
        <el-icon size="32"><Plus /></el-icon>
        <span>发布新食谱</span>
      </button>
    </div>

    <el-empty v-else :description="mode === 'posts' ? '你还没有发布作品' : '你还没有收藏作品'" />
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 14px;
}

.grid-layout {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  margin-top: 20px;
}

.food-item {
  position: relative;
}

.collection-check,
.status-pill,
.uncollect-btn,
.action-bar {
  position: absolute;
  z-index: 3;
}

.collection-check {
  top: 12px;
  right: 12px;
  background: rgba(255, 255, 255, 0.92);
  padding: 4px 6px;
  border-radius: 10px;
}

.status-pill {
  top: 12px;
  left: 12px;
}

.uncollect-btn {
  right: 12px;
  bottom: 12px;
}

.action-bar {
  left: 12px;
  right: 12px;
  bottom: 12px;
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.add-card {
  min-height: 320px;
  border: 2px dashed #cbd5e1;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.82);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #64748b;
  cursor: pointer;
}

.add-card:hover {
  color: #2563eb;
  border-color: #2563eb;
  background: rgba(239, 246, 255, 0.92);
}
</style>