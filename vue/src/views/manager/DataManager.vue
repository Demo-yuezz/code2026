<template>
  <div class="data-wrapper">
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon total"><el-icon><Coin /></el-icon></div>
        <div class="stat-info">
          <div class="stat-label">销售总额</div>
          <div class="stat-value total">￥{{ data.count.total }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon today"><el-icon><TrendCharts /></el-icon></div>
        <div class="stat-info">
          <div class="stat-label">今日销售额</div>
          <div class="stat-value today">￥{{ data.count.today }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon goods"><el-icon><Goods /></el-icon></div>
        <div class="stat-info">
          <div class="stat-label">商品总数</div>
          <div class="stat-value goods">{{ data.count.goods }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon user"><el-icon><User /></el-icon></div>
        <div class="stat-info">
          <div class="stat-label">注册用户</div>
          <div class="stat-value user">{{ data.count.user }}</div>
        </div>
      </div>
    </div>

    <div class="table-row">
      <div class="table-card">
        <div class="table-title">
          <el-icon><TrendCharts /></el-icon> 热销商品 TOP5
        </div>
        <el-table :data="data.hotGoods" stripe>
          <el-table-column prop="img" label="图片" width="80">
            <template #default="scope">
              <el-image :src="scope.row.img" style="width: 50px; height: 50px; border-radius: 8px; object-fit: cover;"></el-image>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="商品名称" show-overflow-tooltip></el-table-column>
          <el-table-column prop="saleCount" label="销量" width="80"></el-table-column>
          <el-table-column prop="price" label="单价" width="100">
            <template #default="scope">
              <span class="price">￥{{ scope.row.price }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div class="table-card">
        <div class="table-title">
          <el-icon><Warning /></el-icon> 滞销商品 TOP5
        </div>
        <el-table :data="data.coldGoods" stripe>
          <el-table-column prop="img" label="图片" width="80">
            <template #default="scope">
              <el-image :src="scope.row.img" style="width: 50px; height: 50px; border-radius: 8px; object-fit: cover;"></el-image>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="商品名称" show-overflow-tooltip></el-table-column>
          <el-table-column prop="saleCount" label="销量" width="80"></el-table-column>
          <el-table-column prop="price" label="单价" width="100">
            <template #default="scope">
              <span class="price">￥{{ scope.row.price }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <div class="chart-row">
      <div id="line" class="chart-card"></div>
      <div id="pie" class="chart-card"></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request";
import * as echarts from 'echarts'
import { Coin, TrendCharts, Goods, User, Warning } from "@element-plus/icons-vue";

const data = reactive({
  count: {},
  hotGoods: [],
  coldGoods: []
})

const lineOption = {
  title: {
    text: '近一周订单销售的趋势图',
    left: 'center'
  },
  tooltip: {
    trigger: 'axis'
  },
  legend: {
    left: 'left'
  },
  xAxis: {
    name: '日期',
    type: 'category',
    data: []
  },
  yAxis: {
    name: '销售额（元）',
    type: 'value'
  },
  grid: {
    top: '20%',
    bottom:'10%'
  },
  series: [
    {
      data: [],
      type: 'line',
      smooth: true,
      areaStyle: {
        opacity: 0.8, // 阴影的透明度
        color: 'rgb(185,190,255)' // 阴影的颜色和透明度
      },
      markPoint: {
        data: [
          { type: 'max', name: 'Max' },
          { type: 'min', name: 'Min' }
        ]
      },
      markLine: {
        data: [{ type: 'average', name: 'Avg' }]
      }
    },
  ]
}

const pieOption = {
  title: {
    text: '分类商品销售额统计',
    subtext: '比例图',
    left: 'center'
  },
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b} : {c}元 ({d}%)'
  },
  legend: {
    top: 0,
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: '销售额',
      type: 'pie',
      center: ['50%', '60%'],
      radius: '50%',
      data: [],
      label: {
        show: true,
        formatter(param) {
          return param.name + ' (' + param.percent + '%)';
        }
      },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }
  ]
}

request.get('/count').then(res => {
  data.count = res.data
})

// 等页面所有元素加载完成后再设置 echarts图表
onMounted(() => {
  // 折线图
  let lineDom = document.getElementById('line')
  let lineChart = echarts.init(lineDom)
  // 请求数据  初始化图表
  request.get('/selectLine').then(res => {
    lineOption.xAxis.data = res.data.date
    lineOption.series[0].data = res.data.count
    lineChart.setOption(lineOption)
  })

  // 饼图
  let pieDom = document.getElementById('pie')
  let pieChart = echarts.init(pieDom)
  // 请求数据  初始化图表
  request.get('/selectPie').then(res => {
    pieOption.series[0].data = res.data
    pieChart.setOption(pieOption)
  })

  // 热销商品
  request.get('/goods/hot').then(res => {
    data.hotGoods = res.data || []
  })

// 滞销商品
  request.get('/goods/cold').then(res => {
    data.coldGoods = res.data || []
  })
})
</script>

<style scoped>
.data-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  background: white;
  border-radius: 14px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.stat-icon.total {
  background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
  color: white;
}

.stat-icon.today {
  background: linear-gradient(135deg, #ff9500, #ff7500);
  color: white;
}

.stat-icon.goods {
  background: linear-gradient(135deg, #00b0ef, #0099e6);
  color: white;
}

.stat-icon.user {
  background: linear-gradient(135deg, #9b3cfd, #8b2fd0);
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
}

.stat-value.total { color: #ff4757; }
.stat-value.today { color: #ff9500; }
.stat-value.goods { color: #00b0ef; }
.stat-value.user { color: #9b3cfd; }

.chart-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.chart-card {
  background: white;
  border-radius: 14px;
  padding: 20px;
  height: 450px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.table-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.table-card {
  background: white;
  border-radius: 14px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.table-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.price {
  color: #ff4757;
  font-weight: 600;
}
</style>