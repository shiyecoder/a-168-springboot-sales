<template>
  <div class="address-page">
    <div class="page-header">
      <h2 class="page-title">地址管理</h2>
      <el-button type="primary" @click="openDialog('add')">
        <el-icon><Plus /></el-icon>新增地址
      </el-button>
    </div>

    <div v-loading="loading" class="address-grid">
      <el-empty v-if="!loading && addressList.length === 0" description="暂无收货地址，请添加" />
      <el-row :gutter="20">
        <el-col v-for="item in addressList" :key="item.id" :xs="24" :sm="12" :md="8" style="margin-bottom: 20px">
          <div class="address-card" :class="{ 'is-default': item.isDefault === 1 }">
            <div class="card-body">
              <div class="card-top">
                <span class="contact-name">{{ item.contactName }}</span>
                <span class="contact-phone">{{ item.phone }}</span>
                <el-tag v-if="item.isDefault === 1" type="success" size="small" effect="dark" class="default-badge">默认</el-tag>
              </div>
              <div class="card-address">
                {{ buildFullAddress(item) }}
              </div>
            </div>
            <div class="card-actions">
              <el-button type="primary" link size="small" @click="openDialog('edit', item)">编辑</el-button>
              <el-button type="danger" link size="small" @click="handleDelete(item)">删除</el-button>
              <el-button v-if="item.isDefault !== 1" type="success" link size="small" @click="handleSetDefault(item)">设为默认</el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogType === 'add' ? '新增地址' : '编辑地址'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="省份" prop="province" label-width="60px">
              <el-input v-model="form.province" placeholder="省份" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市" prop="city" label-width="60px">
              <el-input v-model="form.city" placeholder="城市" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区县" prop="district" label-width="60px">
              <el-input v-model="form.district" placeholder="区县" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="form.detailAddress" type="textarea" :rows="2" placeholder="请输入详细地址（街道、门牌号等）" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-checkbox v-model="form.isDefault" :true-value="1" :false-value="0">默认收货地址</el-checkbox>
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
import { ref, reactive, onMounted } from 'vue'
import { getAddressList, addAddress, updateAddress, deleteAddress, setDefaultAddress } from '../../api/address'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const addressList = ref([])

const dialogVisible = ref(false)
const dialogType = ref('add')
const formRef = ref(null)
const submitLoading = ref(false)

const form = reactive({
  id: undefined,
  contactName: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 0
})

const formRules = {
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的11位手机号', trigger: 'blur' }
  ],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const buildFullAddress = (item) => {
  return [item.province, item.city, item.district, item.detailAddress].filter(Boolean).join('')
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAddressList()
    addressList.value = res.data || []
  } catch {
    console.error('加载地址列表失败')
  } finally {
    loading.value = false
  }
}

const openDialog = (type, row) => {
  dialogType.value = type
  if (type === 'edit' && row) {
    Object.assign(form, {
      id: row.id,
      contactName: row.contactName,
      phone: row.phone,
      province: row.province || '',
      city: row.city || '',
      district: row.district || '',
      detailAddress: row.detailAddress || '',
      isDefault: row.isDefault || 0
    })
  } else {
    Object.assign(form, {
      id: undefined,
      contactName: '',
      phone: '',
      province: '',
      city: '',
      district: '',
      detailAddress: '',
      isDefault: 0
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
        await addAddress({ ...form })
        ElMessage.success('新增地址成功')
      } else {
        await updateAddress({ ...form })
        ElMessage.success('更新地址成功')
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
  ElMessageBox.confirm(`确定要删除联系人「${row.contactName}」的地址吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteAddress(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleSetDefault = (row) => {
  ElMessageBox.confirm(`确定将「${row.contactName}」的地址设为默认地址吗？`, '设为默认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    await setDefaultAddress(row.id)
    ElMessage.success('设置默认地址成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => loadData())
</script>

<style scoped>
.address-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #2d6a4f;
}

.address-grid {
  min-height: 200px;
}

.address-card {
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  border: 2px solid transparent;
  transition: all 0.3s ease;
  overflow: hidden;
}

.address-card:hover {
  box-shadow: 0 4px 20px rgba(45, 106, 79, 0.12);
  transform: translateY(-2px);
}

.address-card.is-default {
  border-color: #2d6a4f;
}

.card-body {
  padding: 20px;
}

.card-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.contact-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.contact-phone {
  font-size: 14px;
  color: #909399;
}

.default-badge {
  margin-left: auto;
}

.card-address {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  word-break: break-all;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 10px 20px;
  border-top: 1px solid #f0f0f0;
  background: #fafafa;
}
</style>
