<template>
  <div class="product-detail-page">
    <!-- 面包屑 -->
    <div class="breadcrumb-bar">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/u/dashboard' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>商品详情</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div v-loading="loading" class="detail-content">
      <!-- 顶部商品信息 -->
      <div v-if="product" class="product-main">
        <div class="product-gallery">
          <el-image
            v-if="product.image"
            :src="getImageUrl(product.image)"
            fit="cover"
            class="main-image"
            :preview-src-list="[getImageUrl(product.image)]"
            preview-teleported
          />
          <div v-else class="image-fallback">
            <el-icon :size="80" color="#b7eb8f"><Grape /></el-icon>
            <span>暂无商品图片</span>
          </div>
        </div>

        <div class="product-info">
          <h1 class="product-title">{{ product.productName }}</h1>
          <p class="product-subtitle">{{ product.description || '新鲜直供，品质保证' }}</p>

          <div class="price-block">
            <div class="price-row">
              <span class="price-label">价格</span>
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ product.price }}</span>
              <span class="price-unit">/{{ product.unit }}</span>
            </div>
          </div>

          <div class="info-rows">
            <div class="info-row">
              <span class="info-label">单位</span>
              <span class="info-value">{{ product.unit }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">分类</span>
              <span class="info-value">
                <el-tag size="small" type="success">{{ product.categoryName || '未分类' }}</el-tag>
              </span>
            </div>
            <div class="info-row">
              <span class="info-label">供应商</span>
              <span class="info-value">{{ product.supplierName || '官方自营' }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">库存</span>
              <span class="info-value">
                <span v-if="product.stockQuantity > 0" class="stock-ok">有货 ({{ product.stockQuantity }}{{ product.unit }})</span>
                <span v-else class="stock-out">暂时缺货</span>
              </span>
            </div>
            <div class="info-row">
              <span class="info-label">销量</span>
              <span class="info-value">{{ reviewStats.totalCount || 0 }} 人已评价</span>
            </div>
            <div class="info-row">
              <span class="info-label">评分</span>
              <span class="info-value">
                <el-rate v-model="avgRating" disabled show-score text-color="#fadb14" score-template="{value} 分" />
              </span>
            </div>
          </div>

          <div class="quantity-row">
            <span class="info-label">数量</span>
            <el-input-number
              v-model="buyQuantity"
              :min="1"
              :max="product.stockQuantity || 1"
              :disabled="product.stockQuantity <= 0"
              controls-position="right"
            />
            <span class="stock-hint">{{ product.unit }}</span>
          </div>

          <div class="action-buttons">
            <el-button
              v-if="userStore.isUser"
              size="large"
              :disabled="product.stockQuantity <= 0"
              @click="handleAddToCart"
              :loading="cartLoading"
            >
              <el-icon><ShoppingCart /></el-icon>
              加入购物车
            </el-button>
            <el-button
              v-if="userStore.isUser"
              size="large"
              type="primary"
              class="buy-btn"
              :disabled="product.stockQuantity <= 0"
              @click="openCheckout"
            >
              <el-icon><ShoppingBag /></el-icon>
              立即购买
            </el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && !product" description="商品不存在或已下架" />

      <!-- Tab 区域 -->
      <div v-if="product" class="detail-tabs">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="商品详情" name="detail">
            <div class="tab-content">
              <div class="desc-section">
                <h3>商品描述</h3>
                <p class="desc-text">{{ product.description || '暂无详细描述' }}</p>
              </div>
              <div class="supplier-card">
                <h3>供应商信息</h3>
                <div class="supplier-info">
                  <el-icon :size="36" color="#2d6a4f"><User /></el-icon>
                  <div class="supplier-detail">
                    <span class="supplier-name">{{ product.supplierName || '官方自营' }}</span>
                    <span class="supplier-tag">认证供应商</span>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane :label="`用户评价 (${reviewStats.totalCount || 0})`" name="review">
            <div class="tab-content">
              <!-- 评价统计 -->
              <div class="review-stats-bar">
                <div class="stats-left">
                  <div class="stats-score">
                    <span class="score-num">{{ reviewStats.avgRating || '0.0' }}</span>
                    <span class="score-label">综合评分</span>
                  </div>
                  <div class="stats-stars">
                    <el-rate :model-value="Number(reviewStats.avgRating) || 0" disabled />
                    <span class="stats-count">共 {{ reviewStats.totalCount || 0 }} 条评价</span>
                  </div>
                </div>
                <div class="stats-right">
                  <div class="stats-good">
                    <span class="good-rate">{{ goodRate }}%</span>
                    <span class="good-label">好评率</span>
                  </div>
                  <div class="rating-bars">
                    <div v-for="star in 5" :key="star" class="rating-bar-row">
                      <span class="bar-label">{{ 6 - star }}星</span>
                      <div class="bar-track">
                        <div class="bar-fill" :style="{ width: getRatingPercent(6 - star) + '%' }"></div>
                      </div>
                      <span class="bar-count">{{ reviewStats.distribution?.[6 - star] || 0 }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 评价列表 -->
              <div class="review-list">
                <div v-for="review in reviews" :key="review.id" class="review-item">
                  <div class="review-header">
                    <div class="review-user">
                      <el-avatar :size="36" :src="review.avatar ? getImageUrl(review.avatar) : ''">
                        <el-icon><User /></el-icon>
                      </el-avatar>
                      <div class="review-user-info">
                        <span class="review-username">{{ review.username || review.realName || '匿名用户' }}</span>
                        <el-rate :model-value="review.rating" disabled size="small" />
                      </div>
                    </div>
                    <span class="review-time">{{ formatDateTime(review.createTime) }}</span>
                  </div>
                  <p class="review-content">{{ review.content }}</p>
                  <div v-if="review.images" class="review-images">
                    <el-image
                      v-for="(img, idx) in parseImages(review.images)"
                      :key="idx"
                      :src="getImageUrl(img)"
                      fit="cover"
                      class="review-thumb"
                      :preview-src-list="parseImages(review.images).map(i => getImageUrl(i))"
                      :initial-index="idx"
                      preview-teleported
                    />
                  </div>
                </div>
                <el-empty v-if="reviews.length === 0" description="暂无评价" />
              </div>

              <div class="pagination-wrapper" v-if="reviewTotal > 0">
                <el-pagination
                  v-model:current-page="reviewPage"
                  :page-size="reviewPageSize"
                  :total="reviewTotal"
                  layout="prev, pager, next"
                  @current-change="loadReviews"
                />
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane :label="`商品咨询 (${questionTotal})`" name="question">
            <div class="tab-content">
              <!-- 提问输入 -->
              <div v-if="userStore.token" class="ask-box">
                <el-input
                  v-model="questionContent"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入您想咨询的问题..."
                  maxlength="500"
                  show-word-limit
                />
                <el-button
                  type="primary"
                  class="ask-btn"
                  :loading="questionSubmitting"
                  :disabled="!questionContent.trim()"
                  @click="submitQuestion"
                >
                  提交咨询
                </el-button>
              </div>
              <div v-else class="login-hint">
                <el-icon><Warning /></el-icon>
                <span>请先 <el-button type="primary" link @click="$router.push('/login')">登录</el-button> 后再提问</span>
              </div>

              <!-- 问答列表 -->
              <div class="qa-list">
                <div v-for="q in questions" :key="q.id" class="qa-item">
                  <div class="qa-question">
                    <div class="qa-tag qa-tag-q">问</div>
                    <div class="qa-body">
                      <p class="qa-text">{{ q.content }}</p>
                      <div class="qa-meta">
                        <span>{{ q.username || q.realName || '匿名用户' }}</span>
                        <span>{{ formatDateTime(q.createTime) }}</span>
                      </div>
                    </div>
                  </div>
                  <div v-if="q.reply" class="qa-answer">
                    <div class="qa-tag qa-tag-a">答</div>
                    <div class="qa-body">
                      <p class="qa-text">{{ q.reply }}</p>
                      <div class="qa-meta">
                        <span>{{ q.replyUsername || q.replyRealName || '商家' }}</span>
                        <span>{{ formatDateTime(q.replyTime) }}</span>
                      </div>
                    </div>
                  </div>
                  <!-- 商家/供应商回复按钮 -->
                  <div v-if="!q.reply && canReply" class="qa-reply-box">
                    <el-input
                      v-model="q._replyContent"
                      type="textarea"
                      :rows="2"
                      placeholder="输入回复内容..."
                      size="small"
                    />
                    <el-button
                      type="primary"
                      size="small"
                      :loading="q._replyLoading"
                      :disabled="!q._replyContent?.trim()"
                      @click="submitReply(q)"
                    >
                      回复
                    </el-button>
                  </div>
                </div>
                <el-empty v-if="questions.length === 0" description="暂无咨询" />
              </div>

              <div class="pagination-wrapper" v-if="questionTotal > 0">
                <el-pagination
                  v-model:current-page="questionPage"
                  :page-size="questionPageSize"
                  :total="questionTotal"
                  layout="prev, pager, next"
                  @current-change="loadQuestions"
                />
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 购买结算对话框 -->
    <el-dialog v-model="checkoutVisible" width="560px" destroy-on-close :show-close="!buyLoading" class="checkout-dialog">
      <template #header>
        <div class="checkout-header">
          <el-icon :size="20" color="#52c41a"><ShoppingCart /></el-icon>
          <span>确认订单</span>
        </div>
      </template>
      <div class="checkout-body" v-if="product">
        <!-- 商品信息卡 -->
        <div class="checkout-product">
          <div class="checkout-product-img">
            <el-image v-if="product.image" :src="getImageUrl(product.image)" fit="cover" style="width: 80px; height: 80px; border-radius: 6px" />
            <div v-else class="checkout-img-placeholder">
              <el-icon :size="28" color="#b7eb8f"><Grape /></el-icon>
            </div>
          </div>
          <div class="checkout-product-detail">
            <h4>{{ product.productName }}</h4>
            <p class="checkout-product-desc">{{ product.description || '新鲜直供，品质保证' }}</p>
            <div class="checkout-product-price">
              <span class="checkout-unit-price">¥{{ product.price }}</span>
              <span class="checkout-unit">/{{ product.unit }}</span>
            </div>
          </div>
          <div class="checkout-quantity">
            <span class="checkout-quantity-label">数量</span>
            <el-input-number v-model="buyQuantity" :min="1" :max="product.stockQuantity || 999" size="default" controls-position="right" />
          </div>
        </div>

        <!-- 收货信息 -->
        <div class="checkout-section">
          <div class="checkout-section-title">
            <el-icon><Location /></el-icon> 收货信息
          </div>
          <div class="checkout-form-row">
            <div class="checkout-form-item">
              <label>收货地址</label>
              <el-input v-model="buyAddress" placeholder="请输入详细收货地址" />
            </div>
          </div>
          <div class="checkout-form-row">
            <div class="checkout-form-item">
              <label>联系电话</label>
              <el-input v-model="buyPhone" placeholder="请输入联系电话" />
            </div>
          </div>
        </div>

        <!-- 支付信息 -->
        <div class="checkout-section">
          <div class="checkout-section-title">
            <el-icon><Wallet /></el-icon> 支付方式
          </div>
          <div class="checkout-pay-method">
            <div class="pay-method-option active">
              <el-icon :size="20" color="#52c41a"><Wallet /></el-icon>
              <div class="pay-method-info">
                <span class="pay-method-name">余额支付</span>
                <span class="pay-method-balance">可用 ¥{{ formatBalance }}</span>
              </div>
              <el-icon color="#52c41a"><CircleCheckFilled /></el-icon>
            </div>
          </div>
          <div v-if="Number(userStore.userInfo.balance) < totalAmount" class="checkout-insufficient">
            <el-icon color="#f56c6c"><WarningFilled /></el-icon>
            <span>余额不足，还需 ¥{{ (totalAmount - Number(userStore.userInfo.balance || 0)).toFixed(2) }}</span>
            <el-button type="primary" size="small" link @click="$router.push('/u/profile?tab=wallet'); checkoutVisible = false">去充值</el-button>
          </div>
          <div class="checkout-form-row" style="margin-top: 12px">
            <div class="checkout-form-item">
              <label>支付密码</label>
              <el-input v-model="buyPayPassword" type="password" placeholder="请输入6位支付密码" show-password />
            </div>
          </div>
        </div>

        <!-- 订单汇总 -->
        <div class="checkout-summary">
          <div class="checkout-summary-row">
            <span>商品金额</span>
            <span>¥{{ product.price }} × {{ buyQuantity }}</span>
          </div>
          <div class="checkout-summary-row">
            <span>运费</span>
            <span class="free-shipping">免运费</span>
          </div>
          <div class="checkout-summary-total">
            <span>实付金额</span>
            <span class="checkout-total-value">¥{{ totalAmount.toFixed(2) }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="checkout-footer">
          <div class="checkout-footer-left">
            合计：<span class="checkout-footer-price">¥{{ totalAmount.toFixed(2) }}</span>
          </div>
          <div class="checkout-footer-right">
            <el-button size="large" @click="checkoutVisible = false">取消</el-button>
            <el-button
              size="large"
              type="danger"
              :loading="buyLoading"
              :disabled="!buyPayPassword || !buyAddress || !buyPhone || Number(userStore.userInfo.balance) < totalAmount"
              @click="confirmBuy"
            >
              <el-icon v-if="!buyLoading"><Lock /></el-icon>
              立即支付
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProductById } from '../../api/product'
import { addToCart } from '../../api/cart'
import { addOrder, payOrder } from '../../api/order'
import { getReviewList, getReviewStats } from '../../api/review'
import { getQuestionList, addQuestion, replyQuestion } from '../../api/question'
import { getDefaultAddress } from '../../api/address'
import { useUserStore } from '../../stores/user'
import { formatDateTime } from '../../utils/date'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const productId = computed(() => route.params.id)
const loading = ref(true)
const product = ref(null)
const activeTab = ref('detail')

// 购买数量
const buyQuantity = ref(1)
const cartLoading = ref(false)

// 评价相关
const reviews = ref([])
const reviewPage = ref(1)
const reviewPageSize = 10
const reviewTotal = ref(0)
const reviewStats = ref({
  avgRating: 0,
  totalCount: 0,
  goodCount: 0,
  distribution: {}
})

const avgRating = computed(() => Number(reviewStats.value.avgRating) || 0)

const goodRate = computed(() => {
  const total = reviewStats.value.totalCount || 0
  if (total === 0) return 0
  const good = reviewStats.value.goodCount || (reviewStats.value.distribution?.[4] || 0) + (reviewStats.value.distribution?.[5] || 0)
  return Math.round((good / total) * 100)
})

const getRatingPercent = (star) => {
  const total = reviewStats.value.totalCount || 0
  if (total === 0) return 0
  const count = reviewStats.value.distribution?.[star] || 0
  return Math.round((count / total) * 100)
}

// 咨询相关
const questions = ref([])
const questionPage = ref(1)
const questionPageSize = 10
const questionTotal = ref(0)
const questionContent = ref('')
const questionSubmitting = ref(false)

const canReply = computed(() => {
  const roleId = userStore.userInfo.roleId
  return roleId === 2 || roleId === 3
})

// 结算相关
const checkoutVisible = ref(false)
const buyAddress = ref('')
const buyPhone = ref('')
const buyPayPassword = ref('')
const buyLoading = ref(false)

const formatBalance = computed(() => {
  const b = userStore.userInfo.balance
  if (b === null || b === undefined) return '0.00'
  return Number(b).toFixed(2)
})

const totalAmount = computed(() => {
  if (!product.value) return 0
  return Number((product.value.price * buyQuantity.value).toFixed(2))
})

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `/api/file/preview?path=${path}`
}

const parseImages = (images) => {
  if (!images) return []
  if (Array.isArray(images)) return images
  try {
    const parsed = JSON.parse(images)
    return Array.isArray(parsed) ? parsed : [images]
  } catch {
    return images.split(',').filter(Boolean)
  }
}

// 加载商品详情
const loadProduct = async () => {
  loading.value = true
  try {
    const res = await getProductById(productId.value)
    product.value = res.data
  } catch {
    ElMessage.error('加载商品信息失败')
  } finally {
    loading.value = false
  }
}

// 加载评价统计
const loadReviewStats = async () => {
  try {
    const res = await getReviewStats(productId.value)
    reviewStats.value = res.data || reviewStats.value
  } catch { /* ignore */ }
}

// 加载评价列表
const loadReviews = async () => {
  try {
    const res = await getReviewList({
      productId: productId.value,
      pageNum: reviewPage.value,
      pageSize: reviewPageSize
    })
    reviews.value = res.data?.records || res.data?.list || []
    reviewTotal.value = res.data?.total || 0
  } catch { /* ignore */ }
}

// 加载咨询列表
const loadQuestions = async () => {
  try {
    const res = await getQuestionList({
      productId: productId.value,
      pageNum: questionPage.value,
      pageSize: questionPageSize
    })
    const list = res.data?.records || res.data?.list || []
    questions.value = list.map(q => ({ ...q, _replyContent: '', _replyLoading: false }))
    questionTotal.value = res.data?.total || 0
  } catch { /* ignore */ }
}

// 加入购物车
const handleAddToCart = async () => {
  cartLoading.value = true
  try {
    await addToCart({
      productId: product.value.id,
      quantity: buyQuantity.value
    })
    ElMessage.success('已加入购物车')
  } catch {
    ElMessage.error('加入购物车失败')
  } finally {
    cartLoading.value = false
  }
}

// 打开结算对话框
const openCheckout = async () => {
  buyPayPassword.value = ''
  buyPhone.value = userStore.userInfo.phone || ''
  buyAddress.value = ''
  checkoutVisible.value = true
  try {
    const res = await getDefaultAddress()
    if (res.data) {
      buyAddress.value = res.data.address || res.data.detail || ''
      buyPhone.value = res.data.phone || buyPhone.value
    }
  } catch { /* ignore */ }
}

// 确认购买
const confirmBuy = async () => {
  if (!buyAddress.value) { ElMessage.warning('请输入收货地址'); return }
  if (!buyPhone.value) { ElMessage.warning('请输入联系电话'); return }
  if (!buyPayPassword.value) { ElMessage.warning('请输入支付密码'); return }

  buyLoading.value = true
  try {
    const p = product.value
    const orderData = {
      userId: userStore.userInfo.id,
      address: buyAddress.value,
      phone: buyPhone.value,
      remark: '',
      totalAmount: totalAmount.value,
      items: [{
        productId: p.id,
        productName: p.productName,
        price: Number(p.price),
        quantity: buyQuantity.value,
        subtotal: totalAmount.value
      }]
    }
    const orderRes = await addOrder(orderData)
    const orderId = orderRes.data?.id || orderRes.data
    if (orderId) {
      await payOrder({ orderId: String(orderId), payPassword: buyPayPassword.value })
    }
    ElMessage.success('支付成功！')
    checkoutVisible.value = false
    await userStore.getUserInfo()
    router.push('/u/order')
  } catch (e) {
    console.error('购买失败', e)
  } finally {
    buyLoading.value = false
  }
}

// 提交咨询
const submitQuestion = async () => {
  if (!questionContent.value.trim()) return
  questionSubmitting.value = true
  try {
    await addQuestion({
      productId: Number(productId.value),
      content: questionContent.value.trim()
    })
    ElMessage.success('咨询已提交')
    questionContent.value = ''
    questionPage.value = 1
    await loadQuestions()
  } catch {
    ElMessage.error('提交失败')
  } finally {
    questionSubmitting.value = false
  }
}

// 回复咨询
const submitReply = async (q) => {
  if (!q._replyContent?.trim()) return
  q._replyLoading = true
  try {
    await replyQuestion({
      id: q.id,
      reply: q._replyContent.trim()
    })
    ElMessage.success('回复成功')
    await loadQuestions()
  } catch {
    ElMessage.error('回复失败')
  } finally {
    q._replyLoading = false
  }
}

const handleTabChange = (tab) => {
  if (tab === 'review') {
    loadReviews()
    loadReviewStats()
  } else if (tab === 'question') {
    loadQuestions()
  }
}

onMounted(async () => {
  await loadProduct()
  loadReviewStats()
  loadReviews()
  loadQuestions()
})
</script>

<style scoped>
.product-detail-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 24px;
  min-height: 100vh;
  background: #f5f5f5;
}

/* 面包屑 */
.breadcrumb-bar {
  margin-bottom: 16px;
  padding: 12px 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

/* 商品主信息 */
.product-main {
  display: flex;
  gap: 32px;
  background: #fff;
  border-radius: 12px;
  padding: 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 20px;
}

.product-gallery {
  width: 400px;
  min-width: 400px;
  height: 400px;
  border-radius: 8px;
  overflow: hidden;
  background: #fafafa;
  border: 1px solid #f0f0f0;
}

.main-image {
  width: 400px;
  height: 400px;
  display: block;
}

.image-fallback {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  background: linear-gradient(135deg, #f6ffed, #d9f7be);
  color: #b7eb8f;
  font-size: 14px;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 8px;
  line-height: 1.4;
}

.product-subtitle {
  font-size: 14px;
  color: #909399;
  margin-bottom: 16px;
  line-height: 1.6;
}

/* 价格区块 */
.price-block {
  background: linear-gradient(135deg, #fff2f0, #fff7e6);
  border-radius: 8px;
  padding: 16px 20px;
  margin-bottom: 20px;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.price-label {
  font-size: 13px;
  color: #909399;
  margin-right: 12px;
}

.price-symbol {
  font-size: 16px;
  color: #f5222d;
  font-weight: 600;
}

.price-value {
  font-size: 32px;
  font-weight: 700;
  color: #f5222d;
  line-height: 1;
}

.price-unit {
  font-size: 14px;
  color: #909399;
  margin-left: 2px;
}

/* 信息行 */
.info-rows {
  margin-bottom: 20px;
}

.info-row {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}

.info-label {
  width: 60px;
  font-size: 13px;
  color: #909399;
  flex-shrink: 0;
}

.info-value {
  font-size: 14px;
  color: #303133;
}

.stock-ok {
  color: #52c41a;
  font-weight: 500;
}

.stock-out {
  color: #f5222d;
  font-weight: 500;
}

/* 数量选择 */
.quantity-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  padding: 12px 0;
}

.stock-hint {
  font-size: 13px;
  color: #909399;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 16px;
}

.action-buttons .el-button {
  min-width: 160px;
  height: 48px;
  font-size: 16px;
  border-radius: 8px;
}

.buy-btn {
  background: #2d6a4f !important;
  border-color: #2d6a4f !important;
}

.buy-btn:hover {
  background: #40916c !important;
  border-color: #40916c !important;
}

.buy-btn:disabled {
  background: #a0c4b0 !important;
  border-color: #a0c4b0 !important;
}

/* Tab 区域 */
.detail-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 24px 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.detail-tabs :deep(.el-tabs__item.is-active) {
  color: #2d6a4f;
}

.detail-tabs :deep(.el-tabs__active-bar) {
  background-color: #2d6a4f;
}

.tab-content {
  padding: 16px 0;
}

/* 商品描述 */
.desc-section {
  margin-bottom: 24px;
}

.desc-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 2px solid #2d6a4f;
  display: inline-block;
}

.desc-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
}

/* 供应商卡片 */
.supplier-card {
  background: #fafafa;
  border-radius: 8px;
  padding: 20px;
}

.supplier-card h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.supplier-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.supplier-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.supplier-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.supplier-tag {
  font-size: 12px;
  color: #52c41a;
  background: #f6ffed;
  padding: 2px 8px;
  border-radius: 4px;
  display: inline-block;
  width: fit-content;
  border: 1px solid #b7eb8f;
}

/* 评价统计 */
.review-stats-bar {
  display: flex;
  gap: 32px;
  padding: 20px 24px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 24px;
}

.stats-left {
  display: flex;
  align-items: center;
  gap: 20px;
  min-width: 240px;
}

.stats-score {
  text-align: center;
}

.score-num {
  font-size: 40px;
  font-weight: 700;
  color: #fadb14;
  display: block;
  line-height: 1;
}

.score-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  display: block;
}

.stats-stars {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stats-count {
  font-size: 13px;
  color: #909399;
}

.stats-right {
  flex: 1;
  display: flex;
  gap: 24px;
  align-items: center;
}

.stats-good {
  text-align: center;
  min-width: 80px;
}

.good-rate {
  font-size: 28px;
  font-weight: 700;
  color: #52c41a;
  display: block;
}

.good-label {
  font-size: 12px;
  color: #909399;
  display: block;
}

.rating-bars {
  flex: 1;
}

.rating-bar-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.bar-label {
  font-size: 12px;
  color: #909399;
  width: 30px;
  text-align: right;
}

.bar-track {
  flex: 1;
  height: 8px;
  background: #e8e8e8;
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #fadb14, #ffc53d);
  border-radius: 4px;
  transition: width 0.3s;
}

.bar-count {
  font-size: 12px;
  color: #909399;
  width: 24px;
}

/* 评价列表 */
.review-list {
  margin-bottom: 16px;
}

.review-item {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.review-item:last-child {
  border-bottom: none;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.review-user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.review-username {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.review-time {
  font-size: 12px;
  color: #c0c4cc;
}

.review-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 8px;
}

.review-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.review-thumb {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  cursor: pointer;
  border: 1px solid #f0f0f0;
}

/* 咨询区域 */
.ask-box {
  margin-bottom: 24px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
}

.ask-btn {
  margin-top: 10px;
  background: #2d6a4f !important;
  border-color: #2d6a4f !important;
}

.ask-btn:hover {
  background: #40916c !important;
  border-color: #40916c !important;
}

.login-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 24px;
  color: #909399;
  font-size: 14px;
}

/* 问答列表 */
.qa-list {
  margin-bottom: 16px;
}

.qa-item {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.qa-item:last-child {
  border-bottom: none;
}

.qa-question,
.qa-answer {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
}

.qa-answer {
  margin-left: 36px;
  margin-top: 8px;
}

.qa-tag {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
  margin-top: 2px;
}

.qa-tag-q {
  background: #e6f7ff;
  color: #1890ff;
}

.qa-tag-a {
  background: #f6ffed;
  color: #52c41a;
}

.qa-body {
  flex: 1;
  min-width: 0;
}

.qa-text {
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
  margin-bottom: 4px;
}

.qa-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #c0c4cc;
}

.qa-reply-box {
  margin-left: 36px;
  margin-top: 8px;
  padding: 12px;
  background: #fafafa;
  border-radius: 6px;
}

.qa-reply-box .el-button {
  margin-top: 8px;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 16px;
}

/* ========== 结算对话框 ========== */
.checkout-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  font-weight: 600;
  color: #303133;
}

.checkout-body {
  padding: 0 4px;
}

.checkout-product {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.checkout-img-placeholder {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  background: linear-gradient(135deg, #f6ffed, #d9f7be);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.checkout-product-detail {
  flex: 1;
  min-width: 0;
}

.checkout-product-detail h4 {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.checkout-product-desc {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.checkout-product-price {
  color: #f56c6c;
}

.checkout-unit-price {
  font-size: 18px;
  font-weight: 700;
}

.checkout-unit {
  font-size: 12px;
  color: #909399;
}

.checkout-quantity {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.checkout-quantity-label {
  font-size: 12px;
  color: #909399;
}

.checkout-section {
  margin-bottom: 20px;
}

.checkout-section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.checkout-form-row {
  margin-bottom: 10px;
}

.checkout-form-item label {
  display: block;
  font-size: 13px;
  color: #606266;
  margin-bottom: 4px;
}

.checkout-pay-method {
  margin-bottom: 8px;
}

.pay-method-option {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.pay-method-option.active {
  border-color: #52c41a;
  background: #f6ffed;
}

.pay-method-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.pay-method-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.pay-method-balance {
  font-size: 12px;
  color: #909399;
}

.checkout-insufficient {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  background: #fef0f0;
  border-radius: 6px;
  font-size: 13px;
  color: #f56c6c;
  margin-top: 8px;
}

.checkout-summary {
  background: #fafafa;
  border-radius: 8px;
  padding: 16px;
}

.checkout-summary-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #909399;
  padding: 4px 0;
}

.free-shipping {
  color: #52c41a;
}

.checkout-summary-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #dcdfe6;
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.checkout-total-value {
  font-size: 24px;
  font-weight: 700;
  color: #f56c6c;
}

.checkout-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.checkout-footer-left {
  font-size: 14px;
  color: #606266;
}

.checkout-footer-price {
  font-size: 22px;
  font-weight: 700;
  color: #f56c6c;
}

.checkout-footer-right {
  display: flex;
  gap: 10px;
}
</style>
