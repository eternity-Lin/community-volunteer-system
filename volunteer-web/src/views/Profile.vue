<template>
  <div>
    <h2>个人中心</h2>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card title="基本信息">
          <template #header>
            <span>基本信息</span>
          </template>
          <el-form :model="userForm" label-width="80px">
            <el-form-item label="用户名">
              <el-input v-model="userForm.username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名">
              <el-input v-model="userForm.realName" />
            </el-form-item>
            <el-form-item label="电话">
              <el-input v-model="userForm.phone" />
            </el-form-item>
            <el-form-item label="住址">
              <el-input v-model="userForm.address" />
            </el-form-item>
            <el-form-item label="技能">
              <el-input v-model="userForm.skills" />
            </el-form-item>
            <el-form-item label="简介">
              <el-input v-model="userForm.introduction" type="textarea" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveInfo">保存</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>修改密码</span>
          </template>
          <el-form :model="pwdForm" :rules="pwdRules" ref="pwdRef" label-width="100px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="changePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const userForm = reactive({})
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const pwdRef = ref()

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const loadUser = () => {
  request.get('/auth/info').then(res => {
    Object.assign(userForm, res.data)
    localStorage.setItem('user', JSON.stringify(res.data))
  })
}

const saveInfo = () => {
  request.put(`/user/${userForm.id}`, userForm).then(() => {
    ElMessage.success('保存成功')
    loadUser()
  })
}

const changePassword = () => {
  pwdRef.value.validate(valid => {
    if (valid) {
      request.put('/user/password', {
        oldPassword: pwdForm.oldPassword,
        newPassword: pwdForm.newPassword
      }).then(() => {
        ElMessage.success('密码修改成功')
        pwdRef.value.resetFields()
      })
    }
  })
}

onMounted(loadUser)
</script>
