<script setup>
const props = defineProps({
  user: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['edit-profile', 'edit-avatar', 'go-home'])

const formatGender = (gender) => {
  if (gender === 1) {
    return '男'
  }
  if (gender === 2) {
    return '女'
  }
  return '保密'
}
</script>

<template>
  <div class="profile-header">
    <div class="header-content">
      <div class="user-info">
        <button class="avatar-button" type="button" @click="emit('edit-avatar')">
          <el-avatar
            :size="104"
            :src="props.user?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
          />
          <span class="avatar-tip">点击修改头像</span>
        </button>
        <div class="text-info">
          <h1>{{ props.user?.nickname || props.user?.username }}</h1>
          <p class="bio">{{ props.user?.bio || '还没有写个人简介，快来补充一下吧。' }}</p>
          <div class="meta">
            <span>用户名：@{{ props.user?.username }}</span>
            <span>性别：{{ formatGender(props.user?.gender) }}</span>
            <span v-if="props.user?.age !== null && props.user?.age !== undefined">年龄：{{ props.user?.age }}</span>
            <span v-if="props.user?.email">邮箱：{{ props.user?.email }}</span>
          </div>
          <div class="stats">
            <span><b>{{ props.user?.food_count || 0 }}</b> 作品</span>
            <span><b>{{ props.user?.follow_count || 0 }}</b> 关注</span>
            <span><b>{{ props.user?.fans_count || 0 }}</b> 粉丝</span>
          </div>
        </div>
      </div>
        <div class="header-actions">
          <el-button round @click="emit('go-home')">返回主页</el-button>
          <el-button round @click="emit('edit-avatar')">修改头像</el-button>
          <el-button type="primary" round @click="emit('edit-profile')">编辑资料</el-button>
        </div>
    </div>
  </div>
</template>

<style scoped>
.profile-header {
  background: rgba(255, 255, 255, 0.94);
  border-bottom: 1px solid rgba(226, 232, 240, 0.9);
  backdrop-filter: blur(12px);
}

.header-content {
  max-width: 1100px;
  margin: 0 auto;
  padding: 36px 20px;
  display: flex;
  justify-content: space-between;
  gap: 24px;
  align-items: center;
}

.user-info {
  display: flex;
  gap: 24px;
  align-items: center;
}

.avatar-button {
  border: 0;
  background: transparent;
  padding: 0;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: center;
  color: #475569;
}

.avatar-tip {
  font-size: 12px;
}

.text-info h1 {
  margin: 0 0 10px;
  font-size: 30px;
  color: #0f172a;
}

.bio {
  margin: 0 0 12px;
  color: #475569;
}

.meta,
.stats,
.header-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.meta {
  font-size: 13px;
  color: #64748b;
  margin-bottom: 14px;
}

.stats {
  font-size: 14px;
  color: #334155;
}

.stats b {
  color: #0f172a;
}

.header-actions {
  justify-content: flex-end;
}

@media (max-width: 900px) {
  .header-content {
    flex-direction: column;
    align-items: flex-start;
  }

  .user-info {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-actions {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>