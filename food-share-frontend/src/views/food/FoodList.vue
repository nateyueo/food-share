<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Bowl } from '@element-plus/icons-vue'
import FoodCard from '@/components/FoodCard.vue'
import { getCategories, getFoodList } from '@/api/food'
import { usePageBackground } from '@/composables/usePageBackground'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const searchQuery = ref(route.query.keyword || '')
const activeCategory = ref(Number(route.query.categoryId) || null)
const sortBy = ref(route.query.sort || 'newest')

const categories = ref([])
const filteredFoods = ref([])
const total = ref(0)
const pageNum = ref(1)
const { backgroundStyle } = usePageBackground('food_list_background')

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res || []
  } catch (error) {
    ElMessage.error('获取分类失败')
  }
}

const handleFilter = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: 12,
      categoryId: activeCategory.value || undefined,
      keyword: searchQuery.value || undefined,
      sort: sortBy.value
    }

    const res = await getFoodList(params)
    if (res && res.records) {
      filteredFoods.value = res.records
      total.value = res.total
      return
    }

    filteredFoods.value = res || []
    total.value = filteredFoods.value.length
  } catch (error) {
    ElMessage.error('获取列表失败')
  } finally {
    loading.value = false
  }
}

watch([activeCategory, sortBy, () => route.query], () => {
  pageNum.value = 1
  handleFilter()
})

onMounted(() => {
  fetchCategories()
  handleFilter()
})

const goHome = () => router.push('/')
</script>

<template>
  <div class="list-container" :style="backgroundStyle">
    <header class="list-header">
      <div class="header-content">
        <div class="logo" @click="goHome">
          <el-icon size="24" color="#4f46e5"><Bowl /></el-icon>
          <span>FoodShare</span>
        </div>
        <div class="search-box">
          <el-input
            v-model="searchQuery"
            placeholder="搜索食谱..."
            prefix-icon="Search"
            clearable
            @change="handleFilter"
          />
        </div>
      </div>
    </header>

    <div class="main-layout">
      <aside class="filter-sidebar">
        <div class="filter-section">
          <h3 class="filter-title">全部分类</h3>
          <div class="category-list">
            <div
              class="category-tag"
              :class="{ active: activeCategory === null }"
              @click="activeCategory = null"
            >
              全部
            </div>
            <div
              v-for="cat in categories"
              :key="cat.id"
              class="category-tag"
              :class="{ active: activeCategory === cat.id }"
              @click="activeCategory = cat.id"
            >
              {{ cat.name }}
            </div>
          </div>
        </div>

        <div class="filter-section">
          <h3 class="filter-title">排序方式</h3>
          <el-radio-group v-model="sortBy" size="small">
            <el-radio-button label="newest">最新发布</el-radio-button>
            <el-radio-button label="hot">最热门</el-radio-button>
          </el-radio-group>
        </div>
      </aside>

      <main class="list-content">
        <div class="list-info" v-if="!loading">
          共找到 <span>{{ total || filteredFoods.length }}</span> 份美味食谱
        </div>

        <div v-loading="loading" class="grid-wrapper">
          <div v-if="filteredFoods.length > 0" class="food-grid">
            <FoodCard
              v-for="food in filteredFoods"
              :key="food.id"
              :food="food"
            />
          </div>
          <el-empty v-else description="暂无相关食谱，换个关键词试试吧" />

          <div class="pagination-container" v-if="total > 0">
            <el-pagination
              v-model:current-page="pageNum"
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="12"
              @current-change="handleFilter"
            />
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<style scoped>
.list-container {
  min-height: 100vh;
  background-color: #f9fafb;
}

.list-header {
  height: 64px;
  background: white;
  border-bottom: 1px solid #f3f4f6;
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  padding: 0 20px;
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-weight: 700;
  font-size: 18px;
  color: var(--primary-color);
  margin-right: 40px;
}

.search-box {
  width: 400px;
}

.search-box :deep(.el-input__wrapper) {
  border-radius: 20px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.main-layout {
  max-width: 1200px;
  margin: 24px auto;
  padding: 0 20px;
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 32px;
}

.filter-sidebar {
  position: sticky;
  top: 88px;
  height: fit-content;
}

.filter-section {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.filter-title {
  font-size: 16px;
  margin: 0 0 16px;
  color: #111827;
  font-weight: 600;
}

.category-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.category-tag {
  padding: 6px 14px;
  background: #f3f4f6;
  border-radius: 20px;
  font-size: 13px;
  color: #4b5563;
  cursor: pointer;
  transition: all 0.2s;
}

.category-tag:hover {
  background: #e5e7eb;
  color: var(--primary-color);
}

.category-tag.active {
  background: var(--primary-color);
  color: white;
}

.list-content {
  min-height: 500px;
}

.list-info {
  margin-bottom: 20px;
  font-size: 14px;
  color: #6b7280;
}

.list-info span {
  color: var(--primary-color);
  font-weight: 600;
}

.food-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.grid-wrapper {
  min-height: 400px;
}

.pagination-container {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .main-layout {
    grid-template-columns: 1fr;
  }

  .filter-sidebar {
    position: relative;
    top: 0;
  }
}
</style>
