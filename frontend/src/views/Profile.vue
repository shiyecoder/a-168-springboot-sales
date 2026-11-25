<template>
  <div class="page-container">
    <el-row :gutter="20">
      <!-- 左侧：头像区域 -->
      <el-col :span="8">
        <div class="profile-avatar-card">
          <div class="avatar-section">
            <el-upload
              class="avatar-uploader profile-avatar-uploader"
              action="/api/file/upload"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
            >
              <el-avatar :size="120" :src="avatarUrl" class="profile-avatar">
                <el-icon :size="40"><UserFilled /></el-icon>
              </el-avatar>
              <div class="avatar-overlay">
                <el-icon :size="24" color="#fff"><Camera /></el-icon>
                <span>更换头像</span>
              </div>
            </el-upload>
          </div>
          <h3 class="profile-name">{{ userStore.userInfo.username || '用户' }}</h3>
          <p class="profile-role">{{ userStore.userInfo.roleName || '普通用户' }}</p>
          <el-divider />
          <div class="profile-meta">
            <div class="meta-item">
              <el-icon><Phone /></el-icon>
              <span>{{ userStore.userInfo.phone || '未设置' }}</span>
            </div>
            <div class="meta-item">
              <el-icon><Message /></el-icon>
              <span>{{ userStore.userInfo.email || '未设置' }}</span>
            </div>
            <div class="meta-item">
              <el-icon><Calendar /></el-icon>
              <span>注册时间：{{ formatDateTime(userStore.userInfo.createTime) || '未知' }}</span>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 右侧：信息编辑区域 -->
      <el-col :span="16">
        <div class="profile-info-card">
          <el-tabs v-model="activeTab">
            <!-- 基本信息 -->
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width: 480px; padding: 20px 0;">
                <el-form-item label="用户名">
                  <el-input :model-value="userStore.userInfo.username" disabled />
                </el-form-item>
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="infoForm.realName" placeholder="请输入真实姓名" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="infoLoading" @click="handleUpdateInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 修改密码 -->
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px" style="max-width: 480px; padding: 20px 0;">
                <el-form-item label="旧密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入旧密码" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="pwdLoading" @click="handleUpdatePassword">确认修改</el-button>
                  <el-button @click="resetPwdForm">重 置</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 我的钱包（仅用户角色显示） -->
            <el-tab-pane v-if="isUser" label="我的钱包" name="wallet">
              <div class="wallet-section">
                <div class="wallet-balance-card">
                  <div class="wb-left">
                    <span class="wb-label">账户余额</span>
                    <span class="wb-amount">¥{{ formatBalance }}</span>
                  </div>
                  <el-button type="primary" @click="rechargeDialogVisible = true">充值</el-button>
                </div>
                <!-- 交易记录 -->
                <h4 style="margin: 20px 0 12px">交易记录</h4>
                <el-table :data="balanceLogs" v-loading="logsLoading" stripe border size="small" empty-text="暂无记录">
                  <el-table-column label="类型" min-width="80">
                    <template #default="{ row }">
                      <el-tag :type="logTypeTag(row.type)" size="small">{{ logTypeText(row.type) }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="金额" min-width="120">
                    <template #default="{ row }">
                      <span :class="row.type === 2 ? 'money-out' : 'money-in'">
                        {{ row.type === 2 ? '-' : '+' }}¥{{ Number(row.amount).toFixed(2) }}
                      </span>
                    </template>
                  </el-table-column>
                  <el-table-column label="变动后余额" min-width="120">
                    <template #default="{ row }">¥{{ Number(row.balance).toFixed(2) }}</template>
                  </el-table-column>
                  <el-table-column prop="orderNo" label="关联订单" min-width="160" show-overflow-tooltip>
                    <template #default="{ row }">{{ row.orderNo || '—' }}</template>
                  </el-table-column>
                  <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
                  <el-table-column label="时间" min-width="170">
                    <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
                  </el-table-column>
                </el-table>
                <div class="pagination-wrapper" v-if="logsTotal > 10">
                  <el-pagination
                    v-model:current-page="logsPage"
                    :page-size="10"
                    :total="logsTotal"
                    layout="total, prev, pager, next"
                    @current-change="loadBalanceLogs"
                  />
                </div>
              </div>
            </el-tab-pane>

            <!-- 支付密码（仅用户角色显示） -->
            <el-tab-pane v-if="isUser" label="支付密码" name="payPassword">
              <el-form ref="payPwdFormRef" :model="payPwdForm" :rules="payPwdRules" label-width="100px" style="max-width: 480px; padding: 20px 0;">
                <el-alert
                  v-if="!hasPayPassword"
                  title="您尚未设置支付密码，设置后才能进行支付和充值操作"
                  type="warning"
                  show-icon
                  :closable="false"
                  style="margin-bottom: 20px"
                />
                <el-form-item v-if="hasPayPassword" label="原支付密码" prop="oldPayPassword">
                  <el-input v-model="payPwdForm.oldPayPassword" type="password" placeholder="请输入原支付密码" show-password />
                </el-form-item>
                <el-form-item label="新支付密码" prop="newPayPassword">
                  <el-input v-model="payPwdForm.newPayPassword" type="password" placeholder="请输入6位数字支付密码" show-password maxlength="20" />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPayPassword">
                  <el-input v-model="payPwdForm.confirmPayPassword" type="password" placeholder="请再次输入支付密码" show-password maxlength="20" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="payPwdLoading" @click="handleSetPayPassword">
                    {{ hasPayPassword ? '修改支付密码' : '设置支付密码' }}
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-col>
    </el-row>

    <!-- 充值对话框 -->
    <el-dialog v-model="rechargeDialogVisible" title="账户充值" width="420px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeAmount" :min="1" :max="100000" :precision="2" :step="100" controls-position="right" style="width: 100%" />
        </el-form-item>
        <div class="recharge-quick">
          <el-button v-for="amt in [50, 100, 200, 500, 1000]" :key="amt" size="small" @click="rechargeAmount = amt">¥{{ amt }}</el-button>
        </div>
        <el-form-item label="支付密码">
          <el-input v-model="rechargePayPassword" type="password" placeholder="请输入支付密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="rechargeLoading" :disabled="!rechargeAmount || !rechargePayPassword" @click="handleRecharge">
          确认充值 ¥{{ rechargeAmount ? Number(rechargeAmount).toFixed(2) : '0.00' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { updateUser, updatePassword, updateAvatar, recharge, getBalanceLogs, setPayPassword } from '../api/user'
import { formatDateTime } from '../utils/date'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()

const isUser = computed(() => userStore.userInfo.roleId === 4)
const hasPayPassword = ref(false)

const activeTab = ref('info')

// 根据URL参数切换tab
watch(() => route.query.tab, (tab) => {
  if (tab) activeTab.value = tab
}, { immediate: true })

const uploadHeaders = computed(() => ({
  Authorization: localStorage.getItem('token') || ''
}))

const avatarUrl = computed(() => {
  const avatar = userStore.userInfo.avatar
  if (avatar) {
    return avatar.startsWith('http') ? avatar : `/api/file/preview?path=${avatar}`
  }
  return ''
})

const formatBalance = computed(() => {
  const b = userStore.userInfo.balance
  if (b === null || b === undefined) return '0.00'
  return Number(b).toFixed(2)
})

// ========== 基本信息表单 ==========
const infoFormRef = ref(null)
const infoLoading = ref(false)
const infoForm = reactive({ realName: '', phone: '', email: '' })
const infoRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const initInfoForm = () => {
  const user = userStore.userInfo
  infoForm.realName = user.realName || ''
  infoForm.phone = user.phone || ''
  infoForm.email = user.email || ''
}

const handleUpdateInfo = () => {
  infoFormRef.value.validate(async (valid) => {
    if (!valid) return
    infoLoading.value = true
    try {
      await updateUser({ id: userStore.userInfo.id, ...infoForm })
      ElMessage.success('信息修改成功')
      await userStore.getUserInfo()
      initInfoForm()
    } catch { /* ignore */ }
    finally { infoLoading.value = false }
  })
}

// ========== 修改密码 ==========
const pwdFormRef = ref(null)
const pwdLoading = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validateConfirmPwd = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) callback(new Error('两次输入的密码不一致'))
  else callback()
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPwd, trigger: 'blur' }
  ]
}

const handleUpdatePassword = () => {
  pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    pwdLoading.value = true
    try {
      await updatePassword({ id: userStore.userInfo.id, oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
      ElMessage.success('密码修改成功，请重新登录')
      userStore.logout()
    } catch { /* ignore */ }
    finally { pwdLoading.value = false }
  })
}

const resetPwdForm = () => { pwdForm.oldPassword = ''; pwdForm.newPassword = ''; pwdForm.confirmPassword = '' }

// ========== 头像上传 ==========
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) { ElMessage.error('只能上传图片文件'); return false }
  if (!isLt2M) { ElMessage.error('头像大小不能超过 2MB'); return false }
  return true
}

const handleAvatarSuccess = async (response) => {
  if (response.code === 200) {
    const avatarPath = response.data.url || response.data
    try {
      await updateAvatar({ id: userStore.userInfo.id, avatar: avatarPath })
      userStore.userInfo.avatar = avatarPath
      localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
      ElMessage.success('头像更新成功')
    } catch { ElMessage.error('头像更新失败') }
  } else {
    ElMessage.error(response.msg || '头像上传失败')
  }
}

// ========== 钱包 / 充值 ==========
const balanceLogs = ref([])
const logsLoading = ref(false)
const logsTotal = ref(0)
const logsPage = ref(1)

const rechargeDialogVisible = ref(false)
const rechargeAmount = ref(100)
const rechargePayPassword = ref('')
const rechargeLoading = ref(false)

const logTypeText = (type) => ({ 1: '充值', 2: '消费', 3: '退款' }[type] || '未知')
const logTypeTag = (type) => ({ 1: 'success', 2: 'warning', 3: 'primary' }[type] || 'info')

const loadBalanceLogs = async () => {
  logsLoading.value = true
  try {
    const res = await getBalanceLogs({ pageNum: logsPage.value, pageSize: 10 })
    balanceLogs.value = res.data?.list || []
    logsTotal.value = res.data?.total || 0
  } catch { /* ignore */ }
  finally { logsLoading.value = false }
}

const handleRecharge = async () => {
  if (!rechargeAmount.value || rechargeAmount.value <= 0) { ElMessage.warning('请输入正确的充值金额'); return }
  if (!rechargePayPassword.value) { ElMessage.warning('请输入支付密码'); return }
  rechargeLoading.value = true
  try {
    await recharge({ amount: String(rechargeAmount.value), payPassword: rechargePayPassword.value })
    ElMessage.success('充值成功！')
    rechargeDialogVisible.value = false
    rechargePayPassword.value = ''
    await userStore.getUserInfo()
    loadBalanceLogs()
  } catch { /* ignore */ }
  finally { rechargeLoading.value = false }
}

// ========== 支付密码 ==========
const payPwdFormRef = ref(null)
const payPwdLoading = ref(false)
const payPwdForm = reactive({ oldPayPassword: '', newPayPassword: '', confirmPayPassword: '' })

const validateConfirmPayPwd = (rule, value, callback) => {
  if (value !== payPwdForm.newPayPassword) callback(new Error('两次输入的密码不一致'))
  else callback()
}

const payPwdRules = computed(() => {
  const rules = {
    newPayPassword: [
      { required: true, message: '请输入新支付密码', trigger: 'blur' },
      { min: 6, max: 20, message: '支付密码长度为 6 到 20 个字符', trigger: 'blur' }
    ],
    confirmPayPassword: [
      { required: true, message: '请确认支付密码', trigger: 'blur' },
      { validator: validateConfirmPayPwd, trigger: 'blur' }
    ]
  }
  if (hasPayPassword.value) {
    rules.oldPayPassword = [{ required: true, message: '请输入原支付密码', trigger: 'blur' }]
  }
  return rules
})

const checkPayPasswordSet = async () => {
  try {
    await userStore.getUserInfo()
    hasPayPassword.value = !!userStore.userInfo.hasPayPassword
  } catch { /* ignore */ }
}

const handleSetPayPassword = () => {
  payPwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    payPwdLoading.value = true
    try {
      await setPayPassword({
        id: String(userStore.userInfo.id),
        oldPayPassword: hasPayPassword.value ? payPwdForm.oldPayPassword : '',
        newPayPassword: payPwdForm.newPayPassword
      })
      ElMessage.success(hasPayPassword.value ? '支付密码修改成功' : '支付密码设置成功')
      hasPayPassword.value = true
      payPwdForm.oldPayPassword = ''
      payPwdForm.newPayPassword = ''
      payPwdForm.confirmPayPassword = ''
    } catch { /* ignore */ }
    finally { payPwdLoading.value = false }
  })
}

onMounted(() => {
  initInfoForm()
  if (isUser.value) {
    loadBalanceLogs()
    checkPayPasswordSet()
  }
})
</script>

<style scoped>
.profile-avatar-card {
  background: #ffffff;
  border-radius: 4px;
  padding: 30px 20px;
  text-align: center;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.avatar-section {
  position: relative;
  display: inline-block;
  cursor: pointer;
}

.profile-avatar { border: 3px solid #e4e7ed; }

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  gap: 4px;
}

.avatar-overlay span { color: #fff; font-size: 12px; }
.avatar-section:hover .avatar-overlay { opacity: 1; }

.profile-name { margin-top: 16px; font-size: 20px; font-weight: 600; color: #303133; }
.profile-role { margin-top: 6px; font-size: 14px; color: #909399; }

.profile-meta { text-align: left; padding: 0 10px; }
.meta-item { display: flex; align-items: center; gap: 8px; padding: 8px 0; font-size: 14px; color: #606266; }
.meta-item .el-icon { color: #909399; }

.profile-info-card {
  background: #ffffff;
  border-radius: 4px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  min-height: 420px;
}

.profile-avatar-uploader :deep(.el-upload) { border: none; background: transparent; }

/* 钱包 */
.wallet-balance-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #f6ffed, #d9f7be);
  border-radius: 8px;
  padding: 24px;
}

.wb-label { display: block; font-size: 13px; color: #389e0d; margin-bottom: 4px; }
.wb-amount { font-size: 28px; font-weight: 700; color: #237804; }

.recharge-quick {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.money-in { color: #52c41a; font-weight: 600; }
.money-out { color: #f56c6c; font-weight: 600; }
</style>
