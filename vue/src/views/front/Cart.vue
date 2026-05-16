<template>
  <div class="cart-wrapper">
    <div class="cart-card">
      <div class="cart-header">
        <h2>购物车</h2>
        <span class="cart-count">共 {{ data.tableData.length }} 件商品</span>
      </div>

      <el-table :data="data.tableData" @selection-change="handleSelectionChange" class="cart-table">
        <el-table-column type="selection" width="50" />
        <el-table-column label="商品">
          <template #default="scope">
            <div class="goods-cell">
              <img :src="scope.row.goodsImg" alt="" class="goods-img">
              <span class="goods-name">{{ scope.row.goodsName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="140">
          <template #default="scope">
            <span class="price">￥{{ scope.row.goodsPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="180">
          <template #default="scope">
            <el-input-number @change="changeNum(scope.row)" v-model="scope.row.num" :min="1" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="scope">
            <span class="subtotal">￥{{ (scope.row.goodsPrice * scope.row.num).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button type="danger" plain @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="cart-footer">
        <div class="total-info">
          <span class="total-label">总价格：</span>
          <span class="total-price">￥{{ data.total }}</span>
        </div>
        <el-button :disabled="data.total === 0" @click="handleAddOrder" type="danger" size="large" class="order-btn">立即下单</el-button>
      </div>
    </div>

    <el-dialog title="下单信息" width="500px" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <div class="order-dialog">
        <div class="dialog-product" v-if="data.selectedRows.length > 0">
          <div class="product-list-scroll">
            <div v-for="item in data.selectedRows" :key="item.id" class="product-item">
              <img :src="item.goodsImg" alt="" class="product-img">
              <div class="product-subtotal">￥{{ (item.goodsPrice * item.num).toFixed(2) }}</div>
            </div>
          </div>
        </div>

        <div class="dialog-total">
          <span class="label">合计：</span>
          <span class="total-price">￥{{ data.total }}</span>
        </div>

        <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" class="dialog-form">
          <el-form-item label="配送方式" prop="deliverType">
            <el-radio-group v-model="data.form.deliverType" class="deliver-group">
              <el-radio value="自提" class="deliver-option">
                <span class="deliver-text">自提</span>
                <span class="deliver-icon">📦</span>
              </el-radio>
              <el-radio value="外送" class="deliver-option">
                <span class="deliver-text">外送</span>
                <span class="deliver-icon">🚚</span>
              </el-radio>
            </el-radio-group>
          </el-form-item>
          <template v-if="data.form.deliverType === '外送'">
            <el-form-item label="联系人" prop="contact">
              <el-input v-model="data.form.contact" placeholder="请输入联系人姓名"></el-input>
            </el-form-item>
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="data.form.phone" placeholder="请输入联系电话"></el-input>
            </el-form-item>
            <el-form-item label="收货地址" prop="address">
              <el-input v-model="data.form.address" type="textarea" :rows="2" placeholder="请输入详细收货地址"></el-input>
            </el-form-item>
          </template>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="addOrder">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

const formRef = ref()
const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  selectedRows: [],
  rules: {
    deliverType: [
      { required: true, message: '请选择配送方式', trigger: 'change' }
    ],
    contact: [
      { required: true, message: '请输入联系人', trigger: 'blur' }
    ],
    phone: [
      { required: true, message: '请输入联系电话', trigger: 'blur' }
    ],
    address: [
      { required: true, message: '请输入收货地址', trigger: 'blur' }
    ]
  }
})

const handleAddOrder = () => {
  if (!data.selectedRows?.length) {
    ElMessage.warning('请选择商品')
    return
  }
  data.form = {}
  data.formVisible = true
}

const addOrder = () => {
  if (!data.selectedRows?.length) {
    ElMessage.warning('请选择商品')
    return
  }
  data.form.userId = data.user.id
  data.form.cartList = data.selectedRows
  request.post('/orders/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('下单成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const changeNum = (row) => {
  calTotal()
  data.form = row
  update()
}

const calTotal = () => {
  data.total = 0
  data.selectedRows.forEach(item => {
    data.total += item.goodsPrice * item.num
  })
  if (data.total > 0) {
    data.total = data.total.toFixed(2)
  }
}

const handleSelectionChange = (rows) => {
  data.selectedRows = rows
  calTotal()
}

const load = () => {
  request.get('/cart/selectAll', {
    params: { userId: data.user.id }
  }).then(res => {
    data.tableData = res.data
  })
}
load()

const update = () => {
  request.put('/cart/update', data.form).then(res => {
    if (res.code !== '200') {
      ElMessage.error(res.msg)
    }
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('您确定删除吗?', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/cart/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}
</script>

<style scoped>
.cart-wrapper {
  max-width: 1100px;
  margin: 0 auto;
}

.cart-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.cart-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f0f0f0;
}

.cart-header h2 {
  font-size: 22px;
  color: #333;
  margin: 0;
}

.cart-count {
  font-size: 14px;
  color: #999;
}

.cart-table {
  margin-bottom: 20px;
}

.cart-table :deep(.el-table__header-wrapper th) {
  background: #f8f5ff;
  color: #333;
  font-weight: 600;
}

.goods-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.goods-img {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
}

.goods-name {
  font-size: 14px;
  color: #333;
  max-width: 200px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.price {
  color: #ff4757;
  font-weight: bold;
}

.subtotal {
  color: #ff4757;
  font-weight: bold;
  font-size: 16px;
}

.cart-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 20px;
  padding-top: 20px;
  border-top: 2px solid #f0f0f0;
}

.order-dialog {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dialog-product {
  padding: 16px;
  background: linear-gradient(135deg, #f8f5ff 0%, #e8eaff 100%);
  border-radius: 12px;
  max-height: 280px;
  overflow-y: auto;
}

.product-list-scroll {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.product-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  background: white;
  border-radius: 10px;
}

.product-item .product-img {
  width: 70px;
  height: 70px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.product-item .product-subtotal {
  color: #ff4757;
  font-weight: bold;
  font-size: 15px;
  min-width: 80px;
  text-align: right;
  flex-shrink: 0;
}

.product-list-scroll {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.product-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  background: white;
  border-radius: 10px;
}

.product-item .product-img {
  width: 70px;
  height: 70px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.product-item .product-subtotal {
  color: #ff4757;
  font-weight: bold;
  font-size: 15px;
  min-width: 80px;
  text-align: right;
  flex-shrink: 0;
}

.dialog-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 8px;
}

.dialog-total .label {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
}

.dialog-total .total-price {
  color: white;
  font-size: 22px;
  font-weight: bold;
}

.dialog-form {
  padding: 0 8px;
}

.deliver-group :deep(.el-radio) {
  display: flex !important;
  flex-direction: row !important;
  align-items: center !important;
  gap: 10px;
  padding: 16px 30px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  margin: 0;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 120px;
}

.deliver-group :deep(.el-radio:hover) {
  border-color: #667eea;
}

.deliver-group :deep(.el-radio.is-checked) {
  border-color: #667eea;
  background: linear-gradient(135deg, #f0f5ff 0%, #e8eaff 100%);
}

.deliver-group :deep(.el-radio__label) {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
}

.total-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
}

.total-label {
  color: #666;
}

.total-price {
  color: #ff4757;
  font-size: 24px;
  font-weight: bold;
}

.order-btn {
  padding: 12px 36px;
  font-size: 16px;
}
</style>