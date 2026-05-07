<template>
  <el-container class="layout-container">
    <el-aside width="200px" class="aside">
      <div class="logo">志愿者服务平台</div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/volunteer/activities">
          <el-icon><Calendar /></el-icon>
          <span>志愿活动</span>
        </el-menu-item>
        <el-menu-item index="/volunteer/my-records">
          <el-icon><Document /></el-icon>
          <span>我的报名</span>
        </el-menu-item>
        <el-menu-item index="/volunteer/my-services">
          <el-icon><Timer /></el-icon>
          <span>服务记录</span>
        </el-menu-item>
        <el-menu-item index="/volunteer/profile">
          <el-icon><Setting /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-right">
          <span style="margin-right: 15px">{{ user.realName || user.username }}</span>
          <el-tag v-if="user.totalHours !== undefined" type="success" style="margin-right: 15px">
            累计时长: {{ user.totalHours }}小时
          </el-tag>
          <el-button type="danger" size="small" @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../../utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))

const logout = () => {
  request.get('/auth/logout').then(() => {
    localStorage.removeItem('user')
    ElMessage.success('退出成功')
    router.push('/login')
  })
}
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
}
.aside {
  background-color: #304156;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #1f2d3d;
}
.header {
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}
.main {
  background-color: #f5f7fa;
  padding: 20px;
}
</style>
