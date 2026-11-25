<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="退款单号 / 订单号" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="退款状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="待审批" :value="0" />
            <el-option label="商家同意" :value="1" />
            <el-option label="商家拒绝" :value="2" />
            <el-option label="退款完成" :value="3" />
            <el-option label="管理员介入" :value="4" />
            <el-option label="已关闭" :value="5" />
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
        <h3>{{ isUser ? '我的退款' : '退款列表' }}</h3>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" min-width="70" />
        <el-table-column prop="refundNo" label="退款单号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="orderNo" label="订单号" min-width="160" show-overflow-tooltip />
        <el-table-column label="退款类型" min-width="110">
          <template #default="{ row }">
            <el-tag :type="row.refundType === 1 ? 'warning' : 'primary'" size="small">
              {{ row.refundType === 1 ? '仅退款' : '退货退款' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="退款金额" min-width="110">
          <template #default="{ row }">¥{{ formatMoney(row.refundAmount) }}</template>
        </el-table-column>
        <el-table-column prop="reason" label="退款原因" min-width="140" show-overflow-tooltip />
        <el-table-column label="状态" min-width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="!isUser" prop="userName" label="申请人" min-width="100" show-overflow-tooltip />
        <el-table-column prop="handlerName" label="处理人" min-width="100" show-overflow-tooltip />
        <el-table-column label="申请时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="220">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="showDetail(row)">查看详情</el-button>
            <!-- 用户：商家拒绝后可申请管理员介入 -->
            <el-button v-if="isUser && row.status === 2" type="warning" link size="small" @click="handleEscalate(row)">
              申请管理员介入
            </el-button>
            <!-- 商家：待审批时可同意/拒绝 -->
            <el-button v-if="isMerchant && row.status === 0" type="success" link size="small" @click="handleApprove(row)">
              同意
            </el-button>
            <el-button v-if="isMerchant && row.status === 0" type="danger" link size="small" @click="openRejectDialog(row)">
              拒绝
            </el-button>
            <!-- 管理员：待审批或管理员介入时可同意/拒绝 -->
            <el-button v-if="isAdmin && (row.status === 0 || row.status === 4)" type="success" link size="small" @click="handleApprove(row)">
              同意
            </el-button>
            <el-button v-if="isAdmin && (row.status === 0 || row.status === 4)" type="danger" link size="small" @click="openRejectDialog(row)">
              拒绝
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

    <!-- 退款详情对话框 -->
    <el-dialog v-model="detailVisible" title="退款详情" width="640px" destroy-on-close>
      <el-descriptions :column="2" border class="detail-desc">
        <el-descriptions-item label="退款单号">{{ detailData.refundNo }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="退款类型">
          <el-tag :type="detailData.refundType === 1 ? 'warning' : 'primary'" size="small">
            {{ detailData.refundType === 1 ? '仅退款' : '退货退款' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="退款金额">
          <span class="detail-amount">¥{{ formatMoney(detailData.refundAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(detailData.status)" size="small">{{ statusText(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detailData.userName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="退款原因" :span="2">{{ detailData.reason || '无' }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ detailData.handlerName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="拒绝原因">{{ detailData.rejectReason || '—' }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ formatDateTime(detailData.updateTime) || '—' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 拒绝对话框 -->
    <el-dialog v-model="rejectVisible" title="拒绝退款" width="480px" destroy-on-close>
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="拒绝原因">
          <el-input v-model="rejectForm.rejectReason" type="textarea" :rows="4" placeholder="请输入拒绝原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取 消</el-button>
        <el-button type="danger" :loading="rejectLoading" @click="handleReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getRefundList, approveRefund, rejectRefund, escalateRefund } from '../../api/refund'
import { useUserStore } from '../../stores/user'
import { formatDateTime } from '../../utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()

const isAdmin = computed(() => userStore.userInfo.roleId === 1)
const isMerchant = computed(() => userStore.userInfo.roleId === 2)
const isUser = computed(() => userStore.userInfo.roleId === 4)

const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined, userId: undefined })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

const detailVisible = ref(false)
const detailData = ref({})

const rejectVisible = ref(false)
const rejectLoading = ref(false)
const rejectForm = reactive({ id: null, rejectReason: '' })

const statusText = (status) => {
  const map = { 0: '待审批', 1: '商家同意', 2: '商家拒绝', 3: '退款完成', 4: '管理员介入', 5: '已关闭' }
  return map[status] ?? '未知'
}

const statusTagType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'danger', 3: 'success', 4: 'warning', 5: 'info' }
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
    const res = await getRefundList(queryParams)
    const page = res.data || {}
    tableData.value = page.list || []
    total.value = Number(page.total) || 0
  } catch (e) {
    console.error('加载退款列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { queryParams.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.keyword = ''; queryParams.status = undefined; queryParams.pageNum = 1; loadData() }

const showDetail = (row) => {
  detailData.value = { ...row }
  detailVisible.value = true
}

const handleApprove = (row) => {
  ElMessageBox.confirm(
    `确定同意退款单「${row.refundNo}」的退款申请吗？退款金额 ¥${formatMoney(row.refundAmount)}`,
    '同意退款',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    await approveRefund({ id: row.id })
    ElMessage.success('已同意退款')
    loadData()
  }).catch(() => {})
}

const openRejectDialog = (row) => {
  rejectForm.id = row.id
  rejectForm.rejectReason = ''
  rejectVisible.value = true
}

const handleReject = async () => {
  if (!rejectForm.rejectReason.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  rejectLoading.value = true
  try {
    await rejectRefund({ id: rejectForm.id, rejectReason: rejectForm.rejectReason })
    ElMessage.success('已拒绝退款')
    rejectVisible.value = false
    loadData()
  } catch (e) {
    console.error('拒绝退款失败', e)
  } finally {
    rejectLoading.value = false
  }
}

const handleEscalate = (row) => {
  ElMessageBox.confirm(
    `确定要将退款单「${row.refundNo}」提交给管理员处理吗？`,
    '申请管理员介入',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    await escalateRefund(row.id)
    ElMessage.success('已提交管理员介入')
    loadData()
  }).catch(() => {})
}

onMounted(() => { loadData() })
</script>

<style scoped>
.detail-desc { margin-bottom: 16px; }
.detail-amount { font-size: 16px; font-weight: 700; color: #f56c6c; }
</style>
