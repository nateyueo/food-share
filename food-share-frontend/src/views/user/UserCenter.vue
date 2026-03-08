<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCollectedFoods, getMyFoods, offShelfFood } from '@/api/food'
import { toggleCollectFood } from '@/api/interact'
import { getFollowers, getFollowings, getUserInfo, toggleFollow, updateUserInfo } from '@/api/user'
import { usePageBackground } from '@/composables/usePageBackground'
import { useUserStore } from '@/stores/user'
import AvatarEditorDialog from './components/AvatarEditorDialog.vue'
import ProfileEditDialog from './components/ProfileEditDialog.vue'
import UserFollowList from './components/UserFollowList.vue'
import UserFoodGrid from './components/UserFoodGrid.vue'
import UserProfileHeader from './components/UserProfileHeader.vue'

const AGE_MIN = 0
const AGE_MAX = 150
const BIO_ROWS = 3
const PAGE_SIZE = 50

const router = useRouter()
const userStore = useUserStore()
const { backgroundStyle } = usePageBackground('user_center_background')
const activeTab = ref('posts')
const editVisible = ref(false)
const avatarVisible = ref(false)
const myPosts = ref([])
const myCollections = ref([])
const followings = ref([])
const followers = ref([])
const selectedIds = ref([])
const editForm = ref({ nickname: '', email: '', phone: '', bio: '', gender: 0, age: null })
const followingIds = computed(() => followings.value.map((item) => item.id))

watch(activeTab, async (value) => {
  if (value === 'posts' && myPosts.value.length === 0) await fetchMyPosts()
  if (value === 'collections' && myCollections.value.length === 0) await fetchMyCollections()
  if (value === 'followings' && followings.value.length === 0) await fetchFollowings()
  if (value === 'followers') await Promise.all([ensureFollowings(), ensureFollowers()])
})

onMounted(async () => {
  await Promise.all([refreshUserState(), fetchMyPosts()])
})

const refreshUserState = async () => {
  const user = await getUserInfo()
  userStore.setUserInfo(user, userStore.token)
}

const fetchMyPosts = async () => {
  try {
    const res = await getMyFoods({ pageNum: 1, pageSize: PAGE_SIZE })
    myPosts.value = res.records || []
  } catch {
    ElMessage.error('获取作品失败')
  }
}

const fetchMyCollections = async () => {
  try {
    const res = await getCollectedFoods({ pageNum: 1, pageSize: PAGE_SIZE })
    myCollections.value = res.records || []
  } catch {
    ElMessage.error('获取收藏失败')
  }
}

const fetchFollowings = async () => {
  try {
    followings.value = await getFollowings()
  } catch {
    ElMessage.error('获取关注列表失败')
  }
}

const fetchFollowers = async () => {
  try {
    followers.value = await getFollowers()
  } catch {
    ElMessage.error('获取粉丝列表失败')
  }
}

const ensureFollowings = async () => {
  if (followings.value.length === 0) await fetchFollowings()
}

const ensureFollowers = async () => {
  if (followers.value.length === 0) await fetchFollowers()
}

const openEditProfile = () => {
  const user = userStore.user || {}
  editForm.value = {
    nickname: user.nickname || '',
    email: user.email || '',
    phone: user.phone || '',
    bio: user.bio || '',
    gender: user.gender ?? 0,
    age: user.age ?? null
  }
  editVisible.value = true
}

const saveProfile = async () => {
  try {
    const user = await updateUserInfo({ ...editForm.value })
    userStore.setUserInfo(user, userStore.token)
    editVisible.value = false
    ElMessage.success('资料已更新')
  } catch {
    ElMessage.error('更新资料失败')
  }
}

const handleAvatarSuccess = async (avatar) => {
  userStore.setUserInfo({ ...userStore.user, avatar }, userStore.token)
  await refreshUserState()
}

const handleOpenFood = (food) => {
  if (activeTab.value === 'collections' && food.status !== 1) {
    void handleOffShelfCollection(food)
    return
  }
  router.push(`/food/detail/${food.id}`)
}

const handleOffShelfCollection = async (food) => {
  ElMessage.warning('该食谱已下架')
  try {
    await ElMessageBox.confirm('该食谱已下架，是否取消收藏？', '提示', { type: 'warning' })
    await handleUncollect(food)
  } catch {
    // ignore cancel
  }
}

const handleUncollect = async (food) => {
  try {
    await toggleCollectFood(food.id)
    myCollections.value = myCollections.value.filter((item) => item.id !== food.id)
    selectedIds.value = selectedIds.value.filter((id) => id !== food.id)
    ElMessage.success('已取消收藏')
  } catch {
    ElMessage.error('取消收藏失败')
  }
}

const handleBatchUncollect = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要取消的收藏')
    return
  }
  try {
    await ElMessageBox.confirm('确定要取消选中的收藏吗？', '提示', { type: 'warning' })
    await Promise.all(selectedIds.value.map((id) => toggleCollectFood(id)))
    myCollections.value = myCollections.value.filter((item) => !selectedIds.value.includes(item.id))
    selectedIds.value = []
    ElMessage.success('已批量取消收藏')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('批量取消失败')
  }
}

const handleEditFood = (food) => router.push(`/food/edit/${food.id}`)

const handleOffShelfFood = async (food) => {
  try {
    await ElMessageBox.confirm('确定下架这篇作品吗？下架后首页和列表页将不再展示。', '提示', { type: 'warning' })
    await offShelfFood(food.id)
    food.status = 3
    ElMessage.success('作品已下架')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('下架失败')
  }
}

const handleUnfollow = async (user) => {
  try {
    await toggleFollow(user.id)
    followings.value = followings.value.filter((item) => item.id !== user.id)
    await refreshUserState()
    ElMessage.success('已取消关注')
  } catch {
    ElMessage.error('取消关注失败')
  }
}

const handleToggleFollower = async (user) => {
  const wasFollowing = followingIds.value.includes(user.id)
  try {
    await toggleFollow(user.id)
    followings.value = wasFollowing ? followings.value.filter((item) => item.id !== user.id) : [user, ...followings.value]
    await refreshUserState()
    ElMessage.success(wasFollowing ? '已取消关注' : '已关注')
  } catch {
    ElMessage.error('操作失败')
  }
}
</script>

<template>
  <div class="user-center" :style="backgroundStyle">
    <UserProfileHeader :user="userStore.user" @edit-profile="openEditProfile" @edit-avatar="avatarVisible = true" @go-home="router.push('/')" />
    <div class="main-content">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="我的发布" name="posts">
          <UserFoodGrid mode="posts" :foods="myPosts" @add="router.push('/food/publish')" @open="handleOpenFood" @edit="handleEditFood" @off-shelf="handleOffShelfFood" />
        </el-tab-pane>
        <el-tab-pane label="我的收藏" name="collections">
          <UserFoodGrid v-model:selected-ids="selectedIds" mode="collections" :foods="myCollections" @open="handleOpenFood" @uncollect="handleUncollect" @batch-uncollect="handleBatchUncollect" />
        </el-tab-pane>
        <el-tab-pane label="我的关注" name="followings">
          <UserFollowList :users="followings" mode="followings" :following-ids="followingIds" @unfollow="handleUnfollow" />
        </el-tab-pane>
        <el-tab-pane label="我的粉丝" name="followers">
          <UserFollowList :users="followers" mode="followers" :following-ids="followingIds" @toggle="handleToggleFollower" />
        </el-tab-pane>
      </el-tabs>
    </div>
    <AvatarEditorDialog v-model="avatarVisible" :current-avatar="userStore.user?.avatar" @success="handleAvatarSuccess" />
    <ProfileEditDialog v-model="editVisible" :form="editForm" :age-min="AGE_MIN" :age-max="AGE_MAX" :bio-rows="BIO_ROWS" @save="saveProfile" />
  </div>
</template>

<style scoped>
.user-center { min-height: 100vh; background-color: #f8fafc; }
.main-content { max-width: 1100px; margin: 28px auto 0; padding: 0 20px 36px; }
.main-content :deep(.el-tabs__header) {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 18px;
  padding: 0 16px;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.06);
}
.main-content :deep(.el-tabs__content) { padding-top: 8px; }
</style>