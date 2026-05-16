<template>
  <div class="goods-wrapper">
    <div class="filter-bar">
      <div class="filter-left">
        <el-input v-model="data.name" class="search-input" placeholder="请输入商品名称" clearable>
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="data.categoryId" class="category-select" placeholder="请选择商品分类" clearable>
          <el-option v-for="item in data.categoryList" :key="item.id" :value="item.id" :label="item.name"></el-option>
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
      <div class="filter-right">
        <el-button type="primary" class="add-btn" @click="handleAdd">
          <el-icon><Plus /></el-icon> 新增商品
        </el-button>
      </div>
    </div>

    <div class="goods-table">
      <el-table :data="data.tableData" stripe style="width: 100%">
        <el-table-column prop="name" label="商品名称" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column label="商品图片" width="100">
          <template #default="scope">
            <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported style="width: 60px; height: 60px; border-radius: 8px;"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="90">
          <template #default="scope">
            <span class="price">￥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="简介" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column label="详情" width="100">
          <template #default="scope">
            <el-button type="primary" size="small" text @click="view(scope.row.content)">查看详情</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="store" label="库存" width="80">
          <template #default="scope">
            <el-tag type="info" effect="plain" size="small">{{ scope.row.store }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="100">
          <template #default="scope">
            <el-tag type="warning" effect="plain" size="small">{{ getCategoryName(scope.row.categoryId) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === '上架' ? 'success' : 'info'" effect="dark" size="small">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="推荐" width="100">
          <template #default="scope">
            <el-switch @change="updateRecommend(scope.row)" v-model="scope.row.recommendActive" active-color="#13ce66" inactive-color="#ff4946"></el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="views" label="浏览" width="60"></el-table-column>
        <el-table-column prop="saleCount" label="销量" width="60"></el-table-column>
        <el-table-column prop="time" label="创建时间" width="170"></el-table-column>
        <el-table-column label="操作" align="center" width="140" fixed="right">
          <template #default="scope">
            <div class="action-btns">
              <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="danger" size="small" plain @click="handleDelete(scope.row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination background layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" @size-change="handleSizeChange" @current-change="handleCurrentChange"/>
    </div>

    <el-dialog title="商品信息" width="55%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close class="goods-dialog">
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" class="goods-form">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item prop="name" label="名称">
              <el-input v-model="data.form.name" placeholder="请输入商品名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item prop="price" label="价格">
              <el-input-number :min="0" :precision="2" v-model="data.form.price" placeholder="请输入价格" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item prop="store" label="库存">
              <el-input v-model="data.form.store" placeholder="请输入库存"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item prop="categoryId" label="分类">
              <el-select style="width: 100%" v-model="data.form.categoryId" placeholder="请选择分类">
                <el-option v-for="item in data.categoryList" :key="item.id" :value="item.id" :label="item.name"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item prop="img" label="商品图片">
          <el-upload :action="uploadUrl" list-type="picture-card" :on-success="handleImgSuccess" :show-file-list="false">
            <el-icon v-if="!data.form.img" class="upload-icon"><Plus /></el-icon>
            <img v-else :src="data.form.img" class="upload-img">
          </el-upload>
        </el-form-item>
        <el-form-item prop="description" label="简介">
          <el-input type="textarea" :rows="2" v-model="data.form.description" placeholder="请输入商品简介"></el-input>
        </el-form-item>
        <el-form-item prop="status" label="上架状态">
          <el-radio-group v-model="data.form.status">
            <el-radio-button label="上架"></el-radio-button>
            <el-radio-button label="下架"></el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item prop="content" label="详情">
          <div class="editor-wrapper">
            <Toolbar :editor="editorRef" :mode="mode" />
            <Editor v-model="data.form.content" :mode="mode" :defaultConfig="editorConfig" @onCreated="handleCreated" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog title="商品详情" v-model="data.viewVisible" width="50%" :close-on-click-modal="false" destroy-on-close>
      <div class="detail-content" v-html="data.content"></div>
      <template #footer>
        <el-button @click="data.viewVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import '@wangeditor/editor/dist/css/style.css'
import {onBeforeUnmount, shallowRef} from "vue";
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { Search, Plus } from "@element-plus/icons-vue";

const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'
const formRef = ref()
const data = reactive({
  pageNum: 1,
  pageSize: 5,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  categoryList: [],
  name: null,
  categoryId: null,
  viewVisible: false,
  content: null,
  rules: {
    name: [
      { required: true, message: '请输入名称', trigger: 'blur' }
    ],
    img: [
      { required: true, message: '请输入图片', trigger: 'blur' }
    ],
    price: [
      { required: true, message: '请输入价格', trigger: 'blur' }
    ],
    description: [
      { required: true, message: '请输入简介', trigger: 'blur' }
    ],
    content: [
      { required: true, message: '请输入详情', trigger: 'blur' }
    ],
    store: [
      { required: true, message: '请输入库存', trigger: 'blur' }
    ],
    categoryId: [
      { required: true, message: '请选择分类ID', trigger: 'change' }
    ]
  }
})

/* wangEditor5 初始化开始 */
const baseUrl = import.meta.env.VITE_BASE_URL
const editorRef = shallowRef()  // 编辑器实例，必须用 shallowRef
const mode = 'default'
const editorConfig = { MENU_CONF: {} }
// 图片上传配置
editorConfig.MENU_CONF['uploadImage'] = {
  server: baseUrl + '/files/wang/upload',  // 服务端图片上传接口
  fieldName: 'file'  // 服务端图片上传接口参数
}
// 组件销毁时，也及时销毁编辑器，否则可能会造成内存泄漏
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})
// 记录 editor 实例，重要！
const handleCreated = (editor) => {
  editorRef.value = editor
}
/* wangEditor5 初始化结束 */

const view = (content) => {
  data.content = content
  data.viewVisible = true
}

// 获取分类名称
const getCategoryName = (categoryId) => {
  const category = data.categoryList.find(cat => cat.id === categoryId)
  return category ? category.name : '-'
}

// 处理文件上传的钩子
const handleImgSuccess = (res) => {
  data.form.img = res.data  // res.data就是文件上传返回的文件路径，获取到路径后赋值表单的属性
}
request.get('/category/selectAll').then(res => {
  data.categoryList = res.data
})
// 分页查询
const load = () => {
  request.get('/goods/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      categoryId: data.categoryId
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.tableData.forEach(v => {
      v.recommendActive = v.recommend === '是'
    })
    data.total = res.data?.total
  })
}
load()
// 新增
const handleAdd = () => {
  data.form = { status: '上架', price: 0, recommend: '否' }
  data.formVisible = true
}

// 编辑
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 新增保存
const add = () => {
  request.post('/goods/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const updateRecommend = (row) => {
  data.form = row
  data.form.recommend = row.recommendActive ? '是' : '否'
  update()
}

// 编辑保存
const update = () => {
  request.put('/goods/update', data.form).then(res => {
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
  formRef.value.validate((valid) => {
    if (valid) {  // 表示表单校验通过
      data.form.id ? update() : add()
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/goods/delete/' + id).then(res => {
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
  data.name = null
  data.categoryId = null
  load()
}
const handleSizeChange = (size) => {
  data.pageSize = size
  load()
}

const handleCurrentChange = (current) => {
  data.pageNum = current
  load()
}
</script>

<style scoped>
.goods-wrapper {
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
  width: 200px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  box-shadow: none;
  background: rgba(255, 255, 255, 0.95);
}

.category-select {
  width: 180px;
}

.category-select :deep(.el-select__wrapper) {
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

.goods-table {
  background: white;
  border-radius: 14px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  border: 1px solid #e8e8e8;
}

.goods-table :deep(.el-table__header-wrapper th) {
  background: linear-gradient(135deg, #f8f9fc 0%, #f0f2f7 100%);
  color: #555;
  font-weight: 600;
  border-bottom: 2px solid #667eea;
}

.goods-table :deep(.el-table__row) {
  transition: all 0.2s;
}

.goods-table :deep(.el-table__row:nth-child(odd)) {
  background: #ffffff;
}

.goods-table :deep(.el-table__row:nth-child(even)) {
  background: #f5f7fa;
}

.goods-table :deep(.el-table__row:hover) {
  background: #f0f5ff !important;
}

.price {
  color: #ff4757;
  font-weight: 700;
  font-size: 15px;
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

.goods-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  margin: 0;
}

.goods-dialog :deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
}

.goods-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: white;
}

.goods-form :deep(.el-form-item__label) {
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

.editor-wrapper {
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  overflow: hidden;
}

.detail-content {
  padding: 20px;
  line-height: 1.8;
}

.detail-content :deep(img) {
  max-width: 100%;
}
</style>