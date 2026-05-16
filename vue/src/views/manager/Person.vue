<template>
    <div class="person-wrapper">
      <div class="form-card">
        <div class="card-title">基本信息</div>
        <el-form ref="formRef" :model="data.user" :rules="data.rules" label-width="80px" style="padding-right: 30px">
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
          <div style="text-align: center">
            <el-button type="primary" size="large" @click="update">保 存</el-button>
          </div>
        </el-form>
      </div>

      <div class="form-card">
        <div class="card-title">修改密码</div>
        <el-form ref="pwdFormRef" :model="data.pwd" :rules="data.pwdRules" label-width="100px" style="padding-right: 30px">
          <el-form-item prop="password" label="原密码">
            <el-input v-model="data.pwd.password" autocomplete="off" show-password></el-input>
          </el-form-item>
          <el-form-item prop="newPassword" label="新密码">
            <el-input v-model="data.pwd.newPassword" autocomplete="off" show-password></el-input>
          </el-form-item>
          <el-form-item prop="confirmPassword" label="确认新密码">
            <el-input v-model="data.pwd.confirmPassword" autocomplete="off" show-password></el-input>
          </el-form-item>
          <div style="text-align: center">
            <el-button type="warning" size="large" @click="updatePassword">修改密码</el-button>
          </div>
        </el-form>
      </div>
    </div>
  </template>

<style scoped>
.person-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.form-card {
  background: #fff;
  border-radius: 14px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}
.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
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
.form-card :deep(.el-button--warning) {
  background: linear-gradient(135deg, #ff9500 0%, #ff7500 100%);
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

const emit = defineEmits(['updateUser'])

const baseUrl = import.meta.env.VITE_BASE_URL
const formRef = ref()
const pwdFormRef = ref()
const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
  pwd: {},
  rules: {
    username: [
      { required: true, message: '请输入账号', trigger: 'blur' },
    ]
  },
  pwdRules: {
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

const loadUser = () => {
  request.get('/admin/selectById/' + data.user.id).then(res => {
    data.user = res.data
    sessionStorage.setItem('system-user', JSON.stringify(res.data))
    emit('updateUser')
  })
}
loadUser()

const handleFileUpload = (res) => {
  data.user.avatar = res.data
}

const update = () => {
  request.put('/admin/update', data.user).then(res => {
    if (res.code === '200') {
      ElMessage.success('保存成功')
      sessionStorage.setItem('system-user', JSON.stringify(data.user))
      emit('updateUser')
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const updatePassword = () => {
  pwdFormRef.value.validate(valid => {
    if (valid) {
      if (data.pwd.newPassword !== data.pwd.confirmPassword) {
        ElMessage.warning('两次输入的新密码不同!')
        return
      }
      request.put('/updatePassword', data.user.id ? { ...data.pwd, id: data.user.id } : data.pwd).then(res => {
        if (res.code === '200') {
          ElMessage.success('密码修改成功，请重新登录')
          router.push('/login')
          sessionStorage.removeItem('system-user')
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}
</script>

<style scoped>
.avatar-uploader .avatar {
  width: 130px;
  height: 130px;
  display: block;
}
.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}
.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}
.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 130px;
  height: 130px;
  text-align: center;
}
</style>
