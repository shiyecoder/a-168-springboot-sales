<template>
  <div class="login-page">
    <div class="login-right">
      <div class="form-wrapper">
        <div class="form-brand">
          <el-icon :size="36" color="#2d6a4f"><Grape /></el-icon>
          <h2 class="form-title">水果蔬菜销售管理系统</h2>
          <p class="form-hint">新鲜直达 · 品质保障 · 高效管理</p>
        </div>
        <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" size="large" hide-required-asterisk>
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
              clearable
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="submit-btn" :loading="loading" @click="handleLogin">
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="form-footer">
          <span>还没有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/register')">立即注册</el-link>
        </div>
      </div>
      <p class="copyright">© 2026 水果蔬菜销售管理系统</p>
    </div>
    <div class="login-left">
      <div class="brand-area">
        <h1 class="brand-title">鲜果蔬菜</h1>
        <p class="brand-desc">来自田园的新鲜滋味</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await userStore.login(loginForm)
      await userStore.getUserInfo()
      ElMessage.success('登录成功')
      const isUserRole = userStore.userInfo.roleId === 4
      router.push(isUserRole ? '/u/dashboard' : '/dashboard')
    } catch (error) {
      console.error('登录失败:', error)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  overflow: hidden;
}

.login-right {
  width: 480px;
  flex-shrink: 0;
  background: #fefcf9;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
}

.form-wrapper {
  width: 100%;
  max-width: 360px;
}

.form-brand {
  text-align: center;
  margin-bottom: 36px;
}

.form-title {
  font-size: 22px;
  font-weight: 700;
  color: #3e2f1c;
  margin: 12px 0 6px;
  letter-spacing: 2px;
}

.form-hint {
  font-size: 13px;
  color: #9c8b7a;
  letter-spacing: 3px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  letter-spacing: 6px;
  border-radius: 22px;
  background: #2d6a4f;
  border-color: #2d6a4f;
}

.submit-btn:hover,
.submit-btn:focus {
  background: #3a8764;
  border-color: #3a8764;
}

.form-footer {
  text-align: center;
  font-size: 14px;
  color: #9c8b7a;
  margin-top: 8px;
}

.form-footer .el-link {
  font-size: 14px;
  color: #2d6a4f;
}

.copyright {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: #c4b5a5;
}

:deep(.el-input__wrapper) {
  border-radius: 22px;
  padding: 4px 16px;
  box-shadow: 0 0 0 1px #e8ddd0 inset;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #d4a574 inset;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #2d6a4f inset;
}

:deep(.el-form-item) {
  margin-bottom: 22px;
}

.login-left {
  flex: 1;
  background: url('../assets/login-bg.jpg') center / cover no-repeat;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 60px;
}

.login-left::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to top,
    rgba(45, 106, 79, 0.6) 0%,
    rgba(62, 47, 28, 0.2) 50%,
    rgba(0, 0, 0, 0.05) 100%
  );
}

.brand-area {
  position: relative;
  z-index: 1;
}

.brand-title {
  font-size: 36px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 10px;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
  letter-spacing: 4px;
}

.brand-desc {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 4px;
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.3);
}

@media (max-width: 860px) {
  .login-left {
    display: none;
  }
  .login-right {
    width: 100%;
  }
}
</style>
