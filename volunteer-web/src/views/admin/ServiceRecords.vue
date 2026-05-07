<template>
  <div>
    <h2>时长审核</h2>
    <el-card style="margin-top: 20px">
      <div style="margin-bottom: 15px">
        <el-button type="primary" @click="showAdd">添加记录</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="activityTitle" label="活动名称" />
        <el-table-column prop="serviceHours" label="服务时长" width="90">
          <template #default="{ row }">
            <el-tag type="success">{{ row.serviceHours }}小时</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="success" size="small" @click="approve(row, 1)">通过</el-button>
            <el-button v-if="row.status === 0" type="danger" size="small" @click="approve(row, 2)">驳回</el-button>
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

    <el-dialog v-model="dialogVisible" title="添加服务记录" width="500px">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="志愿者" prop="userId">
          <el-select v-model="form.userId" placeholder="选择志愿者" style="width: 100%">
            <el-option v-for="u in volunteers" :key="u.id" :label="u.realName || u.username" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动" prop="activityId">
          <el-select v-model="form.activityId" placeholder="选择活动" style="width: 100%">
            <el-option v-for="a in activities" :key="a.id" :label="a.title" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务时长" prop="serviceHours">
          <el-input-number v-model="form.serviceHours" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../../utils/request'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  userId: null,
  activityId: null,
  serviceHours: 1,
  remark: ''
})
const volunteers = ref([])
const activities = ref([])

const formRules = {
  userId: [{ required: true, message: '请选择志愿者', trigger: 'change' }],
  activityId: [{ required: true, message: '请选择活动', trigger: 'change' }],
  serviceHours: [{ required: true, message: '请输入服务时长', trigger: 'blur' }]
}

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
  request.get('/service/list', {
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

const showAdd = () => {
  request.get('/user/list', { params: { page: 1, size: 1000 } }).then(res => {
    volunteers.value = res.data.records
  })
  request.get('/activity/list', { params: { page: 1, size: 1000 } }).then(res => {
    activities.value = res.data.records
  })
  Object.assign(form, { userId: null, activityId: null, serviceHours: 1, remark: '' })
  dialogVisible.value = true
}

const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      request.post('/service', form).then(() => {
        ElMessage.success('添加成功')
        dialogVisible.value = false
        loadData()
      })
    }
  })
}

const approve = (row, status) => {
  request.put(`/service/${row.id}/status`, { status }).then(() => {
    ElMessage.success(status === 1 ? '已通过' : '已驳回')
    loadData()
  })
}

onMounted(loadData)
</script>
