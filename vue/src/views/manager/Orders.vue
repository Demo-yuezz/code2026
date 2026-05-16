<template>
  <div class="orders-wrapper">
    <div class="filter-bar">
      <div class="filter-left">
        <el-input v-model="data.orderNo" class="search-input" placeholder="请输入订单编号查询" clearable>
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" class="search-btn" @click="load">查询</el-button>
        <el-button class="reset-btn" @click="reset">重置</el-button>
      </div>
      <div class="filter-right">
        <span class="total-count">共 <b>{{ data.total }}</b> 条订单</span>
      </div>
    </div>

    <div class="orders-table">
      <el-table :data="data.tableData" stripe style="width: 100%">
        <el-table-column type="expand">
          <template #default="props">
            <div class="expand-content">
              <el-table :data="props.row.orderDetailList" border class="inner-table">
                <el-table-column label="商品图片" prop="goodsImg" width="100">
                  <template #default="scope">
                    <img :src="scope.row.goodsImg" alt="" class="goods-thumb">
                  </template>
                </el-table-column>
                <el-table-column label="商品名称" prop="goodsName" show-overflow-tooltip></el-table-column>
                <el-table-column label="商品单价" prop="goodsPrice" width="120">
                  <template #default="scope">
                    <span class="price">￥{{ scope.row.goodsPrice }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="数量" prop="num" width="100">
                  <template #default="scope">
                    <span class="num">× {{ scope.row.num }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="小计" width="120">
                  <template #default="scope">
                    <span class="subtotal">￥{{ (scope.row.goodsPrice * scope.row.num).toFixed(2) }}</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="订单编号" width="180">
          <template #default="scope">
            <span class="order-no">{{ scope.row.orderNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="total" label="总价格" width="120">
          <template #default="scope">
            <span class="total-price">￥{{ scope.row.total }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="下单人" width="100"></el-table-column>
        <el-table-column prop="deliverType" label="配送类型" width="90">
          <template #default="scope">
            <el-tag :type="scope.row.deliverType === '自提' ? 'warning' : 'primary'" size="small" effect="plain">{{ scope.row.deliverType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" effect="dark" size="small">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="下单时间" width="170"></el-table-column>
        <el-table-column prop="address" label="地址" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="deliver" label="配送信息" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" align="center" width="150" fixed="right">
          <template #default="scope">
            <div class="action-btns">
              <el-button v-if="scope.row.deliverType === '自提' && scope.row.status === '待接单'" type="primary" size="small" @click="out(scope.row)">出货</el-button>
              <el-button v-if="scope.row.deliverType === '外送' && scope.row.status === '待接单'" type="success" size="small" @click="handleDeliver(scope.row)">配送</el-button>
              <el-button type="danger" size="small" plain @click="handleDelete(scope.row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination @current-change="load" background layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <el-dialog title="订单配送信息" width="450px" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" class="delivery-form">
        <el-form-item label="配送信息" prop="deliver">
          <el-input placeholder="请输入配送员姓名、联系方式" type="textarea" :rows="3" v-model="data.form.deliver" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import { Search, RefreshRight } from "@element-plus/icons-vue";

const formRef = ref()
const data = reactive({
  pageNum: 1,
  pageSize: 5,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  name: null,
  rules: {
    deliver: [
      { required: true, message: '请输入配送信息', trigger: 'blur' },
    ]
  }
})

const getStatusType = (status) => {
  const map = { '已取消': 'danger', '待接单': 'warning', '已出货': 'primary', '已配送': 'success', '已完成': 'success' }
  return map[status] || ''
}

// 分页查询
const load = () => {
  request.get('/orders/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      orderNo: data.orderNo
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

// 新增
const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

// 编辑
const handleDeliver = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 新增保存
const add = () => {
  request.post('/orders/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const out = (row) => {
  ElMessageBox.confirm('您确认订单已出货吗?', '二次确认', { type: 'warning' }).then(res => {
    data.form = row
    data.form.status = '已出货'
    request.put('/orders/update', data.form).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
        data.formVisible = false
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 编辑保存
const update = () => {
  if (data.form.deliverType === '自提') {
    data.form.status = '已出货'
  }
  if (data.form.deliverType === '外送') {
    data.form.status = '已配送'
  }
  request.put('/orders/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 弹窗保存
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      // data.form有id就是更新，没有就是新增
      data.form.id ? update() : add()
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/orders/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 重置
const reset = () => {
  data.orderNo = null
  load()
}
</script>

<style scoped>
.orders-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-bar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 14px;
  padding: 18px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.3);
}

.filter-left {
  display: flex;
  gap: 12px;
}

.search-input {
  width: 280px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  box-shadow: none;
  background: rgba(255, 255, 255, 0.95);
}

.search-btn {
  border-radius: 20px;
  background: white;
  color: #667eea;
  border: none;
  font-weight: 600;
}

.search-btn:hover {
  background: #f0f5ff;
  color: #667eea;
}

.reset-btn {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.reset-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  color: white;
}

.total-count {
  color: white;
  font-size: 14px;
}

.total-count b {
  font-size: 18px;
  font-weight: 700;
}

.orders-table {
  background: white;
  border-radius: 14px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  border: 1px solid #e8e8e8;
}

.orders-table :deep(.el-table) {
  border: none;
}

.orders-table :deep(.el-table--border .el-table__cell) {
  border-right: 1px solid #e8e8e8;
}

.orders-table :deep(.el-table__header-wrapper th) {
  background: linear-gradient(135deg, #f8f9fc 0%, #f0f2f7 100%);
  color: #555;
  font-weight: 600;
  border-bottom: 2px solid #667eea;
}

.orders-table :deep(.el-table__row) {
  transition: all 0.2s;
  background: #fafafa;
}

.orders-table :deep(.el-table__row:nth-child(even)) {
  background: #f0f4ff;
}

.orders-table :deep(.el-table__row:nth-child(odd)) {
  background: #ffffff;
}

.orders-table :deep(.el-table__row:hover) {
  background: #e8e4ff !important;
}

.orders-table :deep(.el-table__row--striped td) {
  background: #f5f7fa !important;
}

.expand-content {
  padding: 20px;
  background: linear-gradient(135deg, #f8f9fc 0%, #f5f7fa 100%);
  border-radius: 10px;
  margin: 12px 20px;
}

.inner-table {
  background: white;
  border-radius: 10px;
  overflow: hidden;
}

.goods-thumb {
  width: 55px;
  height: 55px;
  border-radius: 8px;
  object-fit: cover;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.order-no {
  font-weight: 600;
  color: #333;
  font-size: 14px;
}

.total-price {
  color: #ff4757;
  font-weight: 800;
  font-size: 16px;
}

.price {
  color: #666;
  font-weight: 500;
}

.num {
  color: #999;
  font-weight: 600;
  font-size: 15px;
}

.subtotal {
  color: #ff4757;
  font-weight: 700;
  font-size: 15px;
}

.action-btns {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.action-btns .el-button {
  margin: 0;
  border-radius: 8px;
}

.pagination-wrap {
  background: white;
  border-radius: 14px;
  padding: 20px;
  display: flex;
  justify-content: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.delivery-form {
  padding: 10px 0;
}

.delivery-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #555;
}
</style>