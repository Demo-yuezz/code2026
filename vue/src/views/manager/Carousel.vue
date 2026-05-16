<template>
  <div>
    <div class="filter-bar">
      <el-input v-model="data.goodsName" class="search-input" placeholder="请输入名称查询"></el-input>
      <el-button class="btn-query" @click="load">查询</el-button>
      <el-button class="btn-reset" @click="reset">重置</el-button>
      <el-button class="btn-add" @click="handleAdd">新增</el-button>
    </div>

    <div class="table-container">
      <el-table :data="data.tableData" stripe>
        <el-table-column prop="goodsName" label="商品"></el-table-column>
        <el-table-column prop="img" label="图片">
          <template #default="scope">
            <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported class="table-img"></el-image>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="160">
          <template #default="scope">
            <el-button type="primary" class="btn-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" class="btn-delete" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-container">
      <el-pagination @current-change="load" background layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <el-dialog title="轮播图信息" width="30%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close class="custom-dialog">
      <template #header>
        <div class="dialog-header">轮播图信息</div>
      </template>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="商品" prop="goodsId">
          <el-select style="width: 100%" v-model="data.form.goodsId">
            <el-option v-for="item in data.goodsList" :key="item.id" :value="item.id" :label="item.name"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="图片" prop="img">
          <el-upload
              :action="baseUrl + '/files/upload'"
              :on-success="handleFileUpload"
              list-type="picture"
              :show-file-list="false"
          >
            <div class="upload-card">
              <img v-if="data.form.img" :src="data.form.img" alt="" class="upload-img">
              <div v-else class="upload-placeholder">
                <span>上传图片</span>
              </div>
            </div>
          </el-upload>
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
import {ElMessageBox, ElMessage} from "element-plus";

const formRef = ref()
const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  goodsList: [],
  goodsName: null,
  rules: {
    goodsId: [
      { required: true, message: '请选择商品', trigger: 'change' },
    ],
    img: [
      { required: true, message: '请上传图片', trigger: 'blur' },
    ]
  }
})
const baseUrl = import.meta.env.VITE_BASE_URL
const handleFileUpload = (res) => {
  data.form.img = res.data
}

request.get('/goods/selectAll').then(res => {
  data.goodsList = res.data
})

// 分页查询
const load = () => {
  request.get('/carousel/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      goodsName: data.goodsName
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
  request.post('/carousel/add', data.form).then(res => {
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
  request.put('/carousel/update', data.form).then(res => {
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
    request.delete('/carousel/delete/' + id).then(res => {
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
  data.goodsName = null
  load()
}
</script>

<style scoped>
.filter-bar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 14px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  display: flex;
  align-items: center;
}

.search-input {
  width: 300px;
  margin-right: 10px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.btn-query {
  border-radius: 20px;
  background: #667eea;
  border: none;
  color: white;
}

.btn-reset {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.5);
  color: white;
  margin: 0 10px;
}

.btn-add {
  border-radius: 20px;
  background: white;
  border: none;
  color: #764ba2;
  margin-left: auto;
  font-weight: 600;
}

.table-container {
  background: white;
  border-radius: 14px;
  padding: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.table-container :deep(.el-table) {
  --el-table-border-color: transparent;
}

.table-container :deep(.el-table__header-wrapper th) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
}

.table-container :deep(.el-table__row--striped td) {
  background: #f5f7fa;
}

.table-container :deep(.el-table__row:hover > td) {
  background: rgba(102, 126, 234, 0.1) !important;
}

.table-img {
  width: 100px;
  height: 70px;
  border-radius: 8px;
  object-fit: cover;
}

.btn-edit {
  border-radius: 8px;
}

.btn-delete {
  border-radius: 8px;
}

.pagination-container {
  background: white;
  border-radius: 14px;
  padding: 15px 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  display: flex;
  justify-content: flex-end;
}

.custom-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  margin: 0;
  padding: 20px;
  border-radius: 8px 8px 0 0;
}

.custom-dialog :deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
}

.custom-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: white;
}

.dialog-header {
  color: white;
  font-weight: 600;
  font-size: 18px;
}

.upload-card {
  width: 200px;
  height: 150px;
  border-radius: 10px;
  border: 1px dashed #ccc;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.upload-card:hover {
  border-color: #764ba2;
  box-shadow: 0 4px 12px rgba(118, 75, 162, 0.2);
}

.upload-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 10px;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 14px;
  background: #fafafa;
}
</style>