<template>
  <!-- 商品列表管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="商品名称">
          <el-input v-model="queryParams.keyword" placeholder="请输入商品名称" clearable style="width: 180px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="商品分类">
          <el-select v-model="queryParams.categoryId" placeholder="请选择分类" clearable style="width: 180px">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!isUser" label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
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
        <h3>商品列表</h3>
        <el-button v-if="canCreate" type="primary" @click="openDialog('add')"><el-icon><Plus /></el-icon>新增商品</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" min-width="60" />
        <el-table-column label="商品图片" min-width="100">
          <template #default="{ row }">
            <el-image
              v-if="row.image"
              :src="getImageUrl(row.image)"
              fit="cover"
              style="width: 50px; height: 50px; border-radius: 4px"
              :preview-src-list="[getImageUrl(row.image)]"
              preview-teleported
            />
            <span v-else style="color: #909399">暂无图片</span>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="所属分类" min-width="100" />
        <el-table-column prop="supplierName" label="供应商" min-width="100" />
        <el-table-column label="价格" min-width="90">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="unit" label="单位" min-width="70" />
        <el-table-column prop="stockQuantity" label="库存" min-width="80" />
        <el-table-column v-if="!isUser" label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column v-if="canEdit || canDelete" label="操作" min-width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canEdit" type="primary" link size="small" @click="openDialog('edit', row)">编辑</el-button>
            <el-button v-if="canDelete" type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="dialogType === 'add' ? '新增商品' : '编辑商品'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" placeholder="请选择供应商" style="width: 100%" :disabled="isSupplier" filterable>
            <el-option v-for="sup in supplierList" :key="sup.id" :label="sup.realName" :value="sup.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品图片" prop="image">
          <el-upload
            class="avatar-uploader"
            action="/api/file/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <el-image v-if="form.image" :src="getImageUrl(form.image)" fit="cover" class="avatar-preview" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" :step="0.1" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="form.unit" placeholder="如：斤、个、箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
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
import { getProductList, addProduct, updateProduct, deleteProduct } from '../../api/product'
import { getAllCategories } from '../../api/category'
import { getUserList } from '../../api/user'
import { useUserStore } from '../../stores/user'
import { formatDateTime } from '../../utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const isSupplier = computed(() => userStore.userInfo.roleId === 3)
const isUser = computed(() => userStore.userInfo.roleId === 4)
// 管理员和商家可以增删改，供应商只能改自己的，普通用户只能看
const canCreate = computed(() => !isUser.value)
const canEdit = computed(() => !isUser.value)
const canDelete = computed(() => !isUser.value)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  categoryId: undefined,
  status: undefined
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const categoryList = ref([])
const supplierList = ref([])

const uploadHeaders = computed(() => ({
  Authorization: localStorage.getItem('token') || ''
}))

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `/api/file/preview?path=${path}`
}

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add')
const formRef = ref(null)
const submitLoading = ref(false)

const form = reactive({
  id: undefined,
  productName: '',
  categoryId: undefined,
  supplierId: undefined,
  image: '',
  price: 0,
  unit: '',
  description: '',
  status: 1
})

const formRules = {
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }]
}

// 加载商品列表（供应商角色自动过滤自己供应的商品）
const loadData = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (isSupplier.value) {
      params.supplierId = userStore.userInfo.id
    }
    if (isUser.value) {
      params.status = 1
    }
    const res = await getProductList(params)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch {
    console.error('加载商品列表失败')
  } finally {
    loading.value = false
  }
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

// 加载供应商列表（roleId=3 为供应商角色）
const loadSuppliers = async () => {
  try {
    const res = await getUserList({ pageNum: 1, pageSize: 1000, roleId: 3 })
    supplierList.value = res.data.records || res.data.list || []
  } catch {
    console.error('加载供应商列表失败')
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const resetQuery = () => {
  queryParams.keyword = ''
  queryParams.categoryId = undefined
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) { ElMessage.error('只能上传图片文件'); return false }
  if (!isLt5M) { ElMessage.error('图片大小不能超过5MB'); return false }
  return true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.image = response.data.url || response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

const openDialog = (type, row) => {
  dialogType.value = type
  if (type === 'edit' && row) {
    Object.assign(form, {
      id: row.id,
      productName: row.productName,
      categoryId: row.categoryId,
      supplierId: row.supplierId,
      image: row.image || '',
      price: row.price,
      unit: row.unit,
      description: row.description || '',
      status: row.status
    })
  } else {
    Object.assign(form, {
      id: undefined,
      productName: '',
      categoryId: undefined,
      supplierId: isSupplier.value ? userStore.userInfo.id : undefined,
      image: '',
      price: 0,
      unit: '',
      description: '',
      status: 1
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
        await addProduct(form)
        ElMessage.success('新增成功')
      } else {
        await updateProduct(form)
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

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除商品「${row.productName}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteProduct(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadData()
  loadCategories()
  loadSuppliers()
})
</script>
