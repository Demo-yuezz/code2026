<template>
  <div class="login-wrapper">
    <div class="left-panel">
      <div class="left-content">
        <h1 class="brand-title">校园小卖部</h1>
        <p class="brand-sub">便捷生活，从这里开始</p>
        <div class="features">
          <div class="feature-item">
            <span class="feature-icon">🛒</span>
            <span>精选好物</span>
          </div>
          <div class="feature-item">
            <span class="feature-icon">⚡</span>
            <span>快速配送</span>
          </div>
          <div class="feature-item">
            <span class="feature-icon">💰</span>
            <span>实惠价格</span>
          </div>
        </div>
      </div>
    </div>
    <div class="right-panel">
      <div class="login-box">
        <div class="login-header">
          <h2>欢迎回来</h2>
          <p>登录您的账号</p>
        </div>
        <el-form :model="data.form" ref="formRef" :rules="data.rules">
          <el-form-item prop="username">
            <el-input :prefix-icon="User" size="large" v-model="data.form.username" placeholder="请输入账号" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input :prefix-icon="Lock" size="large" v-model="data.form.password" placeholder="请输入密码" show-password />
          </el-form-item>
          <el-form-item prop="role">
            <el-select size="large" style="width: 100%" v-model="data.form.role">
              <el-option value="普通用户" label="普通用户"></el-option>
              <el-option value="管理员" label="管理员"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button size="large" type="primary" style="width: 100%" @click="login">登 录</el-button>
          </el-form-item>
        </el-form>
        <div class="login-footer">
          还没有账号？请 <a href="/register">注册</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
  import { reactive, ref } from "vue";
  import { User, Lock } from "@element-plus/icons-vue";
  import request from "@/utils/request";
  import {ElMessage} from "element-plus";
  import router from "@/router";

  const data = reactive({
    form: { role: '管理员' },
    rules: {
      username: [
        { required: true, message: '请输入账号', trigger: 'blur' },
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
      ],
    }
  })

  const formRef = ref()

  const login = () => {
    formRef.value.validate((valid => {
      if (valid) {
        request.post('/login', data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success("登录成功")
            sessionStorage.setItem('system-user', JSON.stringify(res.data))
            if (res.data.role === '管理员') {
              router.push('/manager/dataManager')
            } else {
              router.push('/front/home')
            }
          } else {
            ElMessage.error(res.msg)
          }
        })
      }
    })).catch(error => {
      console.error(error)
    })
  }

</script>

<style scoped>
.login-wrapper {
  height: 100vh;
  display: flex;
  overflow: hidden;
}

.left-panel {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.left-panel::before {
  content: '';
  position: absolute;
  width: 400px;
  height: 400px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  top: -100px;
  right: -100px;
}

.left-panel::after {
  content: '';
  position: absolute;
  width: 300px;
  height: 300px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 50%;
  bottom: -80px;
  left: -80px;
}

.left-content {
  position: relative;
  z-index: 1;
  color: white;
  text-align: center;
  padding: 40px;
}

.brand-title {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 16px;
  letter-spacing: 4px;
}

.brand-sub {
  font-size: 20px;
  opacity: 0.9;
  margin-bottom: 60px;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 18px;
  background: rgba(255, 255, 255, 0.15);
  padding: 16px 24px;
  border-radius: 12px;
  backdrop-filter: blur(10px);
}

.feature-icon {
  font-size: 28px;
}

.right-panel {
  width: 480px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f8fafc;
}

.login-box {
  width: 360px;
  padding: 0 40px;
}

.login-header {
  margin-bottom: 40px;
  text-align: center;
}

.login-header h2 {
  font-size: 32px;
  font-weight: bold;
  color: #1a1a2e;
  margin-bottom: 8px;
}

.login-header p {
  color: #666;
  font-size: 16px;
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  color: #666;
}

.login-footer a {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
}

.login-footer a:hover {
  text-decoration: underline;
}

@media (max-width: 900px) {
  .left-panel {
    display: none;
  }
  .right-panel {
    width: 100%;
  }
}
</style>