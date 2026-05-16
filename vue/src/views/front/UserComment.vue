<template>
  <div class="comment-wrapper">
    <div class="tab-card">
      <el-radio-group v-model="data.tab" @change="changeTab">
        <el-radio-button value="comment">我的评价</el-radio-button>
        <el-radio-button value="discussion">我的讨论</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="data.tab === 'comment'">
      <div class="filter-card">
        <el-input v-model="data.content" placeholder="评价内容" clearable style="width: 200px"></el-input>
        <el-input v-model="data.goodsName" placeholder="商品名称" clearable style="width: 200px"></el-input>
        <el-button type="primary" @click="loadComment">查询</el-button>
        <el-button @click="resetComment">重置</el-button>
      </div>

      <div class="table-card">
        <el-table :data="data.commentList" stripe class="comment-table">
          <el-table-column label="商品" width="120">
            <template #default="scope">
              <el-image style="width: 60px; height: 60px; display: block; border-radius: 8px" :src="scope.row.goodsImg" :preview-src-list="[scope.row.goodsImg]" preview-teleported></el-image>
            </template>
          </el-table-column>
          <el-table-column label="商品名称" show-overflow-tooltip>
            <template #default="scope">
              <a :href="'/front/goodsDetail?id=' + scope.row.goodsId" class="goods-link">{{ scope.row.goodsName }}</a>
            </template>
          </el-table-column>
          <el-table-column prop="orderNo" label="订单编号" width="160"></el-table-column>
          <el-table-column label="评分" width="160">
            <template #default="scope">
              <el-rate disabled allow-half show-score v-model="scope.row.score" />
            </template>
          </el-table-column>
          <el-table-column prop="content" label="评价内容" show-overflow-tooltip></el-table-column>
          <el-table-column prop="time" label="时间" width="160"></el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination-card">
        <el-pagination
          background layout="total, prev, pager, next"
          v-model:page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          :total="data.total"
          @current-change="loadComment"
        />
      </div>
    </div>

    <div v-if="data.tab === 'discussion'">
      <div class="table-card">
        <el-table :data="data.discussionList" stripe class="comment-table">
          <el-table-column label="商品" width="100">
            <template #default="scope">
              <el-image style="width: 50px; height: 50px; display: block; border-radius: 6px" :src="scope.row.goodsImg || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" :preview-src-list="[scope.row.goodsImg]" preview-teleported></el-image>
            </template>
          </el-table-column>
          <el-table-column label="商品名称">
            <template #default="scope">
              <a :href="'/front/goodsDetail?id=' + scope.row.goodsId" class="goods-link">{{ scope.row.goodsName || '商品' }}</a>
            </template>
          </el-table-column>
          <el-table-column prop="content" label="讨论内容" show-overflow-tooltip></el-table-column>
          <el-table-column prop="likeCount" label="点赞数" width="100"></el-table-column>
          <el-table-column prop="time" label="发表时间" width="160"></el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button type="danger" size="small" @click="handleDeleteDiscussion(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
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
import {ElMessageBox, ElMessage} from "element-plus";

const formRef = ref()
const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
  tab: 'comment', pageNum: 1, pageSize: 10, total: 0,
  formVisible: false, form: {},
  commentList: [], discussionList: [],
  content: null, goodsName: null,
  rules: {
    score: [{ required: true, message: '请输入评分', trigger: 'change' }],
    content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
  }
})

const changeTab = () => { if (data.tab === 'comment') loadComment(); else loadDiscussion() }

const loadComment = () => {
  request.get('/comment/selectPage', {
    params: { pageNum: data.pageNum, pageSize: data.pageSize, content: data.content, goodsName: data.goodsName, userId: data.user.id }
  }).then(res => { data.commentList = res.data?.list; data.total = res.data?.total })
}

const loadDiscussion = () => {
  request.get('/productComment/myComments', { params: { userId: data.user.id } }).then(res => { data.discussionList = res.data || [] })
}

const handleEdit = (row) => { data.form = JSON.parse(JSON.stringify(row)); data.formVisible = true }

const add = () => {
  request.post('/comment/add', data.form).then(res => {
    if (res.code === '200') { loadComment(); ElMessage.success('操作成功'); data.formVisible = false }
    else ElMessage.error(res.msg)
  })
}

const update = () => {
  request.put('/comment/update', data.form).then(res => {
    if (res.code === '200') { loadComment(); ElMessage.success('操作成功'); data.formVisible = false }
    else ElMessage.error(res.msg)
  })
}

const save = () => { formRef.value.validate(valid => { if (valid) data.form.id ? update() : add() }) }

const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/comment/delete/' + id).then(res => { if (res.code === '200') { loadComment(); ElMessage.success('操作成功') } else ElMessage.error(res.msg) })
  }).catch(() => {})
}

const handleDeleteDiscussion = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/productComment/delete/' + id).then(res => { if (res.code === '200') { loadDiscussion(); ElMessage.success('操作成功') } else ElMessage.error(res.msg) })
  }).catch(() => {})
}

const resetComment = () => { data.content = null; data.goodsName = null; loadComment() }

loadComment()
</script>

<style scoped>
.comment-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.tab-card, .filter-card, .table-card, .pagination-card {
  background: white;
  border-radius: 12px;
  padding: 16px 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.filter-card {
  display: flex;
  gap: 10px;
  align-items: center;
}

.goods-link {
  color: #667eea;
  text-decoration: none;
}

.goods-link:hover {
  text-decoration: underline;
}

.pagination-card {
  display: flex;
  justify-content: center;
  padding: 16px;
}
</style>