<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserList, updateUserStatus } from '@/api/admin'

const loading = ref(false)
const users = ref([])
const total = ref(0)
const pageNum = ref(1)
const detailVisible = ref(false)
const selectedUser = ref(null)

const fetchUsers = async () => {
  loading.value = true
  try {
    const res = await getUserList({ pageNum: pageNum.value, pageSize: 10 })
    if (res && res.records) {
      users.value = res.records
      total.value = res.total
      return
    }

    users.value = res || []
    total.value = users.value.length
  } catch (error) {
    ElMessage.error('获取用户失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchUsers()
})

const formatGender = (gender) => {
  if (gender === 1) return '男'
  if (gender === 2) return '女'
  return '保密'
}

const openDetail = (row) => {
  selectedUser.value = row
  detailVisible.value = true
}

const toggleStatus = async (row) => {
  try {
    const targetStatus = row.status === 1 ? 0 : 1
    await updateUserStatus(row.id, { status: targetStatus })
    row.status = targetStatus
    ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
  } catch (error) {
    ElMessage.error('更新状态失败')
  }
}
</script>

<template>
  <div class="user-manage">
    <div class="card">
      <el-table :data="users" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="age" label="年龄" width="80" />
        <el-table-column label="性别" width="80">
          <template #default="{ row }">
            {{ formatGender(row.gender) }}
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            {{ row.role === 1 ? '管理员' : '普通用户' }}
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="注册时间" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.role !== 1"
              link
              :type="row.status === 1 ? 'danger' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          background
          layout="prev, pager, next"
          :total="total"
          @current-change="fetchUsers"
        />
      </div>
    </div>

    <el-dialog v-model="detailVisible" title="用户详情" width="560px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ selectedUser?.username }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ selectedUser?.nickname }}</el-descriptions-item>
        <el-descriptions-item label="年龄">{{ selectedUser?.age ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ formatGender(selectedUser?.gender) }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ selectedUser?.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ selectedUser?.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="作品数">{{ selectedUser?.food_count ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="关注数">{{ selectedUser?.follow_count ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="粉丝数">{{ selectedUser?.fans_count ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ selectedUser?.create_time || '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ selectedUser?.update_time || '-' }}</el-descriptions-item>
        <el-descriptions-item label="个人简介" :span="2">
          {{ selectedUser?.bio || '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<style scoped>
.card {
  background: white;
  padding: 24px;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>