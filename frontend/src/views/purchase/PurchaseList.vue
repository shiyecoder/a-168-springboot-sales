<template>
  <!-- 采购管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="请输入采购单号" clearable style="width: 180px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="待确认" :value="0" />
            <el-option label="已确认" :value="1" />
            <el-option label="运输中" :value="2" />
            <el-option label="已入库" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>搜索</el-button>
          <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格区域 -->
    <div class="table-card">
      <div class="table-header">
        <h3>采购单列表</h3>
        <el-button v-if="!isSupplier" type="primary" @click="openDialog('add')"><el-icon><Plus /></el-icon>新增采购单</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" min-width="60" />
        <el-table-column prop="orderNo" label="采购单号" min-width="150" show-overflow-tooltip />
        <el-table-column prop="productName" label="商品名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="merchantName" label="商户" min-width="100" show-overflow-tooltip />
        <el-table-column prop="supplierName" label="供应商" min-width="100" show-overflow-tooltip />
        <el-table-column label="数量" min-width="80">
          <template #default="{ row }">{{ row.quantity }}</template>
        </el-table-column>
        <el-table-column label="单价" min-width="90">
          <template #default="{ row }">¥{{ row.unitPrice }}</template>
        </el-table-column>
        <el-table-column label="总金额" min-width="100">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="90">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog('edit', row)" v-if="row.status === 0">编辑</el-button>
            <el-button type="success" link size="small" @click="handleUpdateStatus(row, 1)" v-if="row.status === 0">确认</el-button>
            <el-button type="primary" link size="small" @click="handleUpdateStatus(row, 2)" v-if="row.status === 1">发货</el-button>
            <el-button type="success" link size="small" @click="handleUpdateStatus(row, 3)" v-if="row.status === 2">入库</el-button>
            <el-button type="warning" link size="small" @click="handleUpdateStatus(row, 4)" v-if="row.status < 3">取消</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)" v-if="row.status === 0 || row.status === 4">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogType === 'add' ? '新增采购单' : '编辑采购单'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="商户" prop="merchantId" v-if="!isMerchant">
          <el-select v-model="form.merchantId" placeholder="请选择商户" filterable style="width: 100%">
            <el-option v-for="m in merchantList" :key="m.id" :label="m.realName || m.username" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品" prop="productId">
          <el-select v-model="form.productId" placeholder="请选择商品" filterable style="width: 100%">
            <el-option v-for="p in productList" :key="p.id" :label="p.productName" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
            <el-option v-for="s in supplierList" :key="s.id" :label="s.realName || s.username" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="1" controls-position="right" style="width: 100%" @change="calcTotal" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单价" prop="unitPrice">
              <el-input-number v-model="form.unitPrice" :min="0" :precision="2" :step="0.1" controls-position="right" style="width: 100%" @change="calcTotal" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="总金额">
          <el-input :model-value="'¥' + (form.totalAmount || '0.00')" disabled />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getPurchaseList, addPurchase, updatePurchase, deletePurchase, updatePurchaseStatus } from '../../api/purchase'
import { getProductList } from '../../api/product'
import { getUserList } from '../../api/user'
import { useUserStore } from '../../stores/user'
import { formatDateTime } from '../../utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
// 角色判断：供应商(3)只看发给自己的采购单，商户(2)只看自己发起的采购单
const isSupplier = computed(() => userStore.userInfo.roleId === 3)
const isMerchant = computed(() => userStore.userInfo.roleId === 2)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: undefined
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const productList = ref([])
const supplierList = ref([])
const merchantList = ref([])

// 状态映射：0-待确认，1-已确认，2-运输中，3-已入库，4-已取消
const statusText = (status) => {
  const map = { 0: '待确认', 1: '已确认', 2: '运输中', 3: '已入库', 4: '已取消' }
  return map[status] || '未知'
}

const statusTagType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: '', 3: 'success', 4: 'info' }
  return map[status] || 'info'
}

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add')
const formRef = ref(null)
const submitLoading = ref(false)

const form = reactive({
  id: undefined,
  merchantId: undefined,
  productId: undefined,
  supplierId: undefined,
  quantity: 1,
  unitPrice: 0,
  totalAmount: '0.00',
  remark: ''
})

const formRules = {
  merchantId: [{ required: true, message: '请选择商户', trigger: 'change' }],
  productId: [{ required: true, message: '请选择商品', trigger: 'change' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  unitPrice: [{ required: true, message: '请输入单价', trigger: 'blur' }]
}

// 计算总金额
const calcTotal = () => {
  form.totalAmount = (form.quantity * form.unitPrice).toFixed(2)
}

// 加载采购单列表（根据角色自动过滤：供应商只看自己的，商户只看自己发起的）
const loadData = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (isSupplier.value) {
      params.supplierId = userStore.userInfo.id
    } else if (isMerchant.value) {
      params.merchantId = userStore.userInfo.id
    }
    const res = await getPurchaseList(params)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch {
    console.error('加载采购列表失败')
  } finally {
    loading.value = false
  }
}

// 加载商品列表（用于下拉选择）
const loadProducts = async () => {
  try {
    const res = await getProductList({ pageNum: 1, pageSize: 1000 })
    productList.value = res.data.records || res.data.list || []
  } catch {
    console.error('加载商品列表失败')
  }
}

// 加载供应商列表（roleId=3为供应商角色）
const loadSuppliers = async () => {
  try {
    const res = await getUserList({ pageNum: 1, pageSize: 1000, roleId: 3 })
    supplierList.value = res.data.records || res.data.list || []
  } catch {
    console.error('加载供应商列表失败')
  }
}

// 加载商户列表（roleId=2为商户角色）
const loadMerchants = async () => {
  try {
    const res = await getUserList({ pageNum: 1, pageSize: 1000, roleId: 2 })
    merchantList.value = res.data.records || res.data.list || []
  } catch {
    console.error('加载商户列表失败')
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const resetQuery = () => {
  queryParams.keyword = ''
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

const openDialog = (type, row) => {
  dialogType.value = type
  if (type === 'edit' && row) {
    Object.assign(form, {
      id: row.id,
      merchantId: row.merchantId,
      productId: row.productId,
      supplierId: row.supplierId,
      quantity: row.quantity,
      unitPrice: row.unitPrice,
      totalAmount: row.totalAmount,
      remark: row.remark || ''
    })
  } else {
    Object.assign(form, {
      id: undefined,
      merchantId: isMerchant.value ? userStore.userInfo.id : undefined,
      productId: undefined,
      supplierId: undefined,
      quantity: 1,
      unitPrice: 0,
      totalAmount: '0.00',
      remark: ''
    })
  }
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (dialogType.value === 'add') {
        const submitData = { ...form }
        if (isMerchant.value) {
          submitData.merchantId = userStore.userInfo.id
        }
        await addPurchase(submitData)
        ElMessage.success('新增成功')
      } else {
        await updatePurchase(form)
        ElMessage.success('更新成功')
      }
      dialogVisible.value = false
      loadData()
    } catch {
      console.error('提交失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 更新采购单状态
const handleUpdateStatus = (row, status) => {
  const statusLabel = statusText(status)
  ElMessageBox.confirm(`确定要将此采购单状态更改为「${statusLabel}」吗？`, '状态变更', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await updatePurchaseStatus({ id: row.id, status })
    ElMessage.success('状态更新成功')
    loadData()
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除此采购单吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deletePurchase(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadData()
  loadProducts()
  loadSuppliers()
  loadMerchants()
})
</script>
