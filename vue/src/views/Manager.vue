<template>
  <div>
    <div style="height: 60px; background-color: rgba(180,143,237,0.79); display: flex; align-items: center; border-bottom: 1px solid #ddd">
      <div style="flex: 1">
        <div style="padding-left: 20px; display: flex; align-items: center">
          <img src="@/assets/imgs/logo.png" alt="" style="width: 40px">
          <div style="font-weight: bold; font-size: 24px; margin-left: 5px; color: #fff">校园小卖部</div>
        </div>
      </div>
      <div style="padding-right: 10px; display: flex; align-items: center; gap: 15px;">
        <img style="width: 40px; height: 40px; border-radius: 50%" :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="">
        <span style="color: #fff; margin-right: 10px">{{ data.user.name || '校园小卖部' }}</span>
        <el-button type="danger" size="small" @click="logout">退出系统</el-button>
      </div>
    </div>

    <div style="display: flex">
      <div style="flex: 1; width: 0; background-color: #f8f8ff; padding: 10px">
        <div class="top-nav-bar">
          <router-link to="/manager/dataManager" class="nav-item" :class="{ active: isActive('/manager/dataManager') }">数据统计</router-link>
          <div class="nav-item-dropdown">
            <span class="dropdown-trigger" :class="{ active: isUserActive }" @click="showUserMenu = !showUserMenu">
              用户管理 <span class="arrow" :class="{ rotated: showUserMenu }">▼</span>
            </span>
            <div class="dropdown-menu" v-show="showUserMenu">
              <router-link to="/manager/user" class="dropdown-item" @click="showUserMenu = false">普通用户信息</router-link>
              <router-link to="/manager/admin" class="dropdown-item" @click="showUserMenu = false">管理员信息</router-link>
              <router-link to="/manager/person" class="dropdown-item" @click="showUserMenu = false">个人信息</router-link>
            </div>
          </div>
          <router-link to="/manager/orders" class="nav-item" :class="{ active: isActive('/manager/orders') }">订单信息</router-link>
          <router-link to="/manager/category" class="nav-item" :class="{ active: isActive('/manager/category') }">商品分类</router-link>
          <router-link to="/manager/goods" class="nav-item" :class="{ active: isActive('/manager/goods') }">商品信息</router-link>
          <router-link to="/manager/carousel" class="nav-item" :class="{ active: isActive('/manager/carousel') }">轮播图</router-link>
          <router-link to="/manager/comment" class="nav-item" :class="{ active: isActive('/manager/comment') }">订单评价</router-link>
          <router-link to="/manager/productComment" class="nav-item" :class="{ active: isActive('/manager/productComment') }">商品评论</router-link>
          <router-link to="/manager/collect" class="nav-item" :class="{ active: isActive('/manager/collect') }">用户收藏</router-link>
          <router-link to="/manager/recharge" class="nav-item" :class="{ active: isActive('/manager/recharge') }">用户充值</router-link>
        </div>
        <router-view />
      </div>
    </div>

  </div>
</template>

<script setup>
import { reactive, onMounted, onUnmounted, ref, computed } from "vue";
import router from "@/router";
import { ElMessage, ElMessageBox } from "element-plus";
import request from "@/utils/request";

const showUserMenu = ref(false)

const isUserActive = computed(() => {
  const path = router.currentRoute.value.path
  return path === '/manager/user' || path === '/manager/admin' || path === '/manager/person'
})

const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}')
})

if (!data.user?.id || data.user.role !== '管理员') {
  ElMessage.error('请登录管理员账号！')
  router.push('/login')
}

const updateUser = () => {
  data.user = JSON.parse(sessionStorage.getItem('system-user') || '{}')
}

const isActive = (path) => router.currentRoute.value.path.startsWith(path)

const logout = () => {
  router.push('/login')
  ElMessage.success('退出成功')
  sessionStorage.removeItem('system-user')
}

onMounted(() => {
  document.addEventListener("click", handleClickOutside);
  
  if (data.user.role === '管理员') {
    request.get('/goods/lowStock').then(res => {
      if (res.data && res.data.length > 0) {
        let html = `
          <div style="max-height: 450px; overflow-y: auto; padding: 10px;">
            <div style="display: flex; align-items: center; margin-bottom: 15px; padding-bottom: 15px; border-bottom: 2px solid #ffe6e6;">
              <img src="https://cdn-icons-png.flaticon.com/512/2913/2913564.png" style="width: 40px; height: 40px; margin-right: 10px;">
              <div>
                <div style="font-size: 16px; font-weight: bold; color: #ff4d4f;">库存不足提醒</div>
                <div style="font-size: 12px; color: #999;">以下商品库存不足，请及时补货</div>
              </div>
            </div>
            <div style="display: flex; flex-direction: column; gap: 10px;">
        `
        res.data.forEach(g => {
          const stockLevel = g.store <= 10 ? '#ff4d4f' : g.store <= 20 ? '#ff7a45' : '#ffa940'
          const stockText = g.store <= 10 ? '库存紧张' : '库存不足'
          html += `
            <div style="display: flex; align-items: center; padding: 12px; background: linear-gradient(135deg, #fff5f5 0%, #fff 100%); border: 1px solid #ffd8d8; border-radius: 8px; box-shadow: 0 2px 4px rgba(255,77,79,0.1);">
              <img src="${g.img}" style="width: 55px; height: 55px; object-fit: cover; margin-right: 10px; border-radius: 8px; border: 2px solid #fff; box-shadow: 0 2px 6px rgba(0,0,0,0.1);">
              <div style="flex: 1; min-width: 0;">
                <div style="font-weight: bold; font-size: 14px; color: #333; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">${g.name}</div>
                <div style="margin-top: 5px; display: flex; align-items: center; justify-content: space-between;">
                  <span style="background: ${stockLevel}; color: #fff; padding: 2px 8px; border-radius: 10px; font-size: 11px;">${stockText}</span>
                  <span style="color: ${stockLevel}; font-weight: bold; font-size: 16px;">${g.store}<span style="font-size: 11px; color: #999; font-weight: normal;">件</span></span>
                </div>
              </div>
            </div>
          `
        })
        html += `
            </div>
            <div style="margin-top: 15px; padding-top: 15px; border-top: 1px solid #eee; text-align: left;">
              <span style="color: #666; font-size: 13px;">共 <span style="color: #ff4d4f; font-weight: bold;">${res.data.length}</span> 种商品库存不足</span>
            </div>
          </div>
        `
        ElMessageBox.alert(html, '库存提醒', {
          confirmButtonText: '知道了',
          type: 'warning',
          dangerouslyUseHTMLString: true,
          customStyle: {
            borderRadius: '12px'
          }
        })
      }
    })
  }
})

onUnmounted(() => {
  document.removeEventListener("click", handleClickOutside);
})

const handleClickOutside = (e) => {
  const dropdown = document.querySelector('.nav-item-dropdown');
  if (dropdown && !dropdown.contains(e.target)) {
    showUserMenu.value = false;
  }
};
</script>

<style scoped>
.el-menu-item.is-active {
  background-color: #b7fdec !important;
}
.el-menu-item:hover {
  color: #000;
}
.top-nav-bar {
  background: white;
  border-radius: 12px;
  padding: 12px 16px;
  margin-bottom: 16px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}
.nav-item {
  padding: 8px 16px;
  border-radius: 20px;
  color: #666;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s;
}
.nav-item:hover {
  background: #f0f5ff;
  color: #667eea;
}
.nav-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}
.nav-item-dropdown {
  position: relative;
}
.dropdown-trigger {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 16px;
  border-radius: 20px;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}
.dropdown-trigger:hover, .dropdown-trigger.active {
  background: #f0f5ff;
  color: #667eea;
}
.dropdown-trigger .arrow {
  font-size: 10px;
  transition: transform 0.3s;
}
.dropdown-trigger .arrow.rotated {
  transform: rotate(180deg);
}
.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 0;
  margin-top: 8px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  min-width: 150px;
  z-index: 100;
  overflow: hidden;
}
.dropdown-item {
  display: block;
  padding: 12px 16px;
  color: #333;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.2s;
}
.dropdown-item:hover {
  background: #f0f5ff;
  color: #667eea;
}
</style>