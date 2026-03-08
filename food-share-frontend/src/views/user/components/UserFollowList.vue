<script setup>
const props = defineProps({
  users: {
    type: Array,
    default: () => []
  },
  mode: {
    type: String,
    required: true
  },
  followingIds: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['unfollow', 'toggle'])

const isMutual = (userId) => props.followingIds.includes(userId)
</script>

<template>
  <div v-if="users.length > 0" class="follow-list">
    <div v-for="user in users" :key="user.id" class="follow-item">
      <div class="follow-info">
        <el-avatar :size="52" :src="user.avatar" />
        <div class="follow-text">
          <div class="follow-name">{{ user.nickname || user.username }}</div>
          <div class="follow-sub">@{{ user.username }}</div>
        </div>
      </div>

      <div v-if="mode === 'followings'" class="follow-actions">
        <el-button type="danger" plain size="small" @click="emit('unfollow', user)">取消关注</el-button>
      </div>

      <div v-else class="follow-actions">
        <el-tag v-if="isMutual(user.id)" type="success">互关</el-tag>
        <el-button
          size="small"
          :type="isMutual(user.id) ? 'warning' : 'primary'"
          plain
          @click="emit('toggle', user)"
        >
          {{ isMutual(user.id) ? '取消关注' : '关注TA' }}
        </el-button>
      </div>
    </div>
  </div>

  <el-empty v-else :description="mode === 'followings' ? '你还没有关注任何人' : '还没有粉丝关注你'" />
</template>

<style scoped>
.follow-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 18px;
}

.follow-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  background: rgba(255, 255, 255, 0.92);
  border-radius: 16px;
  padding: 16px 18px;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.06);
}

.follow-info,
.follow-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.follow-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.follow-name {
  font-weight: 600;
  color: #0f172a;
}

.follow-sub {
  color: #64748b;
  font-size: 13px;
}

@media (max-width: 640px) {
  .follow-item {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>