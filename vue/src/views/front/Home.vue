<template>
  <div class="home-wrapper">
    <div class="carousel-row">
      <el-carousel :interval="4000" arrow="always" trigger="click" height="440px">
        <el-carousel-item v-for="item in data.carouselList" :key="item.id">
          <img @click="router.push('/front/goodsDetail?id=' + item.goodsId)" :src="item.img" alt="" class="carousel-img">
        </el-carousel-item>
      </el-carousel>
    </div>

    <div class="section-card">
      <div class="section-header">
        <div class="section-title-group">
          <span class="section-title">商品推荐</span>
          <span class="section-sub"></span>
        </div>
        <div class="more-link" @click="router.push('/front/goods')">查看更多 <el-icon><ArrowRight /></el-icon></div>
      </div>
      <div class="goods-grid">
        <div v-for="item in data.recommendGoods" :key="item.id" class="goods-card" @click="router.push('/front/goodsDetail?id=' + item.id)">
          <div class="goods-img-wrap">
            <img :src="item.img" alt="" class="goods-img">
            <div class="goods-tag recommend">推荐</div>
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
    </div>

    <div class="section-card">
      <div class="section-header">
        <div class="section-title-group">
          <span class="section-title">热销商品</span>
          <span class="section-sub"></span>
        </div>
        <div class="more-link" @click="router.push('/front/goods')">查看更多 <el-icon><ArrowRight /></el-icon></div>
      </div>
      <div class="goods-grid">
        <div v-for="item in data.hotGoods" :key="item.id" class="goods-card" @click="router.push('/front/goodsDetail?id=' + item.id)">
          <div class="goods-img-wrap">
            <img :src="item.img" alt="" class="goods-img">
            <div class="goods-tag">热卖</div>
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
    </div>

    <div class="section-card">
      <div class="section-header">
        <div class="section-title-group">
          <span class="section-title">新品上架</span>
          <span class="section-sub"></span>
        </div>
        <div class="more-link" @click="router.push('/front/goods')">查看更多 <el-icon><ArrowRight /></el-icon></div>
      </div>
      <div class="goods-grid">
        <div v-for="item in data.newGoods" :key="item.id" class="goods-card" @click="router.push('/front/goodsDetail?id=' + item.id)">
          <div class="goods-img-wrap">
            <img :src="item.img" alt="" class="goods-img">
            <div class="goods-tag new">新品</div>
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
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request";
import router from "@/router";
import { ArrowRight } from "@element-plus/icons-vue";

const data = reactive({
  carouselList: [],
  hotGoods: [],
  newGoods: [],
  recommendGoods: [],
})

request.get('/carousel/selectAll').then(res => {
  data.carouselList = res.data
})

request.get('/goods/selectAll', {
  params: { status: '上架' }
}).then(res => {
  data.hotGoods = res.data.sort((v1, v2) => v2.saleCount - v1.saleCount).splice(0, 4)
})

request.get('/goods/selectAll', {
  params: { status: '上架' }
}).then(res => {
  data.newGoods = res.data.splice(0, 4)
})

request.get('/goods/selectAll', {
  params: { status: '上架' }
}).then(res => {
  data.recommendGoods = res.data.filter(v => v.recommend === '是').splice(0, 5)
})
</script>

<style scoped>
.home-wrapper {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.carousel-row {
  width: 100%;
  height: 440px;
  border-radius: 12px;
  overflow: hidden;
}

.carousel-img {
  width: 100%;
  height: 440px;
  object-fit: cover;
  display: block;
  cursor: pointer;
}

.section-card {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.1);
  backdrop-filter: blur(10px);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.section-title-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-icon {
  width: 24px;
  height: 24px;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.section-sub {
  font-size: 12px;
  color: #999;
  margin-left: 4px;
  letter-spacing: 1px;
}

.more-link {
  font-size: 14px;
  color: #999;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
}

.more-link:hover {
  color: #667eea;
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

.goods-tag.new {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.goods-tag.recommend {
  background: linear-gradient(135deg, #ff9500, #ff7500);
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
</style>