<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Star, StarFilled, Collection, CollectionTag } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getFoodDetail } from '@/api/food'
import { getUserProfile, toggleFollow } from '@/api/user'
import { toggleLikeFood, toggleCollectFood, getComments, postComment } from '@/api/interact'
import { usePageBackground } from '@/composables/usePageBackground'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const food = ref(null)
const isLiked = ref(false)
const isCollected = ref(false)
const isFollowing = ref(false)
const authorProfile = ref(null)
const comments = ref([])
const commentContent = ref('')
const commentLoading = ref(false)
const { backgroundStyle } = usePageBackground('food_detail_background')

const isSelf = computed(() => {
  return !!(food.value && userStore.user && food.value.user_id === userStore.user.id)
})

const normalizeFood = (raw) => {
  const normalized = { ...raw }

  if (typeof normalized.ingredients === 'string') {
    try {
      normalized.ingredients = JSON.parse(normalized.ingredients)
    } catch {
      normalized.ingredients = []
    }
  }

  if (!Array.isArray(normalized.ingredients)) {
    normalized.ingredients = []
  }

  if (!Array.isArray(normalized.steps)) {
    normalized.steps = []
  }

  return normalized
}

const fetchAuthorProfile = async () => {
  if (!food.value || !food.value.user_id) {
    return
  }

  try {
    const profile = await getUserProfile(food.value.user_id)
    authorProfile.value = profile
    isFollowing.value = Boolean(profile.followed)
  } catch (error) {
    authorProfile.value = null
    isFollowing.value = false
  }
}

const fetchDetail = async () => {
  loading.value = true
  try {
    const foodId = route.params.id
    const res = await getFoodDetail(foodId)
    food.value = normalizeFood(res)

    isLiked.value = Boolean(res.liked)
    isCollected.value = Boolean(res.collected)
    await fetchAuthorProfile()
    await fetchComments()
  } catch (error) {
    ElMessage.error('获取详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})

const toggleLike = async () => {
  try {
    await toggleLikeFood(food.value.id)
    isLiked.value = !isLiked.value
    food.value.like_count += isLiked.value ? 1 : -1
    ElMessage.success(isLiked.value ? '点赞成功' : '取消点赞')
  } catch (error) {
    ElMessage.error('点赞失败')
  }
}

const toggleCollect = async () => {
  try {
    await toggleCollectFood(food.value.id)
    isCollected.value = !isCollected.value
    food.value.collect_count += isCollected.value ? 1 : -1
    ElMessage.success(isCollected.value ? '已收藏' : '取消收藏')
  } catch (error) {
    ElMessage.error('收藏失败')
  }
}

const handleFollow = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  if (isSelf.value) {
    ElMessage.warning('不能关注自己')
    return
  }
  try {
    const followed = await toggleFollow(food.value.user_id)
    isFollowing.value = Boolean(followed)
    ElMessage.success(isFollowing.value ? '已关注作者' : '已取消关注')
  } catch (error) {
    ElMessage.error('关注失败')
  }
}

const fetchComments = async () => {
  if (!food.value?.id) {
    return
  }
  try {
    const res = await getComments(food.value.id)
    comments.value = res || []
  } catch (error) {
    comments.value = []
  }
}

const handleSubmitComment = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录后评论')
    return
  }
  const content = commentContent.value.trim()
  if (!content) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commentLoading.value = true
  try {
    await postComment({ foodId: food.value.id, content })
    commentContent.value = ''
    ElMessage.success('评论成功')
    await fetchComments()
    if (food.value) {
      food.value.comment_count = (food.value.comment_count || 0) + 1
    }
  } catch (error) {
    ElMessage.error('评论失败')
  } finally {
    commentLoading.value = false
  }
}
</script>

<template>
  <div class="detail-container" v-loading="loading" :style="backgroundStyle">
    <div v-if="food" class="detail-content">
      <div class="main-card">
        <div class="header-info">
          <div class="breadcrumb" @click="router.push('/food/list')">
            <el-icon><ArrowLeft /></el-icon>
            返回列表
          </div>
          <h1 class="title">{{ food.title }}</h1>
          <div class="meta">
            <div class="author">
              <el-avatar :size="24" :src="food.user_avatar" />
              <span>{{ food.user_nickname }}</span>
            </div>
            <span class="dot">·</span>
            <span class="time">{{ food.create_time }}</span>
            <span class="dot">·</span>
            <span class="category">{{ food.category_name }}</span>
          </div>
        </div>

        <div class="hero-section">
          <div class="cover-image">
            <el-image :src="food.cover" fit="cover" />
          </div>
          <div class="description-box">
            <p class="desc-text">{{ food.description }}</p>
            <div class="stats-row">
              <div class="stat-item">
                <span class="num">{{ food.view_count }}</span>
                <span class="label">浏览量</span>
              </div>
              <div class="stat-item">
                <span class="num">{{ food.like_count }}</span>
                <span class="label">获赞</span>
              </div>
              <div class="stat-item">
                <span class="num">{{ food.collect_count }}</span>
                <span class="label">被收藏</span>
              </div>
            </div>

            <div class="actions">
              <el-button
                :type="isLiked ? 'primary' : 'default'"
                round
                size="large"
                @click="toggleLike"
              >
                <el-icon :class="{ 'is-active': isLiked }">
                  <StarFilled v-if="isLiked" />
                  <Star v-else />
                </el-icon>
                {{ isLiked ? '已点赞' : '点赞' }}
              </el-button>

              <el-button
                :type="isCollected ? 'warning' : 'default'"
                round
                size="large"
                @click="toggleCollect"
              >
                <el-icon>
                  <CollectionTag v-if="isCollected" />
                  <Collection v-else />
                </el-icon>
                {{ isCollected ? '已收藏' : '收藏' }}
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="recipe-body">
        <div class="recipe-main">
          <section class="section">
            <h2 class="section-title">所需食材</h2>
            <div class="ingredients-list">
              <div v-for="(item, index) in food.ingredients" :key="index" class="ingredient-item">
                <span class="name">{{ item.name }}</span>
                <span class="line"></span>
                <span class="amount">{{ item.amount }}</span>
              </div>
            </div>
          </section>

          <section class="section">
            <h2 class="section-title">烹饪步骤</h2>
            <div class="steps-list">
              <div v-for="(step, index) in food.steps" :key="index" class="step-card">
                <div class="step-num">STEP {{ index + 1 }}</div>
                <div class="step-content">
                  <el-image v-if="step.img" :src="step.img" fit="cover" class="step-img" />
                  <p class="step-desc">{{ step.desc }}</p>
                </div>
              </div>
            </div>
          </section>

          <section class="section">
            <div class="comment-header">
              <h2 class="section-title">评论区</h2>
              <span class="comment-count">共 {{ comments.length }} 条</span>
            </div>
            <div class="comment-form">
              <el-input
                v-model="commentContent"
                type="textarea"
                :rows="3"
                placeholder="写下你的评论..."
              />
              <div class="comment-actions">
                <el-button type="primary" :loading="commentLoading" @click="handleSubmitComment">发布评论</el-button>
              </div>
            </div>
            <div v-if="comments.length > 0" class="comment-list">
              <div v-for="comment in comments" :key="comment.id" class="comment-item">
                <el-avatar :size="36" :src="comment.user_avatar" />
                <div class="comment-body">
                  <div class="comment-meta">
                    <span class="comment-author">{{ comment.user_nickname }}</span>
                    <span class="comment-time">{{ comment.create_time }}</span>
                  </div>
                  <p class="comment-content">{{ comment.content }}</p>
                  <div v-if="comment.replies && comment.replies.length > 0" class="comment-replies">
                    <div v-for="reply in comment.replies" :key="reply.id" class="comment-reply">
                      <el-avatar :size="28" :src="reply.user_avatar" />
                      <div class="comment-body">
                        <div class="comment-meta">
                          <span class="comment-author">{{ reply.user_nickname }}</span>
                          <span class="comment-time">{{ reply.create_time }}</span>
                        </div>
                        <p class="comment-content">{{ reply.content }}</p>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="comment-empty">暂时还没有评论，快来抢沙发吧。</div>
          </section>
        </div>

        <aside class="recipe-aside">
          <div class="aside-card author-card">
            <h3 class="aside-title">关于作者</h3>
            <div class="author-info">
              <el-avatar :size="64" :src="food.user_avatar" />
              <h4>{{ food.user_nickname }}</h4>
              <p>美食创作爱好者，分享快乐生活</p>
              <el-button
                type="primary"
                plain
                round
                size="small"
                :disabled="isSelf"
                @click="handleFollow"
              >
                {{ isSelf ? '自己' : isFollowing ? '已关注' : '关注作者' }}
              </el-button>
            </div>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<style scoped src="./FoodDetail.css"></style>
