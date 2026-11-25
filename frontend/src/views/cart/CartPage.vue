<template>
  <div class="cart-page">
    <!-- 页头 -->
    <div class="cart-header">
      <div class="cart-header-left">
        <el-icon :size="28" color="#2d6a4f"><ShoppingCart /></el-icon>
        <h2>我的购物车</h2>
        <span class="cart-count" v-if="cartList.length">共 {{ cartList.length }} 件商品</span>
      </div>
      <el-button link type="primary" @click="$router.push('/u/dashboard')">
        <el-icon><ArrowLeft /></el-icon> 继续购物
      </el-button>
    </div>

    <!-- 加载状态 -->
    <div v-loading="loading" class="cart-body">
      <!-- 空状态 -->
      <div v-if="!loading && cartList.length === 0" class="cart-empty">
        <div class="empty-icon">
          <el-icon :size="80" color="#d9d9d9"><ShoppingCart /></el-icon>
        </div>
        <p class="empty-text">购物车是空的</p>
        <p class="empty-sub">快去挑选心仪的商品吧</p>
        <el-button type="primary" round size="large" @click="$router.push('/u/dashboard')">去逛逛</el-button>
      </div>

      <!-- 购物车列表 -->
      <div v-else-if="cartList.length > 0" class="cart-content">
        <!-- 表头 -->
        <div class="cart-table-header">
          <div class="col-check">
            <el-checkbox v-model="isAllChecked" @change="handleCheckAll" />
          </div>
          <div class="col-product">商品信息</div>
          <div class="col-price">单价</div>
          <div class="col-quantity">数量</div>
          <div class="col-subtotal">小计</div>
          <div class="col-action">操作</div>
        </div>

        <!-- 商品行 -->
        <div
          v-for="item in cartList"
          :key="item.id"
          class="cart-item"
          :class="{ 'cart-item-disabled': !isItemAvailable(item) }"
        >
          <div class="col-check">
            <el-checkbox
              v-model="item.checked"
              :disabled="!isItemAvailable(item)"
              @change="(val) => handleCheckItem(item, val)"
            />
          </div>
          <div class="col-product">
            <div class="product-img">
              <el-image
                v-if="item.image"
                :src="getImageUrl(item.image)"
                fit="cover"
                style="width: 80px; height: 80px; border-radius: 8px"
              />
              <div v-else class="img-placeholder">
                <el-icon :size="32" color="#b7eb8f"><Grape /></el-icon>
              </div>
            </div>
            <div class="product-info">
              <h4 class="product-name">{{ item.productName }}</h4>
              <span class="product-unit" v-if="item.unit">单位：{{ item.unit }}</span>
              <div class="product-status" v-if="!isItemAvailable(item)">
                <el-tag type="danger" size="small" v-if="item.productStatus !== 1">已下架</el-tag>
                <el-tag type="warning" size="small" v-else-if="item.stockQuantity < item.quantity">库存不足（剩余 {{ item.stockQuantity }}）</el-tag>
              </div>
            </div>
          </div>
          <div class="col-price">
            <span class="price-text">¥{{ formatMoney(item.price) }}</span>
          </div>
          <div class="col-quantity">
            <el-input-number
              v-model="item.quantity"
              :min="1"
              :max="item.stockQuantity || 999"
              :disabled="!isItemAvailable(item)"
              size="default"
              controls-position="right"
              @change="(val) => handleQuantityChange(item, val)"
            />
          </div>
          <div class="col-subtotal">
            <span class="subtotal-text">¥{{ formatMoney(item.price * item.quantity) }}</span>
          </div>
          <div class="col-action">
            <el-button type="danger" link @click="handleDelete(item)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部结算栏 -->
    <div v-if="cartList.length > 0" class="cart-footer">
      <div class="footer-left">
        <el-checkbox v-model="isAllChecked" @change="handleCheckAll">全选</el-checkbox>
        <span class="selected-info">已选 <b>{{ checkedCount }}</b> 件</span>
        <el-button type="danger" link :disabled="checkedCount === 0" @click="handleDeleteChecked">
          <el-icon><Delete /></el-icon> 删除已选
        </el-button>
      </div>
      <div class="footer-right">
        <div class="total-section">
          <span class="total-label">合计：</span>
          <span class="total-price">¥{{ formatMoney(totalAmount) }}</span>
        </div>
        <el-button
          type="danger"
          size="large"
          round
          :disabled="checkedCount === 0"
          @click="openCheckout"
        >
          结算({{ checkedCount }})
        </el-button>
      </div>
    </div>

    <!-- 结算对话框 -->
    <el-dialog
      v-model="checkoutVisible"
      width="640px"
      destroy-on-close
      :show-close="!checkoutLoading"
      :close-on-click-modal="!checkoutLoading"
      class="checkout-dialog"
    >
      <template #header>
        <div class="checkout-header">
          <el-icon :size="20" color="#2d6a4f"><ShoppingCart /></el-icon>
          <span>确认订单</span>
        </div>
      </template>

      <div class="checkout-body">
        <!-- 已选商品摘要 -->
        <div class="checkout-section">
          <div class="checkout-section-title">
            <el-icon><Goods /></el-icon> 商品清单（{{ checkedItems.length }} 件）
          </div>
          <div class="checkout-items">
            <div v-for="item in checkedItems" :key="item.id" class="checkout-item">
              <div class="checkout-item-img">
                <el-image
                  v-if="item.image"
                  :src="getImageUrl(item.image)"
                  fit="cover"
                  style="width: 56px; height: 56px; border-radius: 6px"
                />
                <div v-else class="checkout-img-placeholder">
                  <el-icon :size="20" color="#b7eb8f"><Grape /></el-icon>
                </div>
              </div>
              <div class="checkout-item-info">
                <span class="checkout-item-name">{{ item.productName }}</span>
                <span class="checkout-item-spec">¥{{ formatMoney(item.price) }} × {{ item.quantity }}</span>
              </div>
              <div class="checkout-item-subtotal">¥{{ formatMoney(item.price * item.quantity) }}</div>
            </div>
          </div>
        </div>

        <!-- 收货地址 -->
        <div class="checkout-section">
          <div class="checkout-section-title">
            <el-icon><Location /></el-icon> 收货信息
          </div>
          <div class="checkout-address-area">
            <div v-if="selectedAddress" class="selected-address-card" @click="addressDialogVisible = true">
              <div class="selected-address-info">
                <div class="selected-address-top">
                  <span class="selected-contact">{{ selectedAddress.contactName }}</span>
                  <span class="selected-phone">{{ selectedAddress.phone }}</span>
                </div>
                <div class="selected-address-text">{{ selectedAddress.fullAddress || selectedAddress.address }}</div>
              </div>
              <el-button type="primary" link>更换地址</el-button>
            </div>
            <div v-else class="no-address-card" @click="addressDialogVisible = true">
              <el-icon :size="20" color="#909399"><Location /></el-icon>
              <span>点击选择收货地址</span>
            </div>
          </div>
          <div class="checkout-address-fallback" style="margin-top: 10px">
            <div class="checkout-form-row">
              <div class="checkout-form-item">
                <label>收货地址</label>
                <el-input v-model="checkoutAddress" placeholder="请输入详细收货地址" />
              </div>
            </div>
            <div class="checkout-form-row">
              <div class="checkout-form-item">
                <label>联系电话</label>
                <el-input v-model="checkoutPhone" placeholder="请输入联系电话" />
              </div>
            </div>
          </div>
        </div>

        <AddressSelector v-model="addressDialogVisible" @select="onAddressSelected" />

        <!-- 支付信息 -->
        <div class="checkout-section">
          <div class="checkout-section-title">
            <el-icon><Wallet /></el-icon> 支付方式
          </div>
          <div class="pay-method-option active">
            <el-icon :size="20" color="#2d6a4f"><Wallet /></el-icon>
            <div class="pay-method-info">
              <span class="pay-method-name">余额支付</span>
              <span class="pay-method-balance">可用 ¥{{ formatBalance }}</span>
            </div>
            <el-icon color="#52c41a"><CircleCheckFilled /></el-icon>
          </div>
          <div v-if="Number(userStore.userInfo.balance) < totalAmount" class="checkout-insufficient">
            <el-icon color="#f56c6c"><WarningFilled /></el-icon>
            <span>余额不足，还需 ¥{{ formatMoney(totalAmount - Number(userStore.userInfo.balance || 0)) }}</span>
            <el-button type="primary" size="small" link @click="$router.push('/u/profile?tab=wallet'); checkoutVisible = false">去充值</el-button>
          </div>
          <div class="checkout-form-row" style="margin-top: 12px">
            <div class="checkout-form-item">
              <label>支付密码</label>
              <el-input
                v-model="checkoutPayPassword"
                type="password"
                placeholder="请输入6位支付密码"
                show-password
                @keyup.enter="handleCheckout"
              />
            </div>
          </div>
        </div>

        <!-- 订单汇总 -->
        <div class="checkout-summary">
          <div class="checkout-summary-row">
            <span>商品金额</span>
            <span>{{ checkedItems.length }} 件商品</span>
          </div>
          <div class="checkout-summary-row">
            <span>运费</span>
            <span class="free-shipping">免运费</span>
          </div>
          <div class="checkout-summary-total">
            <span>实付金额</span>
            <span class="checkout-total-value">¥{{ formatMoney(totalAmount) }}</span>
          </div>
        </div>
      </div>

      <template #footer>
        <div class="checkout-footer">
          <div class="checkout-footer-left">
            合计：<span class="checkout-footer-price">¥{{ formatMoney(totalAmount) }}</span>
          </div>
          <div class="checkout-footer-right">
            <el-button size="large" @click="checkoutVisible = false" :disabled="checkoutLoading">取消</el-button>
            <el-button
              size="large"
              type="danger"
              :loading="checkoutLoading"
              :disabled="!canSubmitOrder"
              @click="handleCheckout"
            >
              <el-icon v-if="!checkoutLoading"><Lock /></el-icon>
              提交订单
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getCartList, updateCartQuantity, updateCartChecked, updateCartCheckedAll, deleteCartItem, deleteCartChecked } from '../../api/cart'
import { addOrder, payOrder } from '../../api/order'
import { getDefaultAddress, getAddressList } from '../../api/address'
import { useUserStore } from '../../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import AddressSelector from '../../components/AddressSelector.vue'

const userStore = useUserStore()

const loading = ref(false)
const cartList = ref([])

const formatBalance = computed(() => {
  const b = userStore.userInfo.balance
  if (b === null || b === undefined) return '0.00'
  return Number(b).toFixed(2)
})

const formatMoney = (val) => {
  if (val === null || val === undefined || val === '') return '0.00'
  const n = Number(val)
  if (Number.isNaN(n)) return String(val)
  return n.toFixed(2)
}

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `/api/file/preview?path=${path}`
}

const isItemAvailable = (item) => {
  return item.productStatus === 1 && (item.stockQuantity == null || item.stockQuantity >= item.quantity)
}

// 选中相关
const checkedItems = computed(() => cartList.value.filter(i => i.checked && isItemAvailable(i)))
const checkedCount = computed(() => checkedItems.value.length)
const totalAmount = computed(() => checkedItems.value.reduce((sum, i) => sum + Number(i.price) * i.quantity, 0))

const availableItems = computed(() => cartList.value.filter(i => isItemAvailable(i)))
const isAllChecked = computed({
  get: () => availableItems.value.length > 0 && availableItems.value.every(i => i.checked),
  set: () => {}
})

// 加载购物车
const loadCart = async () => {
  loading.value = true
  try {
    const res = await getCartList()
    const list = res.data || []
    cartList.value = list.map(item => ({
      ...item,
      checked: item.checked === 1 || item.checked === true,
      quantity: item.quantity || 1
    }))
  } catch (e) {
    console.error('加载购物车失败', e)
    ElMessage.error('加载购物车失败')
  } finally {
    loading.value = false
  }
}

// 全选/取消全选
const handleCheckAll = async (val) => {
  try {
    await updateCartCheckedAll({ checked: val ? 1 : 0 })
    cartList.value.forEach(item => {
      if (isItemAvailable(item)) {
        item.checked = val
      }
    })
  } catch (e) {
    console.error('全选操作失败', e)
    loadCart()
  }
}

// 单选
const handleCheckItem = async (item, val) => {
  try {
    await updateCartChecked({ id: item.id, checked: val ? 1 : 0 })
  } catch (e) {
    console.error('选中操作失败', e)
    item.checked = !val
  }
}

// 修改数量
let quantityTimer = null
const handleQuantityChange = (item, val) => {
  if (val == null || val < 1) return
  clearTimeout(quantityTimer)
  quantityTimer = setTimeout(async () => {
    try {
      await updateCartQuantity({ id: item.id, quantity: val })
    } catch (e) {
      console.error('更新数量失败', e)
      loadCart()
    }
  }, 300)
}

// 删除单个
const handleDelete = (item) => {
  ElMessageBox.confirm(`确定要删除「${item.productName}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCartItem(item.id)
      cartList.value = cartList.value.filter(i => i.id !== item.id)
      ElMessage.success('已删除')
    } catch (e) {
      console.error('删除失败', e)
    }
  }).catch(() => {})
}

// 删除已选
const handleDeleteChecked = () => {
  if (checkedCount.value === 0) return
  ElMessageBox.confirm(`确定要删除已选的 ${checkedCount.value} 件商品吗？`, '批量删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCartChecked()
      cartList.value = cartList.value.filter(i => !i.checked)
      ElMessage.success('已删除')
    } catch (e) {
      console.error('批量删除失败', e)
      loadCart()
    }
  }).catch(() => {})
}

// 结算
const checkoutVisible = ref(false)
const checkoutLoading = ref(false)
const checkoutPayPassword = ref('')
const checkoutAddress = ref('')
const checkoutPhone = ref('')
const selectedAddress = ref(null)
const addressDialogVisible = ref(false)

const onAddressSelected = (addr) => {
  selectedAddress.value = addr
  checkoutAddress.value = addr.fullAddress || addr.address || ''
  checkoutPhone.value = addr.phone || checkoutPhone.value
  addressDialogVisible.value = false
}

const canSubmitOrder = computed(() => {
  const hasPassword = !!checkoutPayPassword.value
  const hasAddress = !!checkoutAddress.value && !!checkoutPhone.value
  const hasFunds = Number(userStore.userInfo.balance || 0) >= totalAmount.value
  return hasPassword && hasAddress && hasFunds && checkedCount.value > 0
})

const openCheckout = async () => {
  if (checkedCount.value === 0) {
    ElMessage.warning('请先选择要结算的商品')
    return
  }
  checkoutPayPassword.value = ''
  checkoutAddress.value = ''
  checkoutPhone.value = userStore.userInfo.phone || ''
  selectedAddress.value = null
  checkoutVisible.value = true

  await userStore.getUserInfo()

  try {
    const res = await getDefaultAddress()
    if (res.data) {
      const addr = res.data
      const fullAddress = [addr.province, addr.city, addr.district, addr.detailAddress].filter(Boolean).join('')
      selectedAddress.value = { ...addr, fullAddress }
      checkoutAddress.value = fullAddress || addr.address || ''
      checkoutPhone.value = addr.phone || checkoutPhone.value
    }
  } catch { /* no default address */ }
}

const handleCheckout = async () => {
  if (!canSubmitOrder.value) return

  let address = checkoutAddress.value
  let phone = checkoutPhone.value

  if (!address) { ElMessage.warning('请填写收货地址'); return }
  if (!phone) { ElMessage.warning('请填写联系电话'); return }
  if (!checkoutPayPassword.value) { ElMessage.warning('请输入支付密码'); return }

  checkoutLoading.value = true
  try {
    const items = checkedItems.value.map(item => ({
      productId: item.productId,
      productName: item.productName,
      price: Number(item.price),
      quantity: item.quantity,
      subtotal: Number((item.price * item.quantity).toFixed(2))
    }))

    const orderData = {
      userId: userStore.userInfo.id,
      address,
      phone,
      remark: '',
      totalAmount: Number(totalAmount.value.toFixed(2)),
      items
    }

    const orderRes = await addOrder(orderData)
    const orderId = orderRes.data?.id || orderRes.data

    if (orderId) {
      await payOrder({ orderId: String(orderId), payPassword: checkoutPayPassword.value })
    }

    ElMessage.success('下单成功，支付完成！')
    checkoutVisible.value = false

    const checkedIds = new Set(checkedItems.value.map(i => i.id))
    cartList.value = cartList.value.filter(i => !checkedIds.has(i.id))

    await userStore.getUserInfo()
  } catch (e) {
    console.error('结算失败', e)
  } finally {
    checkoutLoading.value = false
  }
}

onMounted(() => {
  loadCart()
  userStore.getUserInfo()
})
</script>

<style scoped>
.cart-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 24px 100px;
  min-height: 80vh;
}

/* 页头 */
.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #2d6a4f;
}

.cart-header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.cart-header-left h2 {
  font-size: 22px;
  font-weight: 700;
  color: #2d6a4f;
  margin: 0;
}

.cart-count {
  font-size: 14px;
  color: #909399;
  margin-left: 4px;
}

/* 购物车主体 */
.cart-body {
  min-height: 400px;
}

/* 空状态 */
.cart-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
}

.empty-icon {
  margin-bottom: 20px;
  opacity: 0.6;
}

.empty-text {
  font-size: 18px;
  color: #606266;
  font-weight: 500;
  margin-bottom: 8px;
}

.empty-sub {
  font-size: 14px;
  color: #909399;
  margin-bottom: 24px;
}

/* 购物车表格 */
.cart-content {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.cart-table-header {
  display: flex;
  align-items: center;
  padding: 14px 20px;
  background: #f8faf8;
  border-bottom: 1px solid #e8f0e8;
  font-size: 13px;
  color: #909399;
  font-weight: 500;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.2s;
}

.cart-item:hover {
  background: #fafffe;
}

.cart-item:last-child {
  border-bottom: none;
}

.cart-item-disabled {
  background: #fafafa;
  opacity: 0.7;
}

.cart-item-disabled:hover {
  background: #fafafa;
}

.col-check {
  width: 50px;
  flex-shrink: 0;
}

.col-product {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 14px;
}

.col-price {
  width: 110px;
  flex-shrink: 0;
  text-align: center;
}

.col-quantity {
  width: 140px;
  flex-shrink: 0;
  text-align: center;
}

.col-subtotal {
  width: 120px;
  flex-shrink: 0;
  text-align: center;
}

.col-action {
  width: 80px;
  flex-shrink: 0;
  text-align: center;
}

/* 商品图片 */
.product-img {
  width: 80px;
  height: 80px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
}

.img-placeholder {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  background: linear-gradient(135deg, #f6ffed, #d9f7be);
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-unit {
  font-size: 12px;
  color: #909399;
}

.product-status {
  margin-top: 6px;
}

.price-text {
  font-size: 14px;
  color: #606266;
}

.subtotal-text {
  font-size: 16px;
  font-weight: 700;
  color: #f56c6c;
}

/* 底部结算栏 */
.cart-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: #fff;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.08);
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.selected-info {
  font-size: 14px;
  color: #606266;
}

.selected-info b {
  color: #2d6a4f;
  font-size: 16px;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.total-label {
  font-size: 14px;
  color: #606266;
}

.total-price {
  font-size: 26px;
  font-weight: 700;
  color: #f56c6c;
}

/* 结算对话框 */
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

/* 商品清单 */
.checkout-items {
  max-height: 200px;
  overflow-y: auto;
}

.checkout-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  border-radius: 6px;
  margin-bottom: 4px;
}

.checkout-item:hover {
  background: #fafafa;
}

.checkout-item-img {
  flex-shrink: 0;
}

.checkout-img-placeholder {
  width: 56px;
  height: 56px;
  border-radius: 6px;
  background: linear-gradient(135deg, #f6ffed, #d9f7be);
  display: flex;
  align-items: center;
  justify-content: center;
}

.checkout-item-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.checkout-item-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.checkout-item-spec {
  font-size: 12px;
  color: #909399;
}

.checkout-item-subtotal {
  font-size: 14px;
  font-weight: 600;
  color: #f56c6c;
  flex-shrink: 0;
}

/* 地址选择区域 */
.checkout-address-area {
  margin-bottom: 8px;
}

.selected-address-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 14px;
  border: 1px solid #2d6a4f;
  border-radius: 8px;
  background: #f0f9f0;
  cursor: pointer;
  transition: all 0.2s;
}

.selected-address-card:hover {
  box-shadow: 0 2px 8px rgba(45, 106, 79, 0.15);
}

.selected-address-info {
  flex: 1;
  min-width: 0;
}

.selected-address-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 4px;
}

.selected-contact {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
}

.selected-phone {
  font-size: 13px;
  color: #606266;
}

.selected-address-text {
  font-size: 13px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.no-address-card {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  color: #909399;
  font-size: 14px;
  transition: all 0.2s;
}

.no-address-card:hover {
  border-color: #2d6a4f;
  color: #2d6a4f;
}

/* 地址回退表单 */
.checkout-address-fallback {
  padding: 0 4px;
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
.pay-method-option {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  transition: all 0.2s;
}

.pay-method-option.active {
  border-color: #2d6a4f;
  background: #f0f9f0;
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
  background: #f8faf8;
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

/* 对话框底栏 */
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
