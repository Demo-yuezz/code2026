<template>
  <div>
    <div class="home-card">
      <div class="home-title">校园小卖部</div>
    </div>
  </div>
</template>

<style scoped>
.home-card {
  background: #fff;
  border-radius: 14px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  line-height: 30px;
  margin-bottom: 10px;
}
.home-title {
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
</style>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request";

const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
})
</script>