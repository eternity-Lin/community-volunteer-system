<template>
  <div>
    <h2>志愿者管理</h2>
    <el-card style="margin-top: 20px">
      <el-form :inline="true" :model="searchForm">
        <el-form-item>
          <el-input v-model="searchForm.keyword" placeholder="搜索姓名/用户名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="phone" label="电话" />
        <el-table-column prop="address" label="住址" show-overflow-tooltip />
        <el-table-column prop="skills" label="技能" show-overflow-tooltip />
        <el-table-column prop="totalHours" label="累计时长" width="90">
          <template #default="{ row }">
            <el-tag type="success">{{ row.totalHours }}小时</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showDetail(row)">详情</el-button>
            <el-button :type="row.status === 1 ? 'danger' : 'success'" size="small" @click="toggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" title="志愿者详情" width="500px">
      <el-form :model="detailForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="detailForm.username" disabled />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="detailForm.realName" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="detailForm.phone" />
        </el-form-item>
        <el-form-item label="住址">
          <el-input v-model="detailForm.address" />
        </el-form-item>
        <el-form-item label="技能">
          <el-input v-model="detailForm.skills" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="detailForm.introduction" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveDetail">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../../utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchForm = reactive({ keyword: '' })
const dialogVisible = ref(false)
const detailForm = reactive({})

const loadData = () => {
  loading.value = true
  request.get('/user/list', {
    params: { page: pageNum.value, size: pageSize.value, keyword: searchForm.keyword }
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

const showDetail = (row) => {
  Object.assign(detailForm, row)
  dialogVisible.value = true
}

const saveDetail = () => {
  request.put(`/user/${detailForm.id}`, detailForm).then(() => {
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  })
}

const toggleStatus = (row) => {
  const action = row.status === 1 ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${action}该志愿者吗？`, '提示', { type: 'warning' }).then(() => {
    request.put(`/user/${row.id}/status`, { status: row.status === 1 ? 0 : 1 }).then(() => {
      ElMessage.success(`${action}成功`)
      loadData()
    })
  })
}

onMounted(loadData)
</script>
