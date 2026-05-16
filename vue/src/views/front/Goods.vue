<template>
  <div class="goods-wrapper">
    <div class="filter-bar">
      <div class="category-tabs">
        <div class="cat-item" :class="{ active: data.categoryId === null }" @click="loadByCategory(null)">全部</div>
        <div class="cat-item" v-for="item in data.categoryList" :key="item.id" :class="{ active: item.id === data.categoryId }" @click="loadByCategory(item.id)">{{ item.name }}</div>
      </div>
      <div class="search-area">
        <el-input clearable @clear="load" v-model="data.name" placeholder="搜索商品名称" @keyup.enter="load">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
    </div>

    <div class="goods-content" v-if="data.total > 0">
      <div class="goods-grid">
        <div v-for="item in data.tableData" :key="item.id" class="goods-card" @click="router.push('/front/goodsDetail?id=' + item.id)">
          <div class="goods-img-wrap">
            <img :src="item.img" alt="" class="goods-img">
            <div class="goods-tag" v-if="item.recommend === '是'">推荐</div>
          </div>
          <div class="goods-info">
            <div class="goods-name">{{ item.name }}</div>
            <div class="goods-bottom">
              <div class="goods-price">￥<span>{{ item.price }}</span></div>
              <div class="goods-sales">已售 {{ item.saleCount }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="pagination-wrap">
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

    <div class="empty-state" v-else>
      <el-empty description="暂无商品数据" />
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { Search } from "@element-plus/icons-vue";

const data = reactive({
  name: router.currentRoute.value.query.name,
  tableData: [],
  pageNum: 1,
  pageSize: 8,
  total: 0,
  categoryId: null,
  categoryList: []
})

const loadByCategory = (categoryId) => {
  data.categoryId = categoryId
  load()
}

const load = () => {
  request.get('/goods/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      status: "上架",
      name: data.name,
      categoryId: data.categoryId
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

const loadCategory = () => {
  request.get('/category/selectAll').then(res => {
    data.categoryList = res.data
  })
}
loadCategory()

const clearPathParam = () => {
  let url = location.href
  url = url.replace(/(\?|#)[^'"]*/, '');
  window.history.pushState({}, 0, url);
}
clearPathParam()
</script>

<style scoped>
.goods-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-bar {
  background: white;
  border-radius: 12px;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.category-tabs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  flex: 1;
}

.cat-item {
  padding: 6px 18px;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  color: #666;
  transition: all 0.3s;
  border: 1px solid transparent;
}

.cat-item:hover {
  color: #667eea;
  border-color: #667eea;
}

.cat-item.active {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border-color: transparent;
}

.search-area {
  display: flex;
  gap: 8px;
  min-width: 320px;
  justify-content: flex-end;
}

.goods-content {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.goods-card {
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafafa;
}

.goods-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.15);
}

.goods-img-wrap {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.goods-img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  transition: transform 0.3s;
}

.goods-card:hover .goods-img {
  transform: scale(1.05);
}

.goods-tag {
  position: absolute;
  top: 8px;
  left: 8px;
  background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
  color: white;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: bold;
}

.goods-info {
  padding: 12px;
}

.goods-name {
  font-size: 15px;
  color: #333;
  margin-bottom: 10px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.goods-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.goods-price {
  color: #ff4757;
  font-size: 16px;
  font-weight: bold;
}

.goods-price span {
  font-size: 20px;
}

.goods-sales {
  font-size: 12px;
  color: #999;
}

.pagination-wrap {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

.empty-state {
  background: white;
  border-radius: 12px;
  padding: 60px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}
</style>