<template>
  <div class="collect-wrapper">
    <div class="collect-header">
      <h2>我的收藏</h2>
      <span class="collect-count">共 {{ data.total }} 件</span>
    </div>

    <div class="collect-grid" v-if="data.tableData.length > 0">
      <div v-for="item in data.tableData" :key="item.id" class="collect-card" @click="router.push('/front/goodsDetail?id=' + item.goodsId)">
        <div class="card-img-wrap">
          <img :src="item.goodsImg" alt="" class="card-img">
          <div class="card-overlay">
            <el-button type="danger" size="small" @click.stop="cancel(item.id)">取消收藏</el-button>
          </div>
        </div>
        <div class="card-info">
          <div class="card-name">{{ item.goodsName }}</div>
          <div class="card-price">￥<span>{{ item.goodsPrice }}</span></div>
        </div>
      </div>
    </div>

    <div class="empty-state" v-else>
      <el-empty description="暂无收藏商品" />
    </div>

    <div class="pagination-wrap" v-if="data.total > 0">
      <el-pagination
        background
        layout="total, prev, pager, next"
        v-model:page-size="data.pageSize"
        v-model:current-page="data.pageNum"
        :total="data.total"
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import {reactive} from "vue";
import request from "@/utils/request";
import router from "@/router";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
  pageNum: 1, pageSize: 10, total: 0, tableData: [],
})

const load = () => {
  request.get('/collect/selectPage', {
    params: { pageNum: data.pageNum, pageSize: data.pageSize, userId: data.user.id }
  }).then(res => { data.tableData = res.data?.list; data.total = res.data?.total })
}
load()

const cancel = (collectId) => {
  request.delete('/collect/delete/' + collectId).then(res => {
    if (res.code === '200') { ElMessage.success('操作成功'); load() }
    else ElMessage.error(res.msg)
  })
}
</script>

<style scoped>
.collect-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.collect-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.collect-header h2 {
  font-size: 20px;
  color: #333;
  margin: 0;
}

.collect-count {
  font-size: 14px;
  color: #999;
}

.collect-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.collect-card {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.1);
}

.collect-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.2);
}

.card-img-wrap {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.card-img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  transition: transform 0.3s;
}

.collect-card:hover .card-img {
  transform: scale(1.05);
}

.card-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px;
  background: linear-gradient(to top, rgba(0,0,0,0.6), transparent);
  display: flex;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.collect-card:hover .card-overlay {
  opacity: 1;
}

.card-info {
  padding: 12px;
}

.card-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-price {
  color: #ff4757;
  font-size: 16px;
  font-weight: bold;
}

.card-price span {
  font-size: 20px;
}

.empty-state {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 60px;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.1);
}

.pagination-wrap {
  display: flex;
  justify-content: center;
}
</style>