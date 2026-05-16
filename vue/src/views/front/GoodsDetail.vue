<template>
  <div class="detail-wrapper">
    <div class="detail-card">
      <div class="detail-main">
        <div class="detail-left">
          <img :src="data.goods.img" alt="" class="main-img">
        </div>
        <div class="detail-right">
          <div class="goods-title">
            <el-tag type="danger" v-if="data.goods.recommend === '是'" effect="dark">推荐</el-tag>
            <span>{{ data.goods.name }}</span>
          </div>
          <div class="price-row">
            <div class="price-main">
              <span class="price-label">￥</span>
              <span class="price-value">{{ data.goods.price }}</span>
            </div>
            <div class="sales-info">累计销量 {{ data.goods.saleCount }}</div>
          </div>
          <div class="desc-box">{{ data.goods.description }}</div>
          <div class="action-row">
            <el-input-number style="width: 150px" :min="1" v-model="data.num"></el-input-number>
            <el-button @click="addCart" type="danger" plain class="action-btn">加入购物车</el-button>
            <el-button @click="handleAddOrder" type="danger" class="action-btn">立即购买</el-button>
          </div>
          <div class="service-note">
            <el-icon><InfoFilled /></el-icon>
            校园小卖部销售并发货，由小卖部提供发票和售后服务，请放心购买！
          </div>
          <div class="collect-row">
            <span class="collect-btn" @click="addCollect" v-if="!data.userCollect?.id">
              <el-icon><Star /></el-icon> 收藏
            </span>
            <span class="collect-btn collected" @click="removeCollect" v-if="data.userCollect?.id">
              <el-icon><StarFilled /></el-icon> 已收藏
            </span>
          </div>
        </div>
      </div>
    </div>

    <div class="detail-card">
      <div class="tab-bar">
        <span class="tab-item" :class="{ active: data.current === '商品详情' }" @click="changeTab('商品详情')">商品详情</span>
        <span class="tab-item" :class="{ active: data.current === '商品讨论' }" @click="changeTab('商品讨论')">商品讨论</span>
        <span class="tab-item" :class="{ active: data.current === '商品评价' }" @click="changeTab('商品评价')">商品评价</span>
      </div>

      <div v-if="data.current === '商品详情'" class="tab-content" v-html="data.goods.content"></div>

      <div v-if="data.current === '商品讨论'" class="tab-content">
        <div v-if="data.user.id" class="discussion-input">
          <img :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" class="avatar">
          <div class="input-right">
            <span class="username">{{ data.user.name }}</span>
            <el-input v-model="data.newComment" type="textarea" :rows="2" placeholder="发表看法..."></el-input>
            <el-button type="danger" size="small" @click="submitDiscussion">发表评论</el-button>
          </div>
        </div>

        <div v-if="data.discussionList.length === 0" class="empty-state">暂无讨论...</div>
        <div v-for="item in data.discussionList" :key="item.id" class="discussion-item">
          <img :src="item.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" class="avatar">
          <div class="discussion-body">
            <div class="comment-header">
              <span class="username">{{ item.userName }}</span>
              <span class="time">{{ item.time }}</span>
            </div>
            <div class="comment-text">{{ item.content }}</div>
            <div class="interaction-row">
              <span class="inter-btn" :style="{ color: isLiked(item.id) ? '#ff6b6b' : '#999' }" @click="addDiscussionLike(item.id)">
                <el-icon><Star /></el-icon> {{ item.likeCount || 0 }}
              </span>
              <span class="inter-btn" @click="showReplyInput(item.id)"><el-icon><ChatDotRound /></el-icon> 回复</span>
              <span class="inter-btn danger" @click="deleteComment(item.id)" v-if="item.userId === data.user.id"><el-icon><Delete /></el-icon> 删除</span>
            </div>

            <div v-if="data.replyingTo === item.id" class="reply-input">
              <el-input v-model="data.replyContent" :rows="2" placeholder="回复..."></el-input>
              <div class="reply-actions">
                <el-button size="small" @click="data.replyingTo = null">取消</el-button>
                <el-button size="small" type="primary" @click="submitDiscussionReply(item.id)">回复</el-button>
              </div>
            </div>

            <div v-if="item.children && item.children.length > 0" class="reply-list">
              <div v-for="reply in item.children" :key="reply.id" class="reply-item">
                <img :src="reply.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" class="avatar sm">
                <div class="reply-body">
                  <div class="comment-header">
                    <span class="username">{{ reply.userName }}</span>
                    <span class="time">{{ reply.time }}</span>
                  </div>
                  <div class="comment-text">{{ reply.content }}</div>
                  <div class="interaction-row">
                    <span class="inter-btn" :style="{ color: isLiked(reply.id) ? '#ff6b6b' : '#999' }" @click="addDiscussionLike(reply.id)">
                      <el-icon><Star /></el-icon> {{ reply.likeCount || 0 }}
                    </span>
                    <span class="inter-btn" @click="showReplyInput2(item.id, reply.id, reply.userName)">回复</span>
                    <span class="inter-btn danger" @click="deleteComment(reply.id)" v-if="reply.userId === data.user.id">删除</span>
                  </div>
                  <div v-if="data.replyingTo2 === reply.id" class="reply-input">
                    <el-input v-model="data.replyContent2" :rows="2" :placeholder="'回复 ' + reply.userName"></el-input>
                    <div class="reply-actions">
                      <el-button size="small" @click="data.replyingTo2 = null">取消</el-button>
                      <el-button size="small" type="primary" @click="submitDiscussionReply2(item.id)">回复</el-button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="data.current === '商品评价'" class="tab-content">
        <div v-if="data.commentList.length === 0" class="empty-state">暂无评价...</div>
        <div v-for="item in data.commentList" :key="item.id" class="comment-item">
          <img :src="item.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" class="avatar">
          <div class="comment-body">
            <div class="comment-header">
              <span class="username">{{ item.userName }}</span>
              <el-rate v-model="item.score" show-score allow-half disabled size="small" />
              <span class="time">{{ item.time }}</span>
            </div>
            <div class="comment-text">{{ item.content }}</div>
          </div>
        </div>
      </div>
    </div>

<el-dialog title="下单信息" width="420px" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <div class="order-dialog">
        <div class="dialog-product">
          <div class="product-info">
            <div class="product-price">单价：￥<span>{{ data.goods.price }}</span></div>
          </div>
          <div class="product-num">
            <span class="label">数量：</span>
            <el-input-number v-model="data.num" :min="1" size="small" />
          </div>
        </div>

        <div class="dialog-total">
          <span class="label">合计：</span>
          <span class="total-price">￥{{ (data.goods.price * data.num).toFixed(2) }}</span>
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
import { reactive, ref } from "vue";
import router from "@/router";
import request from "@/utils/request";
import {ElMessage, ElMessageBox} from "element-plus";
import { Star, StarFilled, ChatDotRound, Delete, InfoFilled } from "@element-plus/icons-vue";

const formRef = ref()
const data = reactive({
  user: JSON.parse(sessionStorage.getItem('system-user') || '{}'),
  id: router.currentRoute.value.query.id,
  goods: {},
  num: 1,
  current: '商品详情',
  commentList: [],
  discussionList: [],
  userCollect: {},
  form: {},
  formVisible: false,
  newComment: '',
  replyingTo: null,
  replyContent: '',
  replyingTo2: null,
  replyContent2: '',
  rootReplyId: null,
rules: {
    deliverType: [{ required: true, message: '请选择配送方式', trigger: 'change' }],
    contact: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
    phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
    address: [{ required: true, message: '请输入收货地址', trigger: 'blur' }]
  }
})

const changeTab = (tabName) => {
  data.current = tabName
  if (tabName === '商品评价') loadComment()
  else if (tabName === '商品讨论') loadDiscussion()
}

const loadComment = () => { request.get('/comment/goods/' + data.id).then(res => { data.commentList = res.data || [] }) }
const loadDiscussion = () => { request.get('/productComment/goods/' + data.id).then(res => { data.discussionList = res.data || [] }) }

const handleAddOrder = () => { data.form = {}; data.num = 1; data.formVisible = true }

const addOrder = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.userId = data.user.id
      data.form.cartList = [{ goodsId: data.id, num: data.num }]
      request.post('/orders/add', data.form).then(res => {
        if (res.code === '200') { ElMessage.success('下单成功'); data.formVisible = false }
        else ElMessage.error(res.msg)
      })
    }
  })
}

const addCart = () => {
  request.post('/cart/add', { goodsId: data.id, num: data.num, userId: data.user.id }).then(res => {
    if (res.code === '200') ElMessage.success('加入购物车成功')
    else ElMessage.error(res.msg)
  })
}

const loadCollect = () => {
  request.get('/collect/selectAll', { params: { goodsId: data.id, userId: data.user.id } }).then(res => {
    data.userCollect = res.data?.length > 0 ? res.data[0] : {}
  })
}
loadCollect()

const removeCollect = () => {
  request.delete('/collect/delete/' + data.userCollect.id).then(res => {
    if (res.code === '200') { ElMessage.success('操作成功'); loadCollect() }
    else ElMessage.error(res.msg)
  })
}

const addCollect = () => {
  request.post('/collect/add', { goodsId: data.id, userId: data.user.id }).then(res => {
    if (res.code === '200') { ElMessage.success('操作成功'); loadCollect() }
    else ElMessage.error(res.msg)
  })
}

const submitDiscussion = () => {
  if (!data.newComment.trim()) { ElMessage.warning('请输入评论内容'); return }
  request.post('/productComment/add', { goodsId: data.id, userId: data.user.id, content: data.newComment }).then(res => {
    if (res.code === '200') { ElMessage.success('评论成功'); data.newComment = ''; loadDiscussion() }
    else ElMessage.error(res.msg)
  })
}

const showReplyInput = (commentId) => { data.replyingTo = commentId; data.replyContent = '' }
const submitDiscussionReply = (parentId) => {
  if (!data.replyContent.trim()) { ElMessage.warning('请输入回复内容'); return }
  request.post('/productComment/add', { goodsId: data.id, userId: data.user.id, content: data.replyContent, parentId }).then(res => {
    if (res.code === '200') { ElMessage.success('回复成功'); data.replyingTo = null; data.replyContent = ''; loadDiscussion() }
    else ElMessage.error(res.msg)
  })
}

const showReplyInput2 = (rootId, replyId) => { data.rootReplyId = rootId; data.replyingTo2 = replyId; data.replyContent2 = '' }
const submitDiscussionReply2 = (rootId) => {
  if (!data.replyContent2.trim()) { ElMessage.warning('请输入回复内容'); return }
  request.post('/productComment/add', { goodsId: data.id, userId: data.user.id, content: data.replyContent2, parentId: rootId }).then(res => {
    if (res.code === '200') { ElMessage.success('回复成功'); data.replyingTo2 = null; data.replyContent2 = ''; loadDiscussion() }
    else ElMessage.error(res.msg)
  })
}

const addDiscussionLike = (id) => {
  let likedComments = JSON.parse(localStorage.getItem('likedComments') || '[]')
  if (likedComments.includes(id)) {
    request.post('/productComment/unlike/' + id).then(res => {
      if (res.code === '200') { likedComments = likedComments.filter(item => item !== id); localStorage.setItem('likedComments', JSON.stringify(likedComments)); loadDiscussion() }
    })
  } else {
    request.post('/productComment/like/' + id).then(res => {
      if (res.code === '200') { likedComments.push(id); localStorage.setItem('likedComments', JSON.stringify(likedComments)); loadDiscussion() }
    })
  }
}

const deleteComment = (id) => {
  ElMessageBox.confirm('确定删除这条评论吗?', '提示', { type: 'warning' }).then(() => {
    request.delete('/productComment/delete/' + id).then(res => { if (res.code === '200') { ElMessage.success('删除成功'); loadDiscussion() } })
  }).catch(() => {})
}

const isLiked = (id) => JSON.parse(localStorage.getItem('likedComments') || '[]').includes(id)

const load = () => { request.get('/goods/selectById/' + data.id).then(res => { data.goods = res.data }) }
load()
</script>

<style scoped>
.detail-wrapper {
  max-width: 1100px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-card {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 16px;
  padding: 28px;
  box-shadow: 0 4px 24px rgba(102, 126, 234, 0.12);
  backdrop-filter: blur(10px);
}

.detail-main {
  display: flex;
  gap: 40px;
}

.detail-left {
  flex-shrink: 0;
  position: relative;
}

.main-img {
  width: 420px;
  height: 420px;
  border-radius: 16px;
  object-fit: cover;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.main-img:hover {
  transform: scale(1.02);
}

.detail-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding-top: 8px;
}

.goods-title {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a1a;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  line-height: 1.4;
}

.price-row {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #fff5f5 0%, #ffe8e8 100%);
  border-radius: 12px;
  border: 1px solid #ffdede;
}

.price-main {
  display: flex;
  align-items: baseline;
  color: #ff4757;
}

.price-label {
  font-size: 20px;
  font-weight: 600;
}

.price-value {
  font-size: 42px;
  font-weight: 800;
  letter-spacing: -1px;
}

.sales-info {
  color: #888;
  font-size: 14px;
  padding: 6px 12px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.desc-box {
  padding: 18px;
  background: linear-gradient(135deg, #f8f5ff 0%, #f0ebff 100%);
  border-radius: 12px;
  line-height: 1.8;
  color: #555;
  font-size: 14px;
  border: 1px solid #ede4ff;
}

.action-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 8px 0;
}

.action-btn {
  padding: 14px 28px;
  font-weight: 600;
  font-size: 15px;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 71, 87, 0.3);
}

.service-note {
  font-size: 13px;
  color: #888;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #f9f9f9;
  border-radius: 8px;
  border-left: 3px solid #667eea;
}

.collect-row {
  display: flex;
  gap: 12px;
}

.collect-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #888;
  cursor: pointer;
  font-size: 14px;
  padding: 8px 16px;
  border-radius: 20px;
  background: #f5f5f5;
  transition: all 0.3s ease;
}

.collect-btn.collected {
  color: #ff6b6b;
  background: #fff0f0;
}

.collect-btn:hover {
  color: #667eea;
  background: #f0f5ff;
  transform: translateY(-2px);
}

.tab-bar {
  display: flex;
  gap: 0;
  border-bottom: 2px solid #f0f0f0;
  margin-bottom: 24px;
  background: #fafafa;
  border-radius: 12px 12px 0 0;
  padding: 4px;
}

.tab-item {
  padding: 14px 32px;
  font-size: 15px;
  color: #666;
  cursor: pointer;
  border-bottom: none;
  margin-bottom: 0;
  transition: all 0.3s ease;
  border-radius: 10px;
  font-weight: 500;
}

.tab-item:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.1);
}

.tab-item.active {
  color: white;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.tab-content {
  padding: 16px 0;
  min-height: 400px;
}

.empty-state {
  text-align: center;
  padding: 80px;
  color: #999;
  font-size: 15px;
}

.comment-item, .discussion-item {
  display: flex;
  gap: 14px;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.2s ease;
  border-radius: 12px;
  margin-bottom: 8px;
}

.comment-item:hover, .discussion-item:hover {
  background: #fafafa;
}

.avatar {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
  border: 2px solid white;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.avatar.sm { width: 34px; height: 34px; }

.comment-body, .discussion-body {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.username {
  font-weight: 600;
  color: #333;
  font-size: 14px;
}

.time {
  color: #aaa;
  font-size: 12px;
  margin-left: auto;
}

.comment-text {
  color: #555;
  font-size: 14px;
  line-height: 1.7;
  padding-left: 4px;
  border-left: 2px solid #e8e8e8;
}

.discussion-input {
  display: flex;
  gap: 14px;
  padding: 20px;
  background: linear-gradient(135deg, #f8f5ff 0%, #f0ebff 100%);
  border-radius: 14px;
  margin-bottom: 24px;
  border: 1px solid #ede4ff;
}

.input-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.interaction-row {
  display: flex;
  gap: 20px;
  margin-top: 12px;
}

.inter-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #999;
  font-size: 13px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 6px;
  transition: all 0.2s ease;
}

.inter-btn:hover {
  background: #f5f5f5;
  color: #667eea;
}

.inter-btn.danger {
  color: #ff6b6b;
}

.inter-btn.danger:hover {
  background: #fff0f0;
}

.reply-input {
  margin-top: 12px;
  padding: 12px;
  background: white;
  border-radius: 10px;
  border: 1px solid #eee;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.reply-actions {
  margin-top: 10px;
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.reply-list {
  margin-top: 14px;
  margin-left: 24px;
  padding: 14px;
  background: #fafafa;
  border-radius: 12px;
  border: 1px solid #f0f0f0;
}

.reply-item {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.reply-item:last-child {
  border-bottom: none;
}

.reply-body {
  flex: 1;
}

.order-dialog {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dialog-product {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #f8f5ff 0%, #e8eaff 100%);
  border-radius: 12px;
}

.dialog-product .product-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dialog-product .product-price {
  color: #ff4757;
  font-size: 16px;
  font-weight: bold;
}

.dialog-product .product-price span {
  font-size: 20px;
}

.dialog-product .product-num {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}

.dialog-product .label {
  color: #666;
  font-size: 14px;
}

.dialog-product .product-img {
  width: 100px;
  height: 100px;
  border-radius: 10px;
  object-fit: cover;
  flex-shrink: 0;
}

.dialog-product .product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 12px;
  min-width: 0;
}

.dialog-product .product-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  line-height: 1.4;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dialog-product .product-price {
  color: #ff4757;
  font-size: 20px;
  font-weight: bold;
}

.dialog-product .product-num {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}

.dialog-product .label {
  color: #666;
  font-size: 14px;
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
</style>