<template>
  <div>
    <h2>报名记录</h2>
    <el-card style="margin-top: 20px">
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="activityTitle" label="活动名称" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'primary' : 'success'">
              {{ row.status === 0 ? '已报名' : '已签到' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="报名时间" width="160" />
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

const loadData = () => {
  loading.value = true
  request.get('/record/list', {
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
