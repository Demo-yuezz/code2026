<template>
  <div>

    <div class="filter-bar">
      <el-input v-model="data.userName" class="search-input" placeholder="请输入用户名称查询"></el-input>
      <el-date-picker class="search-input" v-model="data.time" type="date" placeholder="请输入日期查询" format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
      <el-button class="btn-primary" @click="load">查询</el-button>
      <el-button class="btn-reset" @click="reset">重置</el-button>
    </div>

    <div class="table-container">
      <el-table :data="data.tableData" stripe>
        <el-table-column prop="money" label="充值金额">
          <template #default="scope">
            <b style="color: red">{{ scope.row.money }}元</b>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="充值人"></el-table-column>
        <el-table-column prop="type" label="支付方式"></el-table-column>
        <el-table-column prop="time" label="充值时间">
          <template #default="scope">
            {{ formatTime(scope.row.time) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="100">
          <template #default="scope">
            <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-container">
      <el-pagination @current-change="load" background layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

const formRef = ref()
const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  userName: null,
  time: null,
})

// 分页查询
const load = () => {
  request.get('/recharge/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      userName: data.userName,
      time: data.time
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
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 新增保存
const add = () => {
  request.post('/recharge/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 编辑保存
const update = () => {
  request.put('/recharge/update', data.form).then(res => {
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
    request.delete('/recharge/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  if (isNaN(d.getTime())) return time
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

// 重置
const reset = () => {
  data.userName = null
  load()
}
</script>

<style scoped>
.filter-bar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  border-radius: 14px;
  margin-bottom: 20px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  display: flex;
  align-items: center;
  gap: 10px;
}
.search-input {
  width: 300px;
}
.search-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
.search-input :deep(.el-input__inner) {
  color: #333;
}
.btn-primary {
  background: #fff;
  color: #667eea;
  border: none;
  border-radius: 14px;
  font-weight: 500;
}
.btn-primary:hover {
  background: #f0f0f0;
}
.btn-reset {
  background: rgba(255, 255, 255, 0.3);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 14px;
}
.btn-reset:hover {
  background: rgba(255, 255, 255, 0.5);
}
.table-container {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  margin-bottom: 20px;
}
.table-container :deep(.el-table) {
  background: #fff;
}
.table-container :deep(.el-table__header-wrapper) {
  background: linear-gradient(135deg, #f8f9fc 0%, #f0f2f7 100%);
}
.table-container :deep(.el-table__header-wrapper th) {
  background: transparent !important;
  color: #333;
  font-weight: 600;
  border-bottom: 2px solid #667eea;
}
.table-container :deep(.el-table__header-wrapper .cell) {
  color: #333 !important;
}
.table-container :deep(.el-table__row) {
  background: #fff;
}
.table-container :deep(.el-table__row--striped) {
  background: #f5f7fa;
}
.table-container :deep(.el-table__row:hover > td) {
  background: rgba(102, 126, 234, 0.1) !important;
}
.table-container :deep(.el-table__body td) {
  color: #333;
}
.pagination-container {
  background: #fff;
  border-radius: 14px;
  padding: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  display: flex;
  justify-content: center;
}
</style>