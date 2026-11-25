<template>
  <div class="user-dashboard">
    <!-- 欢迎横幅 + 个人概览 -->
    <div class="welcome-section">
      <div class="welcome-banner">
        <div class="welcome-text">
          <h2>你好，{{ userStore.userInfo.realName || userStore.userInfo.username || '用户' }}</h2>
          <p>新鲜水果蔬菜，产地直供，品质保障</p>
        </div>
        <div class="quick-stats">
          <div class="stat-item" @click="$router.push('/u/order')">
            <div class="stat-num">{{ orderStats.pending }}</div>
            <div class="stat-label">待支付</div>
          </div>
          <div class="stat-item" @click="$router.push('/u/order')">
            <div class="stat-num">{{ orderStats.paid }}</div>
            <div class="stat-label">待发货</div>
          </div>
          <div class="stat-item" @click="$router.push('/u/order')">
            <div class="stat-num">{{ orderStats.shipping }}</div>
            <div class="stat-label">运输中</div>
          </div>
          <div class="stat-item" @click="$router.push('/u/order')">
            <div class="stat-num">{{ orderStats.completed }}</div>
            <div class="stat-label">已完成</div>
          </div>
        </div>
      </div>
      <div class="wallet-card" @click="$router.push('/u/profile?tab=wallet')">
        <div class="wallet-icon">
          <el-icon :size="32"><Wallet /></el-icon>
        </div>
        <div class="wallet-info">
          <span class="wallet-label">账户余额</span>
          <span class="wallet-amount">¥{{ formatBalance }}</span>
        </div>
        <el-button type="primary" size="small" round @click.stop="$router.push('/u/profile?tab=wallet')">充值</el-button>
      </div>
    </div>

    <!-- 商品浏览区 -->
    <div class="products-section">
      <div class="section-header">
        <h3>热门商品</h3>
        <span class="section-hint">点击商品查看详情</span>
      </div>
      <!-- 分类筛选 -->
      <div class="category-tabs">
        <el-radio-group v-model="selectedCategory" size="default" @change="filterProducts">
          <el-radio-button :value="0">全部</el-radio-button>
          <el-radio-button v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.categoryName }}</el-radio-button>
        </el-radio-group>
      </div>
      <!-- 商品网格 -->
      <div class="product-grid" v-loading="productLoading">
        <div
          v-for="product in displayProducts"
          :key="product.id"
          class="product-card"
          @click="$router.push(`/u/product/${product.id}`)"
          style="cursor: pointer"
        >
          <div class="product-img">
            <el-image
              v-if="product.image"
              :src="getImageUrl(product.image)"
              fit="cover"
              style="width: 100%; height: 180px"
            />
            <div v-else class="img-placeholder">
              <el-icon :size="40" color="#d9d9d9"><Grape /></el-icon>
            </div>
          </div>
          <div class="product-body">
            <h4 class="product-name">{{ product.productName }}</h4>
            <p class="product-desc">{{ product.description || '新鲜直供，品质保证' }}</p>
            <div class="product-footer">
              <div class="product-price">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ product.price }}</span>
                <span class="price-unit">/{{ product.unit }}</span>
              </div>
              <div class="product-actions" @click.stop>
                <el-button size="small" round :disabled="product.stockQuantity <= 0" @click="handleAddToCart(product)">
                  <el-icon><ShoppingCart /></el-icon>
                </el-button>
                <el-button type="primary" size="small" round :disabled="product.stockQuantity <= 0" @click="quickBuy(product)">
                  {{ product.stockQuantity > 0 ? '购买' : '缺货' }}
                </el-button>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-if="!productLoading && displayProducts.length === 0" description="暂无商品" />
      </div>
    </div>

    <!-- 购买结算对话框 -->
    <el-dialog v-model="buyDialogVisible" width="560px" destroy-on-close :show-close="!buyLoading" class="checkout-dialog">
      <template #header>
        <div class="checkout-header">
          <el-icon :size="20" color="#52c41a"><ShoppingCart /></el-icon>
          <span>确认订单</span>
        </div>
      </template>
      <div class="checkout-body" v-if="buyProduct">
        <!-- 商品信息卡 -->
        <div class="checkout-product">
          <div class="checkout-product-img">
            <el-image v-if="buyProduct.image" :src="getImageUrl(buyProduct.image)" fit="cover" style="width: 80px; height: 80px; border-radius: 6px" />
            <div v-else class="checkout-img-placeholder">
              <el-icon :size="28" color="#b7eb8f"><Grape /></el-icon>
            </div>
          </div>
          <div class="checkout-product-detail">
            <h4>{{ buyProduct.productName }}</h4>
            <p class="checkout-product-desc">{{ buyProduct.description || '新鲜直供，品质保证' }}</p>
            <div class="checkout-product-price">
              <span class="checkout-unit-price">¥{{ buyProduct.price }}</span>
              <span class="checkout-unit">/{{ buyProduct.unit }}</span>
            </div>
          </div>
          <div class="checkout-quantity">
            <span class="checkout-quantity-label">数量</span>
            <el-input-number v-model="buyQuantity" :min="1" :max="buyProduct.stockQuantity || 999" size="default" controls-position="right" />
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
              <el-input v-model="buyAddress" placeholder="请输入详细收货地址" :prefix-icon="mapIcon" />
            </div>
          </div>
          <div class="checkout-form-row">
            <div class="checkout-form-item">
              <label>联系电话</label>
              <el-input v-model="buyPhone" placeholder="请输入联系电话" :prefix-icon="phoneIcon" />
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
          <div v-if="Number(userStore.userInfo.balance) < buyProduct.price * buyQuantity" class="checkout-insufficient">
            <el-icon color="#f56c6c"><WarningFilled /></el-icon>
            <span>余额不足，还需 ¥{{ (buyProduct.price * buyQuantity - Number(userStore.userInfo.balance || 0)).toFixed(2) }}</span>
            <el-button type="primary" size="small" link @click="$router.push('/u/profile?tab=wallet'); buyDialogVisible = false">去充值</el-button>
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
            <span>¥{{ buyProduct.price }} × {{ buyQuantity }}</span>
          </div>
          <div class="checkout-summary-row">
            <span>运费</span>
            <span class="free-shipping">免运费</span>
          </div>
          <div class="checkout-summary-total">
            <span>实付金额</span>
            <span class="checkout-total-value">¥{{ (buyProduct.price * buyQuantity).toFixed(2) }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="checkout-footer">
          <div class="checkout-footer-left">
            合计：<span class="checkout-footer-price">¥{{ buyProduct ? (buyProduct.price * buyQuantity).toFixed(2) : '0.00' }}</span>
          </div>
          <div class="checkout-footer-right">
            <el-button size="large" @click="buyDialogVisible = false">取消</el-button>
            <el-button
              size="large"
              type="danger"
              :loading="buyLoading"
              :disabled="!buyPayPassword || !buyAddress || !buyPhone || Number(userStore.userInfo.balance) < (buyProduct ? buyProduct.price * buyQuantity : Infinity)"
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
import { ref, computed, onMounted, shallowRef } from 'vue'
import { useUserStore } from '../../stores/user'
import { getProductList } from '../../api/product'
import { getAllCategories } from '../../api/category'
import { addOrder, payOrder } from '../../api/order'
import { addToCart } from '../../api/cart'
import { ElMessage } from 'element-plus'
import { MapLocation, Phone as PhoneIcon } from '@element-plus/icons-vue'

const mapIcon = shallowRef(MapLocation)
const phoneIcon = shallowRef(PhoneIcon)

const userStore = useUserStore()

const formatBalance = computed(() => {
  const b = userStore.userInfo.balance
  if (b === null || b === undefined) return '0.00'
  return Number(b).toFixed(2)
})

// 订单统计
const orderStats = ref({ pending: 0, paid: 0, shipping: 0, completed: 0 })

// 商品相关
const categories = ref([])
const allProducts = ref([])
const selectedCategory = ref(0)
const productLoading = ref(false)

const displayProducts = computed(() => {
  if (selectedCategory.value === 0) return allProducts.value
  return allProducts.value.filter(p => p.categoryId === selectedCategory.value)
})

// 快速购买
const buyDialogVisible = ref(false)
const buyProduct = ref(null)
const buyQuantity = ref(1)
const buyAddress = ref('')
const buyPhone = ref('')
const buyPayPassword = ref('')
const buyLoading = ref(false)

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `/api/file/preview?path=${path}`
}

const loadCategories = async () => {
  try {
    const res = await getAllCategories()
    categories.value = res.data || []
  } catch { /* ignore */ }
}

const loadProducts = async () => {
  productLoading.value = true
  try {
    const res = await getProductList({ pageNum: 1, pageSize: 100, status: 1 })
    allProducts.value = res.data.records || res.data.list || []
  } catch { /* ignore */ }
  finally { productLoading.value = false }
}

const loadOrderStats = async () => {
  try {
    const { getOrderList } = await import('../../api/order')
    const [r0, r1, r2, r3] = await Promise.all([
      getOrderList({ pageNum: 1, pageSize: 1, userId: userStore.userInfo.id, status: 0 }),
      getOrderList({ pageNum: 1, pageSize: 1, userId: userStore.userInfo.id, status: 1 }),
      getOrderList({ pageNum: 1, pageSize: 1, userId: userStore.userInfo.id, status: 2 }),
      getOrderList({ pageNum: 1, pageSize: 1, userId: userStore.userInfo.id, status: 3 })
    ])
    orderStats.value = {
      pending: r0.data?.total || 0,
      paid: r1.data?.total || 0,
      shipping: r2.data?.total || 0,
      completed: r3.data?.total || 0
    }
  } catch { /* ignore */ }
}

const filterProducts = () => { /* computed handles this */ }

const handleAddToCart = async (product) => {
  try {
    await addToCart({ productId: product.id, quantity: 1 })
    ElMessage.success('已加入购物车')
  } catch (e) {
    console.error('加入购物车失败', e)
  }
}

const quickBuy = (product) => {
  buyProduct.value = product
  buyQuantity.value = 1
  buyAddress.value = ''
  buyPhone.value = userStore.userInfo.phone || ''
  buyPayPassword.value = ''
  buyDialogVisible.value = true
}

const confirmBuy = async () => {
  if (!buyAddress.value) { ElMessage.warning('请输入收货地址'); return }
  if (!buyPhone.value) { ElMessage.warning('请输入联系电话'); return }
  if (!buyPayPassword.value) { ElMessage.warning('请输入支付密码'); return }

  buyLoading.value = true
  try {
    const p = buyProduct.value
    const orderData = {
      userId: userStore.userInfo.id,
      address: buyAddress.value,
      phone: buyPhone.value,
      remark: '',
      totalAmount: Number((p.price * buyQuantity.value).toFixed(2)),
      items: [{
        productId: p.id,
        productName: p.productName,
        price: Number(p.price),
        quantity: buyQuantity.value,
        subtotal: Number((p.price * buyQuantity.value).toFixed(2))
      }]
    }
    const orderRes = await addOrder(orderData)
    const orderId = orderRes.data?.id || orderRes.data
    if (orderId) {
      await payOrder({ orderId: String(orderId), payPassword: buyPayPassword.value })
    }
    ElMessage.success('支付成功！')
    buyDialogVisible.value = false
    await userStore.getUserInfo()
    loadProducts()
    loadOrderStats()
  } catch (e) {
    console.error('购买失败', e)
  } finally {
    buyLoading.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadProducts()
  loadOrderStats()
  userStore.getUserInfo()
})
</script>

<style scoped>
.user-dashboard {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px 24px;
}

/* 欢迎区域 */
.welcome-section {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.welcome-banner {
  flex: 1;
  background: linear-gradient(135deg, #52c41a, #389e0d);
  border-radius: 12px;
  padding: 28px 32px;
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-text h2 {
  font-size: 22px;
  margin-bottom: 6px;
}

.welcome-text p {
  font-size: 14px;
  opacity: 0.85;
}

.quick-stats {
  display: flex;
  gap: 24px;
}

.stat-item {
  text-align: center;
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 8px;
  transition: background 0.3s;
}

.stat-item:hover {
  background: rgba(255, 255, 255, 0.15);
}

.stat-num {
  font-size: 24px;
  font-weight: 700;
}

.stat-label {
  font-size: 12px;
  opacity: 0.85;
  margin-top: 2px;
}

.wallet-card {
  width: 220px;
  background: #fff;
  border-radius: 12px;
  padding: 24px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s;
}

.wallet-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.wallet-icon {
  color: #52c41a;
}

.wallet-label {
  font-size: 12px;
  color: #909399;
}

.wallet-amount {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
}

/* 商品区域 */
.products-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header h3 {
  font-size: 18px;
  font-weight: 600;
}

.section-hint {
  font-size: 13px;
  color: #909399;
}

.category-tabs {
  margin-bottom: 20px;
  overflow-x: auto;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px;
  min-height: 200px;
}

.product-card {
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
}

.product-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.product-img {
  height: 180px;
  background: #fafafa;
  overflow: hidden;
}

.img-placeholder {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f6ffed, #d9f7be);
}

.product-body {
  padding: 12px 14px;
}

.product-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 12px;
  color: #909399;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-actions {
  display: flex;
  gap: 6px;
}

.product-price {
  color: #f56c6c;
}

.price-symbol {
  font-size: 12px;
}

.price-value {
  font-size: 20px;
  font-weight: 700;
}

.price-unit {
  font-size: 12px;
  color: #909399;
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

/* 商品信息 */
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

/* 区块 */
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

/* 支付方式 */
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

/* 订单汇总 */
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

/* 底栏 */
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
