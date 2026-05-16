<template>
  <div class="password-wrapper">
    <div class="password-card">
      <div class="card-header">
        <h2>修改密码</h2>
        <p>保护账户安全，定期更换密码</p>
      </div>
      <el-form ref="formRef" :model="data.user" :rules="data.rules" label-width="100px" class="password-form">
        <el-form-item prop="password" label="原密码">
          <el-input v-model="data.user.password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item prop="newPassword" label="新密码">
          <el-input v-model="data.user.newPassword" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item prop="confirmPassword" label="确认新密码">
          <el-input v-model="data.user.confirmPassword" show-password placeholder="请再次输入新密码" />
        </el-form-item>
        <div class="form-actions">
          <el-button type="primary" size="large" @click="updatePassword">保存修改</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import router from "@/router";

const formRef = ref()
const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
  rules: {
    password: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
    newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
    confirmPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }]
  }
})

const updatePassword = () => {
  if (data.user.newPassword !== data.user.confirmPassword) {
    ElMessage.warning('两次输入的新密码不同，请确认！')
    return
  }
  request.put('/updatePassword', data.user).then(res => {
    if (res.code === '200') { ElMessage.success('更新成功'); logout() }
    else ElMessage.error(res.msg)
  })
}

const logout = () => {
  router.push('/login')
  sessionStorage.removeItem('system-user')
}
</script>

<style scoped>
.password-wrapper {
  max-width: 500px;
  margin: 0 auto;
}

.password-card {
  background: white;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.card-header h2 {
  font-size: 24px;
  color: #333;
  margin: 0 0 8px;
}

.card-header p {
  color: #999;
  font-size: 14px;
  margin: 0;
}

.password-form {
  max-width: 360px;
  margin: 0 auto;
}

.form-actions {
  margin-top: 32px;
  text-align: center;
}

.form-actions .el-button {
  width: 200px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
}
</style>