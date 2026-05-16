<template>
  <div class="user-wrapper">
    <div class="filter-bar">
      <div class="filter-left">
        <el-input v-model="data.name" class="search-input" placeholder="请输入名称查询" clearable>
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
      <div class="filter-right">
        <el-button type="primary" class="add-btn" @click="handleAdd">
          <el-icon><Plus /></el-icon> 新增用户
        </el-button>
      </div>
    </div>

    <div class="user-table">
      <el-table :data="data.tableData" stripe style="width: 100%">
        <el-table-column prop="username" label="账号" width="120"></el-table-column>
        <el-table-column prop="name" label="姓名" width="100"></el-table-column>
        <el-table-column label="头像" width="80">
          <template #default="scope">
            <el-image v-if="scope.row.avatar" style="width: 45px; height: 45px; border-radius: 50%; object-fit: cover;"
                      :src="scope.row.avatar" :preview-src-list="[scope.row.avatar]" preview-teleported></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.role === '管理员' ? 'danger' : 'primary'" effect="dark" size="small">{{ scope.row.role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="account" label="账户余额" width="120">
          <template #default="scope">
            <span class="account">￥{{ scope.row.account }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" width="120"></el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="150"></el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="scope">
            <div class="action-btns">
              <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="danger" size="small" plain @click="del(scope.row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="data.pageNum" v-model:page-size="data.pageSize"
                     @current-change="load" background layout="total, prev, pager, next" :total="data.total" />
    </div>

    <el-dialog title="用户信息" v-model="data.formVisible" width="450px" destroy-on-close class="user-dialog">
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" class="user-form">
        <el-form-item prop="username" label="账号">
          <el-input :disabled="data.form.id !== undefined" v-model="data.form.username" placeholder="请输入账号"></el-input>
        </el-form-item>
        <el-form-item prop="name" label="姓名">
          <el-input v-model="data.form.name" placeholder="请输入姓���"></el-input>
        </el-form-item>
        <el-form-item prop="avatar" label="头像">
          <el-upload :action="baseUrl + '/files/upload'" list-type="picture-card" :on-success="handleFileUpload" :show-file-list="false">
            <el-icon v-if="!data.form.avatar" class="upload-icon"><Plus /></el-icon>
            <img v-if="data.form.avatar" :src="data.form.avatar" class="upload-img">
          </el-upload>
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
import { reactive, ref } from "vue";
import { Search, Plus } from "@element-plus/icons-vue";
import request from "@/utils/request";
import {ElMessage, ElMessageBox} from "element-plus";

const baseUrl = import.meta.env.VITE_BASE_URL
const formRef = ref()
const data = reactive({
  name: null,
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 5,
  formVisible:false,
  form:{},
  rules:{
    username: [
      { required: true,message:'请输入账号', trigger: 'blur'},
    ]
  }
})

const load = () => {
  request.get('/user/selectPage' ,{
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list
      data.total = res.data?.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}
load()

const reset = () => {
  data.name = null
  load()
}

const del = (id) => {
  ElMessageBox.confirm('您确定删除吗？', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/user/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

const add = () => {
  request.post('/user/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const update = () => {
  request.put('/user/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      data.form.id ? update() : add()
    }
  })
}

const handleFileUpload = (res) => {
  data.form.avatar = res.data
}
</script>

<style scoped>
.user-wrapper {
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
  width: 220px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  box-shadow: none;
  background: rgba(255, 255, 255, 0.95);
}

.add-btn {
  border-radius: 20px;
  background: white;
  color: #667eea;
  border: none;
  font-weight: 600;
}

.add-btn:hover {
  background: #f0f5ff;
  color: #667eea;
}

.user-table {
  background: white;
  border-radius: 14px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  border: 1px solid #e8e8e8;
}

.user-table :deep(.el-table__header-wrapper th) {
  background: linear-gradient(135deg, #f8f9fc 0%, #f0f2f7 100%);
  color: #555;
  font-weight: 600;
  border-bottom: 2px solid #667eea;
}

.user-table :deep(.el-table__row:nth-child(odd)) {
  background: #ffffff;
}

.user-table :deep(.el-table__row:nth-child(even)) {
  background: #f5f7fa;
}

.user-table :deep(.el-table__row:hover) {
  background: #f0f5ff !important;
}

.account {
  color: #ff4757;
  font-weight: 700;
}

.action-btns {
  display: flex;
  gap: 8px;
}

.action-btns .el-button {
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

.user-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  margin: 0;
}

.user-dialog :deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
}

.user-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: white;
}

.user-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #555;
}

.upload-icon {
  font-size: 28px;
  color: #999;
}

.upload-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
</style>