<script setup>
import { ref, onMounted, computed } from 'vue'
import { User, Files, Clock, Plus } from '@element-plus/icons-vue'
import { getDashboardStats } from '@/api/admin'
import { ElMessage } from 'element-plus'

const stats = ref([
  { title: '总用户数', value: '0', color: '#4f46e5', icon: User, key: 'user_count' },
  { title: '总食谱数', value: '0', color: '#10b981', icon: Files, key: 'food_count' },
  { title: '待审核', value: '0', color: '#f59e0b', icon: Clock, key: 'pending_food_count' },
  { title: '今日新增食谱', value: '0', color: '#3b82f6', icon: Plus, key: 'today_new_foods' }
])

const publishCounts = ref([])

const fetchStats = async () => {
  try {
    const res = await getDashboardStats()
    if (!res) {
      return
    }

    stats.value.forEach((item) => {
      if (res[item.key] !== undefined && res[item.key] !== null) {
        item.value = String(res[item.key])
      }
    })

    publishCounts.value = Array.isArray(res.recent_publish_counts) ? res.recent_publish_counts : []
  } catch (error) {
    ElMessage.error('获取统计失败')
  }
}

const chartData = computed(() => {
  const counts = publishCounts.value
  if (!counts || counts.length === 0) {
    return []
  }
  const max = Math.max(1, ...counts)
  const today = new Date()
  return counts.map((value, index) => {
    const date = new Date(today)
    date.setDate(today.getDate() - (counts.length - 1 - index))
    const label = `${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    const height = Math.round((value / max) * 100)
    return { value, height, label }
  })
})

onMounted(() => {
  fetchStats()
})
</script>

<template>
  <div class="dashboard">
    <div class="stats-grid">
      <div v-for="item in stats" :key="item.title" class="stat-card">
        <div class="stat-icon" :style="{ backgroundColor: item.color + '20', color: item.color }">
          <el-icon size="24"><component :is="item.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-label">{{ item.title }}</span>
          <span class="stat-value">{{ item.value }}</span>
        </div>
      </div>
    </div>

    <div class="chart-section">
      <div class="card">
        <h3>最近发布趋势</h3>
        <div v-if="chartData.length > 0" class="chart">
          <div v-for="item in chartData" :key="item.label" class="bar-item">
            <div class="bar" :style="{ height: item.height + '%' }"></div>
            <span class="bar-label">{{ item.label }}</span>
            <span class="bar-value">{{ item.value }}</span>
          </div>
        </div>
        <div v-else class="chart-empty">暂无数据</div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  background: white;
  padding: 24px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
}

.chart-section {
  display: grid;
  gap: 24px;
}

.card {
  background: white;
  padding: 24px;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.chart {
  height: 220px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(60px, 1fr));
  align-items: end;
  gap: 16px;
  padding: 16px 8px 8px;
  border-bottom: 1px solid #f3f4f6;
}

.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  height: 100%;
}

.bar {
  width: 100%;
  max-width: 48px;
  background: var(--primary-color);
  border-radius: 6px 6px 0 0;
  transition: height 0.4s ease;
}

.bar-label {
  font-size: 12px;
  color: #6b7280;
}

.bar-value {
  font-size: 12px;
  color: #111827;
}

.chart-empty {
  height: 220px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
}
</style>
