<template>
  <div class="orders-wrapper">
    <div class="filter-bar">
      <el-input clearable @clear="load" v-model="data.orderNo" placeholder="订单编号" style="width: 200px"></el-input>
      <el-input clearable @clear="load" v-model="data.goodsName" placeholder="商品名称" style="width: 200px"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="orders-list">
      <div v-for="order in data.tableData" :key="order.id" class="order-card">
        <div class="order-header">
          <div class="order-info">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span class="order-time">{{ order.time }}</span>
          </div>
          <div class="order-status">
            <el-tag :type="getStatusType(order.status)" effect="dark" size="small">{{ order.status }}</el-tag>
          </div>
        </div>

        <div class="order-body">
          <div class="product-list">
            <div v-for="item in order.orderDetailList" :key="item.id" class="product-item" @click="router.push('/front/goodsDetail?id=' + item.goodsId)">
              <img :src="item.goodsImg" alt="" class="product-img">
              <div class="product-info">
                <div class="product-name">{{ item.goodsName }}</div>
              </div>
              <div class="product-right">
                <div class="product-meta">
                  <span class="unit-price">￥{{ item.goodsPrice }}</span>
                  <span class="multiply">×</span>
                  <span class="quantity">{{ item.num }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="order-footer">
          <div class="total-price">￥{{ order.total }}</div>
          <div class="action-btns">
            <el-button size="small" @click="cancel(order)" v-if="order.status === '待接单'" type="danger" plain>取消订单</el-button>
            <el-button size="small" @click="done(order)" v-if="order.status === '已出货' || order.status === '已配送'" type="primary">确认收货</el-button>
            <el-button size="small" @click="handleAddComment(order)" v-if="order.status === '已完成'" type="success">评价</el-button>
          </div>
        </div>

        <div class="order-extra">
          <div class="extra-item"><span class="label">配送方式：</span>{{ order.deliverType }}</div>
          <div class="extra-item" v-if="order.phone"><span class="label">联系电话：</span>{{ order.phone }}</div>
          <div class="extra-item" v-if="order.address"><span class="label">收货地址：</span>{{ order.address }}</div>
          <div class="extra-item" v-if="order.deliver"><span class="label">配送员：</span>{{ order.deliver }}</div>
        </div>
      </div>

      <div v-if="data.tableData.length === 0" class="empty-state">
        <el-empty description="暂无订单" />
      </div>
    </div>

    <div class="pagination-wrap">
      <el-pagination
        layout="total, prev, pager, next"
        v-model:page-size="data.pageSize"
        v-model:current-page="data.pageNum"
        :total="data.total"
        @current-change="load"
      />
    </div>

    <el-dialog title="评价信息" width="30%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-top: 20px">
        <el-form-item label="评分" prop="score">
          <el-rate show-score allow-half v-model="data.form.score"></el-rate>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" :rows="3" v-model="data.form.content" placeholder="请输入评价内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">保 存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref} from "vue";
import router from "@/router";
import {ElMessageBox, ElMessage} from "element-plus";

const formRef = ref()
const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
  pageNum: 1, pageSize: 10, total: 0,
  formVisible: false, form: {},
  tableData: [],
  orderNo: null, goodsName: null,
  rules: {
    score: [{ required: true, message: '请输入评分', trigger: 'change' }],
    content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
  }
})

const getStatusType = (status) => {
  const map = { '已取消': 'danger', '待接单': 'warning', '已出货': '', '已配送': '', '已完成': 'success' }
  return map[status] || ''
}

const load = () => {
  request.get('/orders/selectPage', {
    params: { pageNum: data.pageNum, pageSize: data.pageSize, orderNo: data.orderNo, goodsName: data.goodsName, userId: data.user.id }
  }).then(res => { data.tableData = res.data?.list; data.total = res.data?.total })
}
load()

const cancel = (order) => {
  ElMessageBox.confirm('您确认取消订单吗?', '二次确认', { type: 'warning' }).then(() => {
    data.form = { ...order, status: '已取消' }
    updateOrder()
  }).catch(() => {})
}

const done = (order) => {
  ElMessageBox.confirm('您确认订单货物已经收到了吗?', '二次确认', { type: 'warning' }).then(() => {
    data.form = { ...order, status: '已完成' }
    updateOrder()
  }).catch(() => {})
}

const updateOrder = () => {
  request.put('/orders/update', data.form).then(res => {
    if (res.code === '200') { load(); ElMessage.success('操作成功') }
    else ElMessage.error(res.msg)
  })
}

const handleAddComment = (order) => {
  const detail = order.orderDetailList?.[0]
  if (!detail) return
  request.get('/comment/selectAll', { params: { orderId: order.id, goodsId: detail.goodsId } }).then(res => {
    data.form = res.data?.length > 0 ? res.data[0] : { orderId: order.id, goodsId: detail.goodsId, userId: data.user.id }
    data.formVisible = true
  })
}

const addComment = () => {
  request.post('/comment/add', data.form).then(res => {
    if (res.code === '200') { ElMessage.success('操作成功'); data.formVisible = false }
    else ElMessage.error(res.msg)
  })
}

const updateComment = () => {
  request.put('/comment/update', data.form).then(res => {
    if (res.code === '200') { ElMessage.success('操作成功'); data.formVisible = false }
    else ElMessage.error(res.msg)
  })
}

const save = () => {
  formRef.value.validate(valid => { if (valid) data.form.id ? updateComment() : addComment() })
}

const reset = () => { data.orderNo = null; data.goodsName = null; load() }
</script>

<style scoped>
.orders-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-bar {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 12px;
  padding: 16px 20px;
  display: flex;
  gap: 10px;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.1);
  backdrop-filter: blur(10px);
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.1);
  backdrop-filter: blur(10px);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.order-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.order-no {
  color: white;
  font-weight: bold;
  font-size: 14px;
}

.order-time {
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
}

.order-body {
  padding: 16px 20px;
}

.product-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.product-item {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 12px;
  border-radius: 8px;
  transition: background 0.2s;
}

.product-item:hover {
  background: #f8f5ff;
}

.product-img {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.product-name {
  font-size: 15px;
  color: #333;
  font-weight: 500;
}

.product-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.unit-price {
  color: #666;
}

.multiply {
  color: #999;
  font-weight: bold;
  font-size: 16px;
}

.quantity {
  color: #666;
  font-weight: 500;
}

.product-subtotal {
  color: #ff4757;
  font-weight: bold;
  font-size: 16px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  background: #fafafa;
}

.total-price {
  color: #ff4757;
  font-weight: bold;
  font-size: 18px;
}

.action-btns {
  display: flex;
  gap: 10px;
}

.order-extra {
  padding: 12px 20px;
  background: #fafafa;
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.extra-item {
  font-size: 13px;
  color: #666;
}

.extra-item .label {
  color: #999;
}

.empty-state {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 12px;
  padding: 60px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.pagination-wrap {
  display: flex;
  justify-content: center;
}
</style>