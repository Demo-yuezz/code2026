<template>
  <div class="person-center">
    <div class="person-card">
      <div class="user-profile">
        <img :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="" class="avatar">
        <div class="user-info">
          <div class="user-name">{{ data.user.name }}</div>
          <div class="user-account">账户余额：<span class="balance">￥{{ data.user.account }}</span></div>
        </div>
      </div>
    </div>

    <div class="menu-grid">
      <div class="menu-item" @click="router.push('/front/userRecharge')">
        <div class="menu-icon" style="background: linear-gradient(135deg, #667eea, #764ba2);">
          <span>💰</span>
        </div>
        <div class="menu-text">我的充值</div>
      </div>
      <div class="menu-item" @click="router.push('/front/userCollect')">
        <div class="menu-icon" style="background: linear-gradient(135deg, #ff6b6b, #ee5a5a);">
          <span>❤️</span>
        </div>
        <div class="menu-text">我的收藏</div>
      </div>
      <div class="menu-item" @click="router.push('/front/userComment')">
        <div class="menu-icon" style="background: linear-gradient(135deg, #4ecdc4, #44a08d);">
          <span>⭐</span>
        </div>
        <div class="menu-text">我的评论</div>
      </div>
      <div class="menu-item" @click="router.push('/front/person')">
        <div class="menu-icon" style="background: linear-gradient(135deg, #f093fb, #f5576c);">
          <span>👤</span>
        </div>
        <div class="menu-text">个人信息</div>
      </div>
      <div class="menu-item" @click="router.push('/front/password')">
        <div class="menu-icon" style="background: linear-gradient(135deg, #ffa940, #ff9500);">
          <span>🔒</span>
        </div>
        <div class="menu-text">修改密码</div>
      </div>
      <div class="menu-item" @click="logout">
        <div class="menu-icon" style="background: linear-gradient(135deg, #ff4d4f, #ff7a45);">
          <span>🚪</span>
        </div>
        <div class="menu-text">退出登录</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import router from "@/router";
import { ElMessage } from "element-plus";
import request from "@/utils/request";

const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}')
})

onMounted(() => {
  request.get('/user/selectById/' + data.user.id).then(res => {
    if (res.code === '200') {
      data.user = res.data
      sessionStorage.setItem('system-user', JSON.stringify(res.data))
    }
  })
})

const logout = () => {
  sessionStorage.removeItem('system-user')
  router.push('/login')
  ElMessage.success('退出成功')
}
</script>

<style scoped>
.person-center {
  max-width: 800px;
  margin: 0 auto;
}

.person-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 32px;
  margin-bottom: 20px;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  border: 3px solid white;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 24px;
  font-weight: bold;
  color: white;
  margin-bottom: 8px;
}

.user-account {
  color: rgba(255, 255, 255, 0.9);
  font-size: 16px;
}

.balance {
  font-weight: bold;
  font-size: 20px;
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.menu-item {
  background: white;
  border-radius: 12px;
  padding: 24px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.menu-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.15);
}

.menu-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-bottom: 12px;
}

.menu-text {
  font-size: 15px;
  color: #333;
  font-weight: 500;
}
</style>