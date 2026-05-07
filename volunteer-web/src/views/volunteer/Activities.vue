<template>
  <div>
    <h2>志愿活动</h2>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="8" v-for="item in activityList" :key="item.id">
        <el-card style="margin-bottom: 20px" :class="{ 'disabled': isFullOrEnded(item) }">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span style="font-weight: bold">{{ item.title }}</span>
              <el-tag :type="statusType(item.status)">{{ statusText(item.status) }}</el-tag>
            </div>
          </template>
          <div class="activity-info">
            <p><el-icon><Location /></el-icon> {{ item.location }}</p>
            <p><el-icon><Clock /></el-icon> {{ item.startTime }} ~ {{ item.endTime }}</p>
            <p><el-icon><User /></el-icon> 已报名: {{ item.joinedNum }} / {{ item.recruitNum }}</p>
            <p class="content">{{ item.content }}</p>
          </div>
          <div style="margin-top: 15px; text-align: right">
            <el-button
              v-if="!item.joined"
              type="primary"
              :disabled="isFullOrEnded(item)"
              @click="join(item)"
            >{{ joinButtonText(item) }}</el-button>
            <el-button v-else type="danger" @click="cancel(item)">取消报名</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'
import { ElMessage } from 'element-plus'

const activityList = ref([])

const isFullOrEnded = (item) => {
  return item.status === 2 || item.status === 3 || item.joinedNum >= item.recruitNum
}

const joinButtonText = (item) => {
  if (item.status === 2) return '已结束'
  if (item.status === 3) return '已下架'
  if (item.joinedNum >= item.recruitNum) return '已满员'
  return '立即报名'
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
  request.get('/activity/available').then(res => {
    const list = res.data
    const promises = list.map(item =>
      request.get(`/activity/${item.id}/joined`).then(r => {
        item.joined = r.data
        return item
      })
    )
    Promise.all(promises).then(result => {
      activityList.value = result
    })
  })
}

const join = (item) => {
  request.post(`/activity/${item.id}/join`).then(() => {
    ElMessage.success('报名成功')
    loadData()
  })
}

const cancel = (item) => {
  request.post(`/activity/${item.id}/cancel`).then(() => {
    ElMessage.success('取消报名成功')
    loadData()
  })
}

onMounted(loadData)
</script>

<style scoped>
.activity-info p {
  margin: 8px 0;
  color: #666;
  font-size: 14px;
}
.activity-info .content {
  color: #999;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.disabled {
  opacity: 0.7;
}
</style>
