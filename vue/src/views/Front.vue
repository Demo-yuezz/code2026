<template>
  <div class="front-wrapper">
    <div class="front-header">
      <div class="header-left">
        <img src="@/assets/imgs/logo.png" alt="" class="logo-img">
        <span class="logo-text">校园小卖部</span>
      </div>

      <div class="header-center">
        <div class="nav-links">
          <router-link to="/front/home" class="nav-item" :class="{ active: isActive('/front/home') }">首页</router-link>
          <router-link to="/front/goods" class="nav-item" :class="{ active: isActive('/front/goods') }">商品分类</router-link>
          <router-link to="/front/cart" class="nav-item" :class="{ active: isActive('/front/cart') }">购物车</router-link>
          <router-link to="/front/userOrders" class="nav-item" :class="{ active: isActive('/front/userOrders') }">商品订单</router-link>
          <router-link to="/front/personCenter" class="nav-item" :class="{ active: isActive('/front/personCenter') }">个人中心</router-link>
        </div>
        <div class="search-box" v-if="!isActive('/front/goods')">
          <el-input @keyup.enter="search" v-model="data.goodsName" placeholder="搜索商品..." clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>
      </div>

      <div class="header-right">
        <img class="user-avatar" :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="">
        <span class="user-name">{{ data.user.name || '校园小卖部' }}</span>
      </div>
    </div>

    <div class="front-content">
      <router-view @updateUser="updateUser" />
    </div>

    <Footer />
  </div>
</template>

<script setup>
import { reactive } from "vue";
import router from "@/router";
import {ElMessage} from "element-plus";
import { Search, Wallet, Star, ChatDotRound, User, Lock, SwitchButton } from "@element-plus/icons-vue";

const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
  goodsName: null
})

const isActive = (path) => router.currentRoute.value.path.startsWith(path)

const search = () => {
  if (data.goodsName) {
    router.push('/front/goods?name=' + data.goodsName)
    data.goodsName = null
  }
}

if (!data.user?.id || data.user.role === '管理员') {
  ElMessage.error('请登录用户账号！')
  router.push('/login')
}

const logout = () => {
  sessionStorage.removeItem('system-user')
  router.push('/login')
  ElMessage.success('退出成功')
}

const updateUser = () => {
  data.user = JSON.parse(sessionStorage.getItem('system-user') || '{}')
}
</script>

<style scoped>
.front-wrapper {
  min-height: 100vh;
  background: linear-gradient(135deg, #e8eaf6 0%, #f5f7fa 50%, #e3f2fd 100%);
  display: flex;
  flex-direction: column;
  position: relative;
}

.front-wrapper::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(102, 126, 234, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(118, 75, 162, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 40% 40%, rgba(102, 126, 234, 0.05) 0%, transparent 30%);
  pointer-events: none;
  z-index: 0;
}

.front-header {
  height: 64px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  padding: 0 40px;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 12px rgba(102, 126, 234, 0.3);
}

.header-left {
  display: flex;
  align-items: center;
  min-width: 200px;
}

.logo-img {
  width: 36px;
  height: 36px;
}

.logo-text {
  font-size: 22px;
  font-weight: bold;
  color: white;
  margin-left: 10px;
  letter-spacing: 2px;
}

.header-center {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 30px;
}

.nav-links {
  display: flex;
  gap: 8px;
}

.nav-item {
  padding: 8px 20px;
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  border-radius: 20px;
  font-size: 15px;
  transition: all 0.3s;
}

.nav-item:hover {
  color: white;
  background: rgba(255, 255, 255, 0.15);
}

.nav-item.active {
  color: white;
  background: rgba(255, 255, 255, 0.25);
  font-weight: 500;
}

.search-box {
  width: 280px;
}

.search-box :deep(.el-input__wrapper) {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.2);
  box-shadow: none;
  border: none;
}

.search-box :deep(.el-input__inner) {
  color: white;
}

.search-box :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.6);
}

.search-box :deep(.el-icon) {
  color: rgba(255, 255, 255, 0.7);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.5);
}

.user-name {
  font-size: 14px;
}

.front-content {
  flex: 1;
  padding: 20px 40px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
  position: relative;
  z-index: 1;
}

.dropdown-divider {
  height: 1px;
  background: #f0f0f0;
  margin: 4px 0;
}

.logout-item {
  color: #f56c6c;
}
</style>