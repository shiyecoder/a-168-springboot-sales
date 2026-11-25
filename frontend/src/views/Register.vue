<template>
  <div class="register-page">
    <div class="register-left">
      <div class="brand-area">
        <h1 class="brand-title">水果蔬菜销售管理系统</h1>
        <p class="brand-desc">新鲜直达 · 品质保障 · 高效管理</p>
      </div>
    </div>
    <div class="register-right">
      <div class="form-wrapper">
        <h2 class="form-title">注册账号</h2>
        <p class="form-hint">请填写以下信息完成注册</p>
        <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-width="0" size="large" hide-required-asterisk>
          <el-form-item prop="username">
            <el-input v-model="registerForm.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password clearable />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码" :prefix-icon="Lock" show-password clearable />
          </el-form-item>
          <el-form-item prop="realName">
            <el-input v-model="registerForm.realName" placeholder="请输入真实姓名" :prefix-icon="Postcard" clearable />
          </el-form-item>
          <el-form-item prop="phone">
            <el-input v-model="registerForm.phone" placeholder="请输入手机号" :prefix-icon="Phone" clearable />
          </el-form-item>
          <el-form-item prop="email">
            <el-input v-model="registerForm.email" placeholder="请输入邮箱" :prefix-icon="Message" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">
              注 册
            </el-button>
          </el-form-item>
        </el-form>
        <div class="form-footer">
          <span>已有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/login')">返回登录</el-link>
        </div>
      </div>
      <p class="copyright">© 2026 水果蔬菜销售管理系统</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/user'
import { User, Lock, Postcard, Phone, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: '',
  email: '',
  roleId: 4
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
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

const handleRegister = () => {
  registerFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await register(registerForm)
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (error) {
      console.error('注册失败:', error)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  overflow: hidden;
}

/* ====== 左侧背景图区域 ====== */
.register-left {
  flex: 1;
  background: url('../assets/login-bg.jpg') center / cover no-repeat;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 60px;
}

.register-left::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to top,
    rgba(0, 0, 0, 0.55) 0%,
    rgba(0, 0, 0, 0.15) 50%,
    rgba(0, 0, 0, 0.05) 100%
  );
}

.brand-area {
  position: relative;
  z-index: 1;
}

.brand-title {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 10px;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
}

.brand-desc {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 4px;
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.3);
}

/* ====== 右侧表单区域 ====== */
.register-right {
  width: 460px;
  flex-shrink: 0;
  background: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px 40px;
  position: relative;
  overflow-y: auto;
}

.form-wrapper {
  width: 100%;
  max-width: 360px;
}

.form-title {
  font-size: 26px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 8px;
}

.form-hint {
  font-size: 14px;
  color: #86909c;
  margin-bottom: 28px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  letter-spacing: 6px;
  border-radius: 6px;
  background: #3b7d3c;
  border-color: #3b7d3c;
}

.submit-btn:hover,
.submit-btn:focus {
  background: #4a9a4b;
  border-color: #4a9a4b;
}

.form-footer {
  text-align: center;
  font-size: 14px;
  color: #86909c;
  margin-top: 4px;
}

.form-footer .el-link {
  font-size: 14px;
  color: #3b7d3c;
}

.copyright {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: #c0c4cc;
}

/* ====== Element 覆写 ====== */
:deep(.el-input__wrapper) {
  border-radius: 6px;
  padding: 4px 12px;
}

:deep(.el-form-item) {
  margin-bottom: 18px;
}

/* ====== 响应式 ====== */
@media (max-width: 860px) {
  .register-left {
    display: none;
  }
  .register-right {
    width: 100%;
  }
}
</style>
