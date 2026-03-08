<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Bowl } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import FoodCard from '@/components/FoodCard.vue'
import { getCategories, getHotFoods } from '@/api/food'
import { usePageBackground } from '@/composables/usePageBackground'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const categories = ref([])
const hotFoods = ref([])
const searchKeyword = ref('')
const { backgroundStyle } = usePageBackground('home_background')

const handleSearch = () => {
  router.push({ path: '/food/list', query: { keyword: searchKeyword.value } })
}

const goToLogin = () => router.push('/login')
const goToRegister = () => router.push('/register')
const goToPublish = () => router.push('/food/publish')

const handleLogout = () => {
  userStore.logout()
  router.push('/')
}

const fetchHomeData = async () => {
  try {
    const catsRes = await getCategories()
    categories.value = catsRes || []

    const hotRes = await getHotFoods()
    hotFoods.value = hotRes || []
  } catch (error) {
    ElMessage.error('获取首页数据失败')
  }
}

onMounted(() => {
  fetchHomeData()
})
</script>

<template>
  <div class="home-container" :style="backgroundStyle">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/')">
          <el-icon size="28" color="#4f46e5"><Bowl /></el-icon>
          <span>FoodShare</span>
        </div>

        <div class="nav-links">
          <router-link to="/food/list">全部食谱</router-link>
          <router-link v-if="userStore.token" to="/food/publish">发布分享</router-link>
        </div>

        <div class="search-bar">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索你想吃的..."
            prefix-icon="Search"
            @keyup.enter="handleSearch"
          />
        </div>

        <div class="user-actions">
          <template v-if="!userStore.token">
            <el-button link @click="goToLogin">登录</el-button>
            <el-button type="primary" round @click="goToRegister">注册</el-button>
          </template>
          <template v-else>
            <el-dropdown trigger="click">
              <div class="avatar-wrap">
                <el-avatar :size="36" :src="userStore.user?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                <span class="nickname">{{ userStore.user?.nickname || userStore.user?.username }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/user/center')">个人中心</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.user?.role === 1" @click="router.push('/admin/dashboard')">管理后台</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </div>
      </div>
    </header>

    <main class="main-content">
      <section class="hero">
        <div class="hero-inner">
          <h1>发现美食，分享快乐</h1>
          <p>在这里，每一份食谱都是一段故事。加入我们的社区，记录你的厨艺点滴。</p>
          <div class="hero-btns">
            <el-button type="primary" size="large" round @click="goToPublish">开始发布</el-button>
            <el-button size="large" round @click="router.push('/food/list')">浏览食谱</el-button>
          </div>
        </div>
      </section>

      <section class="section categories" v-if="categories.length > 0">
        <h2 class="section-title">美食分类</h2>
        <div class="category-grid">
          <div
            v-for="cat in categories"
            :key="cat.id"
            class="category-item"
            @click="router.push({ path: '/food/list', query: { categoryId: cat.id } })"
          >
            <div class="cat-icon-box">
              <el-image v-if="cat.icon" :src="cat.icon" style="width: 32px; height: 32px" />
              <el-icon v-else size="24"><Bowl /></el-icon>
            </div>
            <span>{{ cat.name }}</span>
          </div>
        </div>
      </section>

      <section class="section hot-foods">
        <div class="section-header">
          <h2 class="section-title">今日热门</h2>
          <router-link to="/food/list?sort=hot" class="view-more">查看更多</router-link>
        </div>
        <div class="food-grid">
          <FoodCard
            v-for="food in hotFoods"
            :key="food.id"
            :food="food"
          />
        </div>
      </section>
    </main>

    <footer class="footer">
      <p>© 2026 FoodShare. 让每一餐都充满爱。</p>
    </footer>
  </div>
</template>

<style scoped src="./HomePage.css"></style>
