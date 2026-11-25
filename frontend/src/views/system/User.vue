<template>
  <!-- 用户管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="用户名/姓名/手机号" clearable style="width: 180px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="queryParams.roleId" placeholder="请选择角色" clearable style="width: 180px">
            <el-option v-for="role in roleList" :key="role.id" :label="role.roleName" :value="role.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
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
        <h3>用户列表</h3>
        <el-button type="primary" @click="openDialog('add')"><el-icon><Plus /></el-icon>新增用户</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" min-width="60" />
        <el-table-column prop="username" label="用户名" min-width="100" />
        <el-table-column prop="realName" label="真实姓名" min-width="100" />
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <el-table-column prop="email" label="邮箱" min-width="150" />
        <el-table-column prop="roleName" label="角色" min-width="100" />
        <el-table-column label="余额" min-width="110">
          <template #default="{ row }">
            <span v-if="row.roleId === 4">¥{{ Number(row.balance || 0).toFixed(2) }}</span>
            <span v-else style="color: #c0c4cc">—</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="正常"
              inactive-text="禁用"
              inline-prompt
              @change="(val) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog('edit', row)">编辑</el-button>
            <el-button v-if="row.roleId === 4" type="success" link size="small" @click="openRechargeDialog(row)">充值</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="dialogType === 'add' ? '新增用户' : '编辑用户'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="dialogType === 'add'">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色" style="width: 100%">
            <el-option v-for="role in roleList" :key="role.id" :label="role.roleName" :value="role.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 管理员充值对话框 -->
    <el-dialog v-model="rechargeVisible" title="管理员充值" width="400px" destroy-on-close>
      <div v-if="rechargeUser" style="margin-bottom: 16px; font-size: 14px; color: #606266;">
        为用户 <b>{{ rechargeUser.username }}</b>（{{ rechargeUser.realName || '—' }}）充值
        <br/>当前余额：¥{{ Number(rechargeUser.balance || 0).toFixed(2) }}
      </div>
      <el-form label-width="80px">
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeAmount" :min="1" :max="100000" :precision="2" :step="100" controls-position="right" style="width: 100%" />
        </el-form-item>
        <div class="recharge-quick-btns">
          <el-button v-for="amt in [50, 100, 200, 500, 1000]" :key="amt" size="small" @click="rechargeAmount = amt">¥{{ amt }}</el-button>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="rechargeVisible = false">取消</el-button>
        <el-button type="primary" :loading="rechargeLoading" :disabled="!rechargeAmount" @click="handleAdminRecharge">
          确认充值 ¥{{ rechargeAmount ? Number(rechargeAmount).toFixed(2) : '0.00' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserList, addUser, updateUser, deleteUser, adminRecharge } from '../../api/user'
import { getAllRoles } from '../../api/role'
import { formatDateTime } from '../../utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: undefined,
  roleId: undefined
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const roleList = ref([])

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add')
const formRef = ref(null)
const submitLoading = ref(false)

const form = reactive({
  id: undefined,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  roleId: undefined,
  status: 1
})

// 表单校验规则
const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

// 加载用户列表
const loadData = async () => {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch {
    console.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

// 加载角色列表（用于下拉选择）
const loadRoles = async () => {
  try {
    const res = await getAllRoles()
    roleList.value = res.data || []
  } catch {
    console.error('加载角色列表失败')
  }
}

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

// 重置查询
const resetQuery = () => {
  queryParams.keyword = ''
  queryParams.status = undefined
  queryParams.roleId = undefined
  queryParams.pageNum = 1
  loadData()
}

// 打开对话框
const openDialog = (type, row) => {
  dialogType.value = type
  if (type === 'edit' && row) {
    Object.assign(form, {
      id: row.id,
      username: row.username,
      password: '',
      realName: row.realName,
      phone: row.phone,
      email: row.email,
      roleId: row.roleId,
      status: row.status
    })
  } else {
    Object.assign(form, {
      id: undefined,
      username: '',
      password: '',
      realName: '',
      phone: '',
      email: '',
      roleId: undefined,
      status: 1
    })
  }
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (dialogType.value === 'add') {
        await addUser(form)
        ElMessage.success('新增成功')
      } else {
        await updateUser(form)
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

// 快捷切换用户状态
const handleStatusChange = async (row, val) => {
  try {
    await updateUser({ id: row.id, status: val })
    ElMessage.success(val === 1 ? '已启用' : '已禁用')
  } catch {
    // 回滚开关状态
    row.status = val === 1 ? 0 : 1
    console.error('状态更新失败')
  }
}

// 删除用户
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除用户「${row.username}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

// ========== 管理员充值 ==========
const rechargeVisible = ref(false)
const rechargeUser = ref(null)
const rechargeAmount = ref(100)
const rechargeLoading = ref(false)

const openRechargeDialog = (row) => {
  rechargeUser.value = row
  rechargeAmount.value = 100
  rechargeVisible.value = true
}

const handleAdminRecharge = async () => {
  if (!rechargeAmount.value || rechargeAmount.value <= 0) {
    ElMessage.warning('请输入正确的充值金额')
    return
  }
  rechargeLoading.value = true
  try {
    await adminRecharge({ userId: String(rechargeUser.value.id), amount: String(rechargeAmount.value) })
    ElMessage.success(`已成功为用户「${rechargeUser.value.username}」充值 ¥${Number(rechargeAmount.value).toFixed(2)}`)
    rechargeVisible.value = false
    loadData()
  } catch {
    console.error('充值失败')
  } finally {
    rechargeLoading.value = false
  }
}

onMounted(() => {
  loadData()
  loadRoles()
})
</script>

<style scoped>
.recharge-quick-btns {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
</style>
