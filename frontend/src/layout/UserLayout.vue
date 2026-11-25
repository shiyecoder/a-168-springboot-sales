<template>
  <el-container class="user-layout">
    <el-header class="user-header">
      <div class="header-inner">
        <div class="header-left">
          <el-icon :size="26" color="#2d6a4f"><Grape /></el-icon>
          <span class="brand-name">鲜果蔬菜</span>
          <el-menu
            :default-active="activeMenu"
            mode="horizontal"
            :ellipsis="false"
            router
            class="top-menu"
          >
            <el-menu-item index="/u/dashboard">
              <el-icon><House /></el-icon>首页
            </el-menu-item>
            <el-menu-item index="/u/order">
              <el-icon><List /></el-icon>我的订单
            </el-menu-item>
            <el-menu-item index="/u/refund">
              <el-icon><RefreshLeft /></el-icon>退款售后
            </el-menu-item>
            <el-menu-item index="/u/address">
              <el-icon><Location /></el-icon>地址管理
            </el-menu-item>
          </el-menu>
        </div>
        <div class="header-right">
          <div class="cart-icon-wrapper" @click="$router.push('/u/cart')">
            <el-badge :value="cartCount" :hidden="cartCount === 0" :max="99">
              <el-icon :size="22" color="#3e2f1c"><ShoppingCart /></el-icon>
            </el-badge>
          </div>
          <div class="balance-display" @click="$router.push('/u/profile?tab=wallet')">
            <el-icon :size="16"><Wallet /></el-icon>
            <span class="balance-label">余额</span>
            <span class="balance-value">¥{{ formatBalance }}</span>
          </div>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
                <el-icon :size="16"><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.userInfo.realName || userStore.userInfo.username || '用户' }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="wallet">
                  <el-icon><Wallet /></el-icon>我的钱包
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    <el-main class="user-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getCartCount } from '../api/cart'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const cartCount = ref(0)
const loadCartCount = async () => {
  try {
    const res = await getCartCount()
    cartCount.value = res.data || 0
  } catch { cartCount.value = 0 }
}
onMounted(() => { loadCartCount() })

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

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/u/profile')
  } else if (command === 'wallet') {
    router.push('/u/profile?tab=wallet')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    }).then(() => { userStore.logout() }).catch(() => {})
  }
}
</script>

<style scoped>
.user-layout {
  height: 100vh;
  width: 100vw;
  flex-direction: column;
}

.user-header {
  height: 64px;
  background: linear-gradient(135deg, #f5e6d3, #fff8f0);
  border-bottom: 1px solid #e8ddd0;
  padding: 0;
  z-index: 100;
  position: sticky;
  top: 0;
}

.header-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-name {
  font-size: 18px;
  font-weight: 700;
  color: #3e2f1c;
  margin-right: 16px;
  white-space: nowrap;
  letter-spacing: 2px;
}

.top-menu {
  border-bottom: none !important;
  background: transparent !important;
}

.top-menu .el-menu-item {
  font-size: 15px;
  height: 64px;
  line-height: 64px;
}

:deep(.top-menu .el-menu-item.is-active) {
  color: #2d6a4f !important;
  border-bottom-color: #2d6a4f !important;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.cart-icon-wrapper {
  cursor: pointer;
  padding: 6px;
  border-radius: 50%;
  transition: background 0.3s;
}

.cart-icon-wrapper:hover {
  background: rgba(212, 165, 116, 0.15);
}

.balance-display {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 14px;
  background: linear-gradient(135deg, #e0f2e7, #c4e4cf);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.balance-display:hover {
  box-shadow: 0 2px 8px rgba(45, 106, 79, 0.2);
}

.balance-label {
  font-size: 12px;
  color: #2d6a4f;
}

.balance-value {
  font-size: 14px;
  font-weight: 700;
  color: #1e5038;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 6px;
  padding: 4px 10px;
  border-radius: 20px;
  transition: background 0.3s;
}

.user-info:hover {
  background: rgba(212, 165, 116, 0.15);
}

.user-avatar {
  border: 2px solid #d4a574;
}

.username {
  font-size: 14px;
  color: #3e2f1c;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-icon {
  color: #9c8b7a;
  font-size: 12px;
}

.user-main {
  padding: 0;
  background: #fefcf9;
  overflow-y: auto;
}
</style>
