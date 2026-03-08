<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { auditFood, deleteFood, getAdminFoodList } from '@/api/admin'

const STATUS_MAP = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '已发布', type: 'success' },
  2: { label: '已拒绝', type: 'danger' },
  3: { label: '已下架', type: 'info' }
}

const loading = ref(false)
const foods = ref([])
const total = ref(0)
const pageNum = ref(1)

const fetchFoods = async () => {
  loading.value = true
  try {
    const res = await getAdminFoodList({ pageNum: pageNum.value, pageSize: 10 })
    foods.value = res.records || []
    total.value = res.total || foods.value.length
  } catch (error) {
    ElMessage.error('获取食谱失败')
  } finally {
    loading.value = false
  }
}

onMounted(fetchFoods)

const getStatusMeta = (status) => STATUS_MAP[status] || { label: '未知状态', type: 'info' }

const handleAudit = async (row, pass) => {
  try {
    const targetStatus = pass ? 1 : 2
    await auditFood(row.id, { status: targetStatus })
    row.status = targetStatus
    ElMessage.success(pass ? '已通过审核' : '已拒绝发布')
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定下架这篇食谱吗？', '提示', { type: 'warning' })
    await deleteFood(row.id)
    row.status = 3
    ElMessage.success('已下架')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('下架失败')
    }
  }
}
</script>

<template>
  <div class="food-manage">
    <div class="card">
      <el-table :data="foods" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="食谱标题" />
        <el-table-column prop="user_nickname" label="发布者" />
        <el-table-column prop="category_name" label="分类" />
        <el-table-column prop="create_time" label="发布时间" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusMeta(row.status).type">{{ getStatusMeta(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button link type="primary" @click="handleAudit(row, true)">通过</el-button>
              <el-button link type="danger" @click="handleAudit(row, false)">拒绝</el-button>
            </template>
            <el-button v-if="row.status === 1" link type="danger" @click="handleDelete(row)">下架</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="total > 0" class="pagination">
        <el-pagination
          v-model:current-page="pageNum"
          background
          layout="prev, pager, next"
          :total="total"
          @current-change="fetchFoods"
        />
      </div>
    </div>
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