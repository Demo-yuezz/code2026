<template>
  <div class="profile-wrapper">
    <div class="profile-card">
      <div class="card-header">
        <h2>个人信息</h2>
        <p>管理您的账号信息</p>
      </div>
      <el-form ref="formRef" :model="data.user" :rules="data.rules" label-width="100px" class="profile-form">
        <el-form-item prop="avatar" label="头像">
          <el-upload
            class="avatar-uploader"
            :action="baseUrl + '/files/upload'"
            :show-file-list="false"
            :on-success="handleFileUpload"
          >
            <img v-if="data.user.avatar" :src="data.user.avatar" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item prop="username" label="账号">
          <el-input :disabled="data.user.id !== undefined" v-model="data.user.username" placeholder="请输入账号" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="name" label="姓名">
          <el-input v-model="data.user.name" placeholder="请输入姓名" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="account" label="账户余额">
          <div class="account-display">
            <span class="currency">￥</span>
            <span class="amount">{{ data.user.account }}</span>
          </div>
        </el-form-item>
        <div class="form-actions">
          <el-button type="primary" size="large" @click="update">保存修改</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import { Plus } from "@element-plus/icons-vue";

const emit = defineEmits(['updateUser'])
const baseUrl = import.meta.env.VITE_BASE_URL
const formRef = ref()
const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
  rules: { username: [{ required: true, message: '请输入账号', trigger: 'blur' }] }
})

const loadUser = () => {
  request.get('/user/selectById/' + data.user.id).then(res => {
    data.user = res.data
    sessionStorage.setItem('system-user', JSON.stringify(res.data))
    emit('updateUser')
  })
}
loadUser()

const handleFileUpload = (res) => { data.user.avatar = res.data }

const update = () => {
  request.put('/user/update', data.user).then(res => {
    if (res.code === '200') { ElMessage.success('更新成功'); loadUser() }
    else ElMessage.error(res.msg)
  })
}
</script>

<style scoped>
.profile-wrapper {
  max-width: 600px;
  margin: 0 auto;
}

.profile-card {
  background: white;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.card-header {
  margin-bottom: 32px;
  text-align: center;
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

.profile-form {
  max-width: 420px;
  margin: 0 auto;
}

.avatar-uploader {
  display: block;
}

.avatar-uploader .avatar {
  width: 120px;
  height: 120px;
  display: block;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #f0f0f0;
}

.avatar-uploader .el-upload {
  border: 2px dashed #dcdfe6;
  border-radius: 50%;
  cursor: pointer;
  transition: border-color 0.3s;
}

.avatar-uploader .el-upload:hover {
  border-color: #667eea;
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  text-align: center;
  line-height: 120px;
}

.account-display {
  display: flex;
  align-items: baseline;
  gap: 4px;
  color: #ff4757;
}

.currency {
  font-size: 18px;
  font-weight: bold;
}

.amount {
  font-size: 28px;
  font-weight: bold;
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