<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="订单号" clearable style="width: 180px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="待支付" :value="0" />
            <el-option label="已支付" :value="1" />
            <el-option label="发货中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
            <el-option label="已退款" :value="5" />
            <el-option label="退款中" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>搜索</el-button>
          <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-header">
        <h3>{{ isUser ? '我的订单' : '订单列表' }}</h3>
        <el-button v-if="isUser" type="primary" @click="openCreateDialog"><el-icon><Plus /></el-icon>下单购买</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" min-width="70" />
        <el-table-column prop="orderNo" label="订单号" min-width="160" show-overflow-tooltip />
        <el-table-column v-if="!isUser" prop="userName" label="用户名称" min-width="120" show-overflow-tooltip />
        <el-table-column label="总金额" min-width="110">
          <template #default="{ row }">¥{{ formatMoney(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="orderStatusTagType(row.status)" size="small">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="收货地址" min-width="160" show-overflow-tooltip />
        <el-table-column prop="phone" label="联系电话" min-width="120" />
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="280">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="showDetail(row)">查看详情</el-button>
            <!-- 用户操作 -->
            <el-button v-if="row.status === 0 && isUser" type="success" link size="small" @click="openPayDialog(row)">
              立即支付
            </el-button>
            <el-button v-if="row.status === 0 && !isUser" type="success" link size="small" @click="handleUpdateStatus(row, 1)">
              标记已支付
            </el-button>
            <el-button v-if="row.status === 0" type="warning" link size="small" @click="handleUpdateStatus(row, 4)">
              取消订单
            </el-button>
            <el-button v-if="row.status === 1 && (isAdmin || isMerchant)" type="primary" link size="small" @click="handleUpdateStatus(row, 2)">
              发货
            </el-button>
            <el-button v-if="(row.status === 1 || row.status === 2) && isUser" type="danger" link size="small" @click="openRefundDialog(row)">
              申请退款
            </el-button>
            <el-button v-if="row.status === 2" type="success" link size="small" @click="handleUpdateStatus(row, 3)">
              确认收货
            </el-button>
            <el-button v-if="row.status === 3 && isUser && !row.isReviewed" type="warning" link size="small" @click="openReviewDialog(row)">
              评价
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="720px" destroy-on-close @closed="onDetailClosed">
      <div v-loading="detailLoading">
        <el-descriptions :column="2" border class="detail-desc">
          <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="orderStatusTagType(detailData.status)" size="small">{{ orderStatusText(detailData.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用户名称">{{ detailData.userName || '—' }}</el-descriptions-item>
          <el-descriptions-item label="总金额">¥{{ formatMoney(detailData.totalAmount) }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detailData.phone || '—' }}</el-descriptions-item>
          <el-descriptions-item label="收货地址">{{ detailData.address || '—' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '无' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        </el-descriptions>
        <p class="items-title">订单明细</p>
        <el-table :data="detailItems" border stripe size="small" empty-text="暂无明细">
          <el-table-column prop="productName" label="商品名称" min-width="140" show-overflow-tooltip />
          <el-table-column label="单价" min-width="100">
            <template #default="{ row }">¥{{ formatMoney(row.price) }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" min-width="80" />
          <el-table-column label="小计" min-width="100">
            <template #default="{ row }">¥{{ formatMoney(row.subtotal) }}</template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <!-- 支付对话框 -->
    <el-dialog v-model="payVisible" title="订单支付" width="440px" destroy-on-close>
      <div class="pay-dialog" v-if="payOrder">
        <div class="pay-order-info">
          <div class="pay-order-no">订单号：{{ payOrder.orderNo }}</div>
          <div class="pay-amount-label">支付金额</div>
          <div class="pay-amount">¥{{ formatMoney(payOrder.totalAmount) }}</div>
        </div>
        <el-divider />
        <div class="pay-balance-info">
          <span>账户余额：</span>
          <span class="pay-balance-val">¥{{ formatBalance }}</span>
          <el-tag v-if="balanceSufficient" type="success" size="small" style="margin-left: 8px">余额充足</el-tag>
          <el-tag v-else type="danger" size="small" style="margin-left: 8px">余额不足</el-tag>
        </div>
        <div v-if="!balanceSufficient" class="pay-insufficient">
          <span>还需充值 ¥{{ shortfall }}</span>
          <el-button type="primary" link @click="payVisible = false; $router.push(isUser ? '/u/profile?tab=wallet' : '/profile?tab=wallet')">去充值</el-button>
        </div>
        <el-form style="margin-top: 16px">
          <el-form-item label="支付密码">
            <el-input v-model="payPassword" type="password" placeholder="请输入支付密码" show-password @keyup.enter="confirmPay" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" :loading="payLoading" :disabled="!balanceSufficient || !payPassword" @click="confirmPay">
          确认支付
        </el-button>
      </template>
    </el-dialog>

    <!-- 退款申请对话框 -->
    <el-dialog v-model="refundVisible" title="申请退款" width="500px" destroy-on-close>
      <el-form ref="refundFormRef" :model="refundForm" :rules="refundRules" label-width="80px">
        <el-form-item label="订单号">
          <el-input :model-value="refundForm.orderNo" disabled />
        </el-form-item>
        <el-form-item label="退款金额">
          <el-input :model-value="'¥' + formatMoney(refundForm.amount)" disabled />
        </el-form-item>
        <el-form-item label="退款类型" prop="type">
          <el-radio-group v-model="refundForm.type">
            <el-radio :value="1">仅退款</el-radio>
            <el-radio :value="2">退货退款</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="退款原因" prop="reason">
          <el-select v-model="refundForm.reason" placeholder="请选择退款原因" style="width: 100%">
            <el-option label="不想要了" value="不想要了" />
            <el-option label="商品与描述不符" value="商品与描述不符" />
            <el-option label="质量问题" value="质量问题" />
            <el-option label="发货太慢" value="发货太慢" />
            <el-option label="其他原因" value="其他原因" />
          </el-select>
        </el-form-item>
        <el-form-item label="详细说明">
          <el-input v-model="refundForm.description" type="textarea" :rows="3" placeholder="选填，补充退款原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="primary" :loading="refundLoading" @click="submitRefund">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog v-model="reviewVisible" title="评价订单" width="560px" destroy-on-close>
      <div v-if="reviewOrder">
        <div style="margin-bottom: 16px; color: #909399; font-size: 13px">订单号：{{ reviewOrder.orderNo }}</div>
        <div v-for="(item, idx) in reviewItems" :key="idx" class="review-item-card">
          <div class="review-item-name">{{ item.productName }}</div>
          <div class="review-item-row">
            <span>评分：</span>
            <el-rate v-model="item.rating" :colors="['#F7BA2A', '#F7BA2A', '#FF9900']" />
          </div>
          <el-input v-model="item.content" type="textarea" :rows="2" placeholder="分享你的使用感受..." style="margin-top: 8px" />
          <el-checkbox v-model="item.isAnonymous" style="margin-top: 6px">匿名评价</el-checkbox>
        </div>
      </div>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewLoading" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>

    <!-- 下单购买对话框 -->
    <el-dialog v-model="createVisible" title="下单购买" width="720px" destroy-on-close>
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="80px">
        <el-form-item label="收货地址" prop="address">
          <el-input v-model="createForm.address" placeholder="请输入收货地址" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="createForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
        <el-divider content-position="left">选择商品</el-divider>
        <div class="cart-section">
          <div class="cart-add-row">
            <el-select v-model="selectedProductId" placeholder="搜索并选择商品" filterable style="width: 300px">
              <el-option v-for="p in availableProducts" :key="p.id" :label="`${p.productName}（¥${p.price}/${p.unit}）`" :value="p.id" />
            </el-select>
            <el-input-number v-model="selectedQuantity" :min="1" :max="999" controls-position="right" style="width: 140px; margin-left: 10px" />
            <el-button type="primary" style="margin-left: 10px" @click="addToCart" :disabled="!selectedProductId">加入清单</el-button>
          </div>
          <el-table :data="createForm.items" border stripe size="small" style="margin-top: 12px" empty-text="请选择商品">
            <el-table-column prop="productName" label="商品名称" min-width="140" />
            <el-table-column label="单价" min-width="100">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column label="数量" min-width="120">
              <template #default="{ row }">
                <el-input-number v-model="row.quantity" :min="1" :max="999" size="small" controls-position="right" @change="recalcTotal" />
              </template>
            </el-table-column>
            <el-table-column label="小计" min-width="100">
              <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
            </el-table-column>
            <el-table-column label="操作" min-width="80">
              <template #default="{ $index }">
                <el-button type="danger" link size="small" @click="removeFromCart($index)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="cart-total" v-if="createForm.items.length > 0">
            合计：<span class="total-amount">¥{{ orderTotal }}</span>
          </div>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取 消</el-button>
        <el-button type="primary" :loading="createLoading" @click="handleCreateOrder" :disabled="createForm.items.length === 0">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getOrderList, getOrderById, addOrder, updateOrderStatus, payOrder as payOrderApi } from '../../api/order'
import { getProductList } from '../../api/product'
import { applyRefund } from '../../api/refund'
import { addReview } from '../../api/review'
import { useUserStore } from '../../stores/user'
import { formatDateTime } from '../../utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()

const isAdmin = computed(() => userStore.userInfo.roleId === 1)
const isUser = computed(() => userStore.userInfo.roleId === 4)
const isMerchant = computed(() => userStore.userInfo.roleId === 2)

const formatBalance = computed(() => {
  const b = userStore.userInfo.balance
  if (b === null || b === undefined) return '0.00'
  return Number(b).toFixed(2)
})

const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined, userId: undefined })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 详情
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref({})
const detailItems = computed(() => {
  const items = detailData.value.items
  return Array.isArray(items) ? items : []
})

// 支付对话框
const payVisible = ref(false)
const payLoading = ref(false)
const payOrderData = ref(null)
const payPassword = ref('')
const payOrder = computed(() => payOrderData.value)
const balanceSufficient = computed(() => {
  if (!payOrderData.value) return false
  return Number(userStore.userInfo.balance || 0) >= Number(payOrderData.value.totalAmount)
})
const shortfall = computed(() => {
  if (!payOrderData.value) return '0.00'
  const diff = Number(payOrderData.value.totalAmount) - Number(userStore.userInfo.balance || 0)
  return diff > 0 ? diff.toFixed(2) : '0.00'
})

// 创建订单
const createVisible = ref(false)
const createLoading = ref(false)
const createFormRef = ref(null)
const productList = ref([])
const selectedProductId = ref(null)
const selectedQuantity = ref(1)

const createForm = reactive({ address: '', phone: '', remark: '', items: [] })
const createRules = {
  address: [{ required: true, message: '请输入收货地址', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const availableProducts = computed(() => {
  const addedIds = createForm.items.map(i => i.productId)
  return productList.value.filter(p => p.status === 1 && !addedIds.includes(p.id))
})

const orderTotal = computed(() => createForm.items.reduce((sum, item) => sum + item.price * item.quantity, 0).toFixed(2))

const orderStatusText = (status) => {
  const map = { 0: '待支付', 1: '已支付', 2: '发货中', 3: '已完成', 4: '已取消', 5: '已退款', 6: '退款中' }
  return map[status] ?? '未知'
}

const orderStatusTagType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'info', 3: 'success', 4: 'info', 5: 'danger', 6: 'warning' }
  return map[status] ?? 'info'
}

const formatMoney = (val) => {
  if (val === null || val === undefined || val === '') return '0.00'
  const n = Number(val)
  if (Number.isNaN(n)) return String(val)
  return n.toFixed(2)
}

const loadData = async () => {
  loading.value = true
  if (isUser.value) {
    queryParams.userId = userStore.userInfo.id
  } else {
    queryParams.userId = undefined
  }
  try {
    const res = await getOrderList(queryParams)
    const page = res.data || {}
    tableData.value = page.list || []
    total.value = Number(page.total) || 0
  } catch (e) {
    console.error('加载订单列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { queryParams.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.keyword = ''; queryParams.status = undefined; queryParams.pageNum = 1; loadData() }

const showDetail = async (row) => {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = {}
  try {
    const res = await getOrderById(row.id)
    detailData.value = res.data || {}
  } catch (e) {
    detailData.value = { ...row }
  } finally {
    detailLoading.value = false
  }
}
const onDetailClosed = () => { detailData.value = {} }

// 打开支付对话框
const openPayDialog = async (row) => {
  await userStore.getUserInfo()
  payOrderData.value = row
  payPassword.value = ''
  payVisible.value = true
}

// 确认支付
const confirmPay = async () => {
  if (!payPassword.value) { ElMessage.warning('请输入支付密码'); return }
  payLoading.value = true
  try {
    await payOrderApi({ orderId: String(payOrderData.value.id), payPassword: payPassword.value })
    ElMessage.success('支付成功！')
    payVisible.value = false
    await userStore.getUserInfo()
    loadData()
  } catch (e) {
    console.error('支付失败', e)
  } finally {
    payLoading.value = false
  }
}

// ========== 退款申请 ==========
const refundVisible = ref(false)
const refundLoading = ref(false)
const refundFormRef = ref(null)
const refundForm = reactive({ orderId: null, orderNo: '', amount: 0, type: 1, reason: '', description: '' })
const refundRules = {
  type: [{ required: true, message: '请选择退款类型', trigger: 'change' }],
  reason: [{ required: true, message: '请选择退款原因', trigger: 'change' }]
}

const openRefundDialog = (row) => {
  refundForm.orderId = row.id
  refundForm.orderNo = row.orderNo
  refundForm.amount = row.totalAmount
  refundForm.type = 1
  refundForm.reason = ''
  refundForm.description = ''
  refundVisible.value = true
}

const submitRefund = () => {
  refundFormRef.value.validate(async (valid) => {
    if (!valid) return
    refundLoading.value = true
    try {
      await applyRefund({
        orderId: refundForm.orderId,
        type: refundForm.type,
        reason: refundForm.reason,
        description: refundForm.description,
        amount: refundForm.amount
      })
      ElMessage.success('退款申请已提交，请等待商家审批')
      refundVisible.value = false
      loadData()
    } catch (e) {
      console.error('退款申请失败', e)
    } finally {
      refundLoading.value = false
    }
  })
}

// ========== 评价 ==========
const reviewVisible = ref(false)
const reviewLoading = ref(false)
const reviewOrder = ref(null)
const reviewItems = ref([])

const openReviewDialog = async (row) => {
  reviewOrder.value = row
  try {
    const res = await getOrderById(row.id)
    const order = res.data || {}
    const items = Array.isArray(order.items) ? order.items : []
    reviewItems.value = items.map(item => ({
      productId: item.productId,
      productName: item.productName,
      orderId: row.id,
      rating: 5,
      content: '',
      isAnonymous: false
    }))
    reviewVisible.value = true
  } catch {
    ElMessage.error('获取订单详情失败')
  }
}

const submitReview = async () => {
  reviewLoading.value = true
  try {
    for (const item of reviewItems.value) {
      await addReview({
        productId: item.productId,
        orderId: item.orderId,
        rating: item.rating,
        content: item.content,
        isAnonymous: item.isAnonymous ? 1 : 0
      })
    }
    ElMessage.success('评价提交成功')
    reviewVisible.value = false
    loadData()
  } catch (e) {
    console.error('评价失败', e)
  } finally {
    reviewLoading.value = false
  }
}

const handleUpdateStatus = (row, status) => {
  const label = orderStatusText(status)
  let msg = `确定将订单「${row.orderNo}」状态变更为「${label}」吗？`
  if (status === 4 && row.status >= 1 && row.status <= 2) {
    msg += ` 已支付金额 ¥${formatMoney(row.totalAmount)} 将退回用户余额。`
  }
  ElMessageBox.confirm(msg, '状态变更', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    await updateOrderStatus({ id: row.id, status })
    ElMessage.success('操作成功')
    if (isUser.value) await userStore.getUserInfo()
    loadData()
  }).catch(() => {})
}

// ========== 下单购买 ==========
const loadProducts = async () => {
  try {
    const res = await getProductList({ pageNum: 1, pageSize: 1000, status: 1 })
    productList.value = res.data.records || res.data.list || []
  } catch { /* ignore */ }
}

const openCreateDialog = () => {
  createForm.address = ''
  createForm.phone = userStore.userInfo.phone || ''
  createForm.remark = ''
  createForm.items = []
  selectedProductId.value = null
  selectedQuantity.value = 1
  createVisible.value = true
}

const addToCart = () => {
  const product = productList.value.find(p => p.id === selectedProductId.value)
  if (!product) return
  createForm.items.push({
    productId: product.id,
    productName: product.productName,
    price: Number(product.price),
    quantity: selectedQuantity.value,
    subtotal: Number(product.price) * selectedQuantity.value
  })
  selectedProductId.value = null
  selectedQuantity.value = 1
}

const removeFromCart = (index) => { createForm.items.splice(index, 1) }
const recalcTotal = () => { createForm.items.forEach(item => { item.subtotal = item.price * item.quantity }) }

const handleCreateOrder = () => {
  createFormRef.value.validate(async (valid) => {
    if (!valid) return
    if (createForm.items.length === 0) { ElMessage.warning('请至少选择一件商品'); return }
    createLoading.value = true
    try {
      const orderData = {
        userId: userStore.userInfo.id,
        address: createForm.address,
        phone: createForm.phone,
        remark: createForm.remark,
        totalAmount: Number(orderTotal.value),
        items: createForm.items.map(item => ({
          productId: item.productId, productName: item.productName,
          price: item.price, quantity: item.quantity, subtotal: item.price * item.quantity
        }))
      }
      await addOrder(orderData)
      ElMessage.success('下单成功')
      createVisible.value = false
      loadData()
    } catch (e) {
      console.error('下单失败', e)
    } finally {
      createLoading.value = false
    }
  })
}

onMounted(() => { loadData(); loadProducts() })
</script>

<style scoped>
.detail-desc { margin-bottom: 16px; }
.items-title { margin: 0 0 8px; font-weight: 600; font-size: 14px; }
.cart-section { padding: 0 0 10px; }
.cart-add-row { display: flex; align-items: center; }
.cart-total { margin-top: 12px; text-align: right; font-size: 15px; color: #303133; }
.total-amount { font-size: 20px; font-weight: 700; color: #f56c6c; }

/* 评价卡片 */
.review-item-card {
  padding: 14px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 12px;
}
.review-item-name {
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 8px;
  color: #303133;
}
.review-item-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #606266;
}

/* 支付对话框 */
.pay-order-info { text-align: center; padding: 12px 0; }
.pay-order-no { font-size: 13px; color: #909399; margin-bottom: 12px; }
.pay-amount-label { font-size: 13px; color: #909399; margin-bottom: 4px; }
.pay-amount { font-size: 32px; font-weight: 700; color: #f56c6c; }
.pay-balance-info { display: flex; align-items: center; font-size: 14px; color: #606266; }
.pay-balance-val { font-weight: 600; }
.pay-insufficient { margin-top: 8px; font-size: 13px; color: #f56c6c; display: flex; align-items: center; gap: 8px; }
</style>
