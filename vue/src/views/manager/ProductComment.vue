<template>
  <div class="comment-wrapper">
    <div class="filter-bar">
      <el-input v-model="data.name" class="search-input" placeholder="请输入商品名称查询" clearable>
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="comment-table">
      <el-table :data="data.tableData" stripe style="width: 100%">
        <el-table-column label="商品图片" width="100">
          <template #default="scope">
            <el-image :src="scope.row.goodsImg" style="width: 55px; height: 55px; border-radius: 8px; object-fit: cover;"></el-image>
          </template>
        </el-table-column>
        <el-table-column label="商品名称" prop="goodsName" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column label="用户" prop="userName" width="100"></el-table-column>
        <el-table-column label="评论内容" prop="content" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="点赞数" width="100">
          <template #default="scope">
            <el-tag type="danger" effect="plain" size="small">
              <el-icon><Star /></el-icon> {{ scope.row.likeCount || 0 }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="评论时间" prop="time" width="170"></el-table-column>
        <el-table-column label="操作" align="center" width="100" fixed="right">
          <template #default="scope">
            <el-button type="danger" size="small" plain @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination background layout="total, prev, pager, next" :page-size="data.pageSize" :current-page="data.pageNum" :total="data.total" @size-change="handleSizeChange" @current-change="handleCurrentChange"/>
    </div>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import { Search, Star } from "@element-plus/icons-vue";

const data = reactive({
  pageNum: 1,
  pageSize: 5,
  total: 0,
  tableData: [],
  name: null,
})

const load = () => {
  request.get('/productComment/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      goodsName: data.name
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}
load()

const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/productComment/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

const reset = () => {
  data.name = null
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
.comment-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-bar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 14px;
  padding: 18px 24px;
  display: flex;
  gap: 12px;
  align-items: center;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.3);
}

.search-input {
  width: 250px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  box-shadow: none;
  background: rgba(255, 255, 255, 0.95);
}

.comment-table {
  background: white;
  border-radius: 14px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  border: 1px solid #e8e8e8;
}

.comment-table :deep(.el-table__header-wrapper th) {
  background: linear-gradient(135deg, #f8f9fc 0%, #f0f2f7 100%);
  color: #555;
  font-weight: 600;
  border-bottom: 2px solid #667eea;
}

.comment-table :deep(.el-table__row:nth-child(odd)) {
  background: #ffffff;
}

.comment-table :deep(.el-table__row:nth-child(even)) {
  background: #f5f7fa;
}

.comment-table :deep(.el-table__row:hover) {
  background: #f0f5ff !important;
}

.pagination-wrap {
  background: white;
  border-radius: 14px;
  padding: 20px;
  display: flex;
  justify-content: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}
</style>
