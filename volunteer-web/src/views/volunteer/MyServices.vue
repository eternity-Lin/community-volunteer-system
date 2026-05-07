<template>
  <div>
    <h2>服务记录</h2>
    <el-card style="margin-top: 20px">
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="activityTitle" label="活动名称" />
        <el-table-column prop="serviceHours" label="服务时长" width="90">
          <template #default="{ row }">
            <el-tag type="success">{{ row.serviceHours }}小时</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="审核状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="记录时间" width="160" />
      </el-table>

      <el-pagination
        style="margin-top: 15px; justify-content: flex-end"
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="pageNum"
        @current-change="handlePageChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const statusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

const statusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[status] || '未知'
}

const loadData = () => {
  loading.value = true
  request.get('/service/my', {
    params: { page: pageNum.value, size: pageSize.value }
  }).then(res => {
    tableData.value = res.data.records
    total.value = res.data.total
  }).finally(() => {
    loading.value = false
  })
}

const handlePageChange = (page) => {
  pageNum.value = page
  loadData()
}

onMounted(loadData)
</script>
