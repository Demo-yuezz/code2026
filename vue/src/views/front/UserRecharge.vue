<template>
  <div class="recharge-wrapper">
    <div class="top-bar">
      <div class="filter-left">
        <el-date-picker v-model="data.time" type="date" placeholder="按日期查询" format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
      <div class="balance">
        <span class="balance-label">当前余额</span>
        <span class="balance-value">￥{{ data.user.account }}</span>
      </div>
      <el-button type="primary" @click="handleAdd" class="recharge-btn">发起充值</el-button>
    </div>

    <div class="recharge-card">
      <div class="card-title">充值记录 <span class="count">({{ data.total }})</span></div>
      <el-table :data="data.tableData" stripe class="recharge-table">
        <el-table-column prop="money" label="充值金额" width="160">
          <template #default="scope">
            <div class="money-cell">
              <span class="money-symbol">+</span>
              <span class="money-value">{{ scope.row.money }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="支付方式" width="160"></el-table-column>
        <el-table-column prop="time" label="充值时间">
          <template #default="scope">
            {{ formatTime(scope.row.time) }}
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          layout="total, prev, pager, next"
          v-model:page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          :total="data.total"
          @current-change="load"
        />
      </div>
    </div>

    <el-dialog title="用户充值" width="30%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-top: 20px">
        <el-form-item label="充值金额" prop="money">
          <el-input-number style="width: 200px" :min="1" v-model="data.form.money" />
        </el-form-item>
        <el-form-item label="支付方式" prop="type" style="margin-top: 20px">
          <el-radio-group v-model="data.form.type">
            <el-radio value="支付宝"><img style="width: 100px; height: 40px; border-radius: 6px" src="@/assets/imgs/zfb.png" alt=""></el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">确 认</el-button>
        </span>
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
  pageNum: 1, pageSize: 10, total: 0,
  formVisible: false, form: {},
  tableData: [], time: null,
  rules: {
    money: [{ required: true, message: '请输入金额', trigger: 'blur' }],
    type: [{ required: true, message: '请选择支付方式', trigger: 'change' }]
  }
})

const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  if (isNaN(d.getTime())) return time
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

const loadAccount = () => { request.get('/user/selectById/' + data.user.id).then(res => { data.user.account = res.data.account }) }
loadAccount()

const load = () => {
  request.get('/recharge/selectPage', {
    params: { pageNum: data.pageNum, pageSize: data.pageSize, userId: data.user.id, time: data.time }
  }).then(res => { data.tableData = res.data?.list; data.total = res.data?.total })
}
load()

const handleAdd = () => { data.form = { money: 1, type: '支付宝' }; data.formVisible = true }

const add = () => {
  data.form.userId = data.user.id
  if (data.form.type === '支付宝') {
    const formData = new FormData()
    formData.append('money', data.form.money)
    formData.append('userId', data.form.userId)
    fetch('http://localhost:9090/alipay/pay', { method: 'POST', body: formData })
      .then(res => res.text())
      .then(html => {
        const div = document.createElement('div')
        div.innerHTML = html
        document.body.appendChild(div)
        div.querySelector('form').submit()
      })
    data.formVisible = false
  } else {
    request.post('/recharge/add', data.form).then(res => {
      if (res.code === '200') { load(); loadAccount(); ElMessage.success('操作成功'); data.formVisible = false }
      else ElMessage.error(res.msg)
    })
  }
}

const update = () => {
  request.put('/recharge/update', data.form).then(res => {
    if (res.code === '200') { load(); ElMessage.success('操作成功'); data.formVisible = false }
    else ElMessage.error(res.msg)
  })
}

const save = () => { formRef.value.validate(valid => { if (valid) data.form.id ? update() : add() }) }
const reset = () => { data.userName = null; load() }
</script>

<style scoped>
.recharge-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-width: 900px;
  margin: 0 auto;
}

.top-bar {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.1);
}

.filter-left {
  display: flex;
  gap: 10px;
  flex: 1;
}

.balance {
  display: flex;
  align-items: center;
  gap: 8px;
}

.balance-label {
  color: #999;
  font-size: 14px;
}

.balance-value {
  color: #ff4757;
  font-size: 22px;
  font-weight: bold;
}

.recharge-btn {
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
}

.recharge-card {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.1);
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
}

.count {
  font-size: 14px;
  color: #999;
  font-weight: normal;
}

.money-cell {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #52c41a;
}

.money-symbol {
  font-size: 16px;
  font-weight: bold;
}

.money-value {
  font-size: 18px;
  font-weight: bold;
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>