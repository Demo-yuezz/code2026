<template>
  <div class="form-card">
    <el-form ref="formRef" :model="data.user" :rules="data.rules" label-width="100px" style="padding-right: 30px">
      <el-form-item prop="password" label="原密码">
        <el-input v-model="data.user.password" autocomplete="off" show-password></el-input>
      </el-form-item>
      <el-form-item prop="newPassword" label="新密码">
        <el-input v-model="data.user.newPassword" autocomplete="off" show-password></el-input>
      </el-form-item>
      <el-form-item prop="confirmPassword" label="确认新密码">
        <el-input v-model="data.user.confirmPassword" autocomplete="off" show-password></el-input>
      </el-form-item>
      <div style="text-align: center">
        <el-button type="primary" size="large" @click="updatePassword">保 存</el-button>
      </div>
    </el-form>
  </div>
</template>

<style scoped>
.form-card {
  background: #fff;
  border-radius: 14px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  width: 40%;
  margin: 0 auto;
}
.form-card :deep(.el-input__wrapper) {
  border-radius: 10px;
}
.form-card :deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 20px;
  padding: 10px 30px;
}
.form-card :deep(.el-button--large) {
  padding: 12px 40px;
}
</style>
<script setup>
import { reactive,ref } from "vue";
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import router from "@/router";


const formRef = ref()
const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
  rules: {
    password: [
      {required: true, message: '请输入原密码', trigger: 'blur'},
    ],
    newPassword: [
      {required: true, message: '请输入新密码', trigger: 'blur'},
    ],
    confirmPassword: [
      {required: true, message: '请确认新密码', trigger: 'blur'},
    ]
  }
})

const updatePassword = () => {
  if (data.user.newPassword !== data.user.confirmPassword) {
    ElMessage.warning('两次输入的新密码不同,请确认!')
    return
  }
  request.put('/updatePassword', data.user).then(res => {
    if (res.code === '200') {
      ElMessage.success('更新成功')
      logout()
    } else {
      ElMessage.error(res.msg)
    }
  })
}


const logout = () => {
  router.push('/login')
  sessionStorage.removeItem('system-user')
}
</script>
