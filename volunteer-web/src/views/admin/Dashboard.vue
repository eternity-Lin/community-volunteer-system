<template>
  <div>
    <h2>系统概览</h2>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6">
        <el-card>
          <div class="stat-item">
            <div class="stat-icon" style="background: #409EFF">
              <el-icon size="30"><UserFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-num">{{ stats.volunteerCount }}</div>
              <div class="stat-label">志愿者人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-item">
            <div class="stat-icon" style="background: #67C23A">
              <el-icon size="30"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-num">{{ stats.activityCount }}</div>
              <div class="stat-label">活动总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-item">
            <div class="stat-icon" style="background: #E6A23C">
              <el-icon size="30"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-num">{{ stats.recordCount }}</div>
              <div class="stat-label">报名人次</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-item">
            <div class="stat-icon" style="background: #F56C6C">
              <el-icon size="30"><Timer /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-num">{{ stats.totalHours }}</div>
              <div class="stat-label">累计服务时长</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'

const stats = ref({
  volunteerCount: 0,
  activityCount: 0,
  recordCount: 0,
  totalHours: 0
})

onMounted(() => {
  request.get('/user/list', { params: { page: 1, size: 1 } }).then(res => {
    stats.value.volunteerCount = res.data.total
  })
  request.get('/activity/list', { params: { page: 1, size: 1 } }).then(res => {
    stats.value.activityCount = res.data.total
  })
  request.get('/record/list', { params: { page: 1, size: 1 } }).then(res => {
    stats.value.recordCount = res.data.total
  })
  request.get('/service/list', { params: { page: 1, size: 1 } }).then(res => {
    stats.value.totalHours = res.data.total
  })
})
</script>

<style scoped>
.stat-item {
  display: flex;
  align-items: center;
}
.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 15px;
}
.stat-num {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}
.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 4px;
}
</style>
