<template>
  <!-- 库存管理页面：字段与后端 Stock 实体一致（quantity、warningThreshold、keyword 查询） -->
  <div class="page-container">
    <!-- 搜索栏：keyword 对应后端商品名称模糊查询 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="商品名称">
          <el-input
            v-model="queryParams.keyword"
            placeholder="请输入商品名称关键词"
            clearable
            style="width: 180px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="所属分类">
          <el-select v-model="queryParams.categoryId" placeholder="请选择分类" clearable style="width: 180px">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-header">
        <h3>库存列表</h3>
      </div>

      <!-- 当前数量 <= 预警阈值时整行高亮 -->
      <el-table :data="tableData" v-loading="loading" stripe border :row-class-name="tableRowClassName">
        <el-table-column prop="id" label="ID" min-width="70" />
        <el-table-column prop="productName" label="商品名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="所属分类" min-width="120" show-overflow-tooltip />
        <el-table-column label="当前库存" min-width="110">
          <template #default="{ row }">
            <span :class="{ 'warning-text': row.quantity <= row.warningThreshold }">{{ row.quantity }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="warningThreshold" label="预警阈值" min-width="110" />
        <el-table-column label="库存状态" min-width="110">
          <template #default="{ row }">
            <el-tag v-if="row.quantity <= row.warningThreshold" type="danger" size="small">库存不足</el-tag>
            <el-tag v-else type="success" size="small">库存正常</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最后更新" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.updateTime || row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openEditDialog(row)">调整库存</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页：数据来自 PageResult 的 list、total -->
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

    <!-- 调整库存：更新 quantity、warningThreshold，与后端 PUT /api/stock 一致 -->
    <el-dialog v-model="editVisible" title="调整库存" width="440px" destroy-on-close>
      <el-form ref="formRef" :model="editForm" :rules="editRules" label-width="100px">
        <el-form-item label="商品名称">
          <el-input :model-value="editForm.productName" disabled />
        </el-form-item>
        <el-form-item label="原库存数量">
          <el-input :model-value="String(editForm.originalQuantity)" disabled />
        </el-form-item>
        <el-form-item label="库存数量" prop="quantity">
          <el-input-number v-model="editForm.quantity" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预警阈值" prop="warningThreshold">
          <el-input-number v-model="editForm.warningThreshold" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStockList, updateStock } from '../../api/stock'
import { getAllCategories } from '../../api/category'
import { formatDateTime } from '../../utils/date'
import { ElMessage } from 'element-plus'

// 分页与查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  categoryId: undefined
})

const categoryList = ref([])

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 库存不足行样式
const tableRowClassName = ({ row }) => {
  if (row.quantity <= row.warningThreshold) {
    return 'warning-row'
  }
  return ''
}

const editVisible = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

const editForm = reactive({
  id: undefined,
  productId: undefined,
  productName: '',
  originalQuantity: 0,
  quantity: 0,
  warningThreshold: 0
})

const editRules = {
  quantity: [{ required: true, message: '请输入库存数量', trigger: 'blur' }],
  warningThreshold: [{ required: true, message: '请输入预警阈值', trigger: 'blur' }]
}

// 加载分页列表：使用 res.data.list、res.data.total
const loadData = async () => {
  loading.value = true
  try {
    const res = await getStockList(queryParams)
    const page = res.data || {}
    tableData.value = page.list || []
    total.value = Number(page.total) || 0
  } catch (e) {
    console.error('加载库存列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const resetQuery = () => {
  queryParams.keyword = ''
  queryParams.categoryId = undefined
  queryParams.pageNum = 1
  loadData()
}

// 加载分类列表
const loadCategories = async () => {
  try {
    const res = await getAllCategories()
    categoryList.value = res.data || []
  } catch {
    console.error('加载分类列表失败')
  }
}

const openEditDialog = (row) => {
  Object.assign(editForm, {
    id: row.id,
    productId: row.productId,
    productName: row.productName || '',
    originalQuantity: row.quantity ?? 0,
    quantity: row.quantity ?? 0,
    warningThreshold: row.warningThreshold ?? 0
  })
  editVisible.value = true
}

// 提交：请求体字段与 Stock 实体一致
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      await updateStock({
        id: editForm.id,
        productId: editForm.productId,
        quantity: editForm.quantity,
        warningThreshold: editForm.warningThreshold
      })
      ElMessage.success('库存调整成功')
      editVisible.value = false
      loadData()
    } catch (e) {
      console.error('库存调整失败', e)
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style scoped>
/* 预警行背景高亮 */
:deep(.warning-row) {
  background-color: #fef0f0 !important;
}

.warning-text {
  color: #f56c6c;
  font-weight: 600;
}
</style>
