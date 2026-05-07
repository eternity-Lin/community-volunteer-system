<template>
  <div>
    <h2>活动管理</h2>
    <el-card style="margin-top: 20px">
      <div style="margin-bottom: 15px">
        <el-button type="primary" @click="showAdd">发布活动</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="活动名称" />
        <el-table-column prop="location" label="活动地点" />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column label="报名情况" width="120">
          <template #default="{ row }">
            {{ row.joinedNum }} / {{ row.recruitNum }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== 3" type="warning" size="small" @click="offShelf(row)">下架</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑活动' : '发布活动'" width="600px">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="活动名称" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="招募人数" prop="recruitNum">
          <el-input-number v-model="form.recruitNum" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="活动详情" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" />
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
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  title: '',
  location: '',
  startTime: '',
  endTime: '',
  recruitNum: 10,
  content: ''
})

const formRules = {
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  recruitNum: [{ required: true, message: '请输入招募人数', trigger: 'blur' }]
}

const statusType = (status) => {
  const map = { 0: 'primary', 1: 'success', 2: 'info', 3: 'danger' }
  return map[status] || 'info'
}

const statusText = (status) => {
  const map = { 0: '未开始', 1: '进行中', 2: '已结束', 3: '已下架' }
  return map[status] || '未知'
}

const loadData = () => {
  loading.value = true
  request.get('/activity/list', {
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
  isEdit.value = false
  Object.assign(form, { title: '', location: '', startTime: '', endTime: '', recruitNum: 10, content: '' })
  dialogVisible.value = true
}

const showEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      const api = isEdit.value ? request.put(`/activity/${form.id}`, form) : request.post('/activity', form)
      api.then(() => {
        ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
        dialogVisible.value = false
        loadData()
      })
    }
  })
}

const offShelf = (row) => {
  ElMessageBox.confirm('确定要下架该活动吗？', '提示', { type: 'warning' }).then(() => {
    request.put(`/activity/${row.id}/status`, { status: 3 }).then(() => {
      ElMessage.success('下架成功')
      loadData()
    })
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该活动吗？', '提示', { type: 'warning' }).then(() => {
    request.delete(`/activity/${row.id}`).then(() => {
      ElMessage.success('删除成功')
      loadData()
    })
  })
}

onMounted(loadData)
</script>
