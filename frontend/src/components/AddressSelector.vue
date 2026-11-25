<template>
  <el-dialog
    :model-value="modelValue"
    title="选择收货地址"
    width="600px"
    destroy-on-close
    @update:model-value="emit('update:modelValue', $event)"
    @open="onDialogOpen"
  >
    <div v-loading="loading" class="selector-body">
      <el-empty v-if="!loading && addressList.length === 0" description="暂无收货地址" />
      <el-radio-group v-model="selectedId" class="address-radio-group">
        <div
          v-for="item in addressList"
          :key="item.id"
          class="selector-card"
          :class="{ 'is-selected': selectedId === item.id }"
          @click="selectedId = item.id"
        >
          <el-radio :value="item.id" class="card-radio" />
          <div class="card-info">
            <div class="card-top">
              <span class="contact-name">{{ item.contactName }}</span>
              <span class="contact-phone">{{ item.phone }}</span>
              <el-tag v-if="item.isDefault === 1" type="success" size="small" effect="dark">默认</el-tag>
            </div>
            <div class="card-address">{{ buildFullAddress(item) }}</div>
          </div>
        </div>
      </el-radio-group>

      <div class="add-section">
        <el-button v-if="!showAddForm" type="primary" link @click="showAddForm = true">
          <el-icon><Plus /></el-icon>新增地址
        </el-button>
        <div v-else class="inline-add-form">
          <el-form ref="addFormRef" :model="addForm" :rules="addFormRules" label-width="80px" size="default">
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="联系人" prop="contactName">
                  <el-input v-model="addForm.contactName" placeholder="联系人姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="addForm.phone" placeholder="手机号" maxlength="11" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="12">
              <el-col :span="8">
                <el-form-item label="省份" label-width="50px">
                  <el-input v-model="addForm.province" placeholder="省份" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="城市" label-width="50px">
                  <el-input v-model="addForm.city" placeholder="城市" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="区县" label-width="50px">
                  <el-input v-model="addForm.district" placeholder="区县" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="详细地址" prop="detailAddress">
              <el-input v-model="addForm.detailAddress" placeholder="街道、门牌号等" />
            </el-form-item>
            <div class="inline-form-actions">
              <el-button size="small" @click="showAddForm = false">取消</el-button>
              <el-button type="primary" size="small" :loading="addLoading" @click="handleAddAddress">保存地址</el-button>
            </div>
          </el-form>
        </div>
      </div>
    </div>

    <template #footer>
      <el-button @click="emit('update:modelValue', false)">取 消</el-button>
      <el-button type="primary" :disabled="!selectedId" @click="handleConfirm">确 定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { getAddressList, addAddress } from '../api/address'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  selectedAddress: { type: Object, default: () => null }
})

const emit = defineEmits(['update:modelValue', 'select'])

const loading = ref(false)
const addressList = ref([])
const selectedId = ref(null)

const showAddForm = ref(false)
const addLoading = ref(false)
const addFormRef = ref(null)

const addForm = reactive({
  contactName: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 0
})

const addFormRules = {
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的11位手机号', trigger: 'blur' }
  ],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const buildFullAddress = (item) => {
  return [item.province, item.city, item.district, item.detailAddress].filter(Boolean).join('')
}

const loadAddresses = async () => {
  loading.value = true
  try {
    const res = await getAddressList()
    addressList.value = res.data || []
    preselectAddress()
  } catch {
    console.error('加载地址列表失败')
  } finally {
    loading.value = false
  }
}

const preselectAddress = () => {
  if (props.selectedAddress?.id) {
    selectedId.value = props.selectedAddress.id
    return
  }
  const defaultAddr = addressList.value.find(a => a.isDefault === 1)
  if (defaultAddr) {
    selectedId.value = defaultAddr.id
  } else if (addressList.value.length > 0) {
    selectedId.value = addressList.value[0].id
  }
}

const onDialogOpen = () => {
  showAddForm.value = false
  loadAddresses()
}

const resetAddForm = () => {
  Object.assign(addForm, {
    contactName: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    isDefault: 0
  })
}

const handleAddAddress = () => {
  addFormRef.value.validate(async (valid) => {
    if (!valid) return
    addLoading.value = true
    try {
      await addAddress({ ...addForm })
      ElMessage.success('新增地址成功')
      resetAddForm()
      showAddForm.value = false
      await loadAddresses()
    } catch {
      console.error('新增地址失败')
    } finally {
      addLoading.value = false
    }
  })
}

const handleConfirm = () => {
  const addr = addressList.value.find(a => a.id === selectedId.value)
  if (!addr) {
    ElMessage.warning('请选择一个收货地址')
    return
  }
  const result = {
    ...addr,
    fullAddress: buildFullAddress(addr)
  }
  emit('select', result)
  emit('update:modelValue', false)
}

watch(() => props.selectedAddress, () => {
  if (props.modelValue && addressList.value.length > 0) {
    preselectAddress()
  }
})
</script>

<style scoped>
.selector-body {
  min-height: 120px;
  max-height: 480px;
  overflow-y: auto;
}

.address-radio-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
}

.selector-card {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 16px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.25s ease;
  background: #fff;
}

.selector-card:hover {
  border-color: #2d6a4f;
  background: #f0faf4;
}

.selector-card.is-selected {
  border-color: #2d6a4f;
  background: #f0faf4;
}

.card-radio {
  margin-top: 2px;
  flex-shrink: 0;
}

.card-info {
  flex: 1;
  min-width: 0;
}

.card-top {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.contact-name {
  font-weight: 600;
  font-size: 15px;
  color: #303133;
}

.contact-phone {
  font-size: 13px;
  color: #909399;
}

.card-address {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  word-break: break-all;
}

.add-section {
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px dashed #dcdfe6;
}

.inline-add-form {
  margin-top: 12px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
}

.inline-form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 4px;
}
</style>
