<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo-area">
        <el-icon :size="28" color="#2d6a4f"><Grape /></el-icon>
        <span v-show="!isCollapse" class="logo-title">果蔬销售管理</span>
      </div>
      <el-scrollbar>
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          background-color="#faf6f1"
          text-color="#5d4e37"
          active-text-color="#ffffff"
          router
        >
          <template v-for="menu in filteredMenus" :key="menu.id || menu.path">
            <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path || String(menu.id)">
              <template #title>
                <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
                <span>{{ menu.menuName }}</span>
              </template>
              <el-menu-item
                v-for="child in filterVisibleMenus(menu.children)"
                :key="child.id || child.path"
                :index="child.path"
              >
                <el-icon><component :is="getIconComponent(child.icon)" /></el-icon>
                <template #title>{{ child.menuName }}</template>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="menu.path">
              <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
              <template #title>{{ menu.menuName }}</template>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container class="layout-main-container">
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse" :size="22">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <span class="system-title">水果蔬菜销售管理系统</span>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="36" :src="avatarUrl" class="user-avatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.userInfo.realName || userStore.userInfo.username || '用户' }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getMenusByRoleId } from '../api/menu'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const menuList = ref([])
const activeMenu = computed(() => route.path)

const avatarUrl = computed(() => {
  const avatar = userStore.userInfo.avatar
  if (avatar) {
    return avatar.startsWith('http') ? avatar : `/api/file/preview?path=${avatar}`
  }
  return ''
})

const getIconComponent = (iconName) => {
  if (!iconName) return 'Document'
  const iconMap = {
    'House': 'House', 'DataBoard': 'DataBoard', 'Setting': 'Setting',
    'User': 'User', 'UserFilled': 'UserFilled', 'Menu': 'Menu',
    'Files': 'Files', 'Goods': 'Goods', 'Grid': 'Grid',
    'Apple': 'Apple', 'ShoppingCart': 'ShoppingCart', 'List': 'List',
    'Box': 'Box', 'Document': 'Document'
  }
  return iconMap[iconName] || iconName
}

const filterVisibleMenus = (menus) => {
  if (!menus) return []
  return menus.filter(m => m.visible !== 0)
}

const filteredMenus = computed(() => {
  return filterVisibleMenus(menuList.value)
})

const loadMenus = async () => {
  const roleId = userStore.userInfo.roleId
  if (!roleId) return
  try {
    const res = await getMenusByRoleId(roleId)
    if (res.data) {
      menuList.value = res.data
      userStore.setMenus(res.data)
    }
  } catch {
    console.error('加载菜单失败，使用默认菜单')
    menuList.value = getDefaultMenus()
  }
}

const getDefaultMenus = () => {
  return [
    { menuName: '首页概览', path: '/dashboard', icon: 'DataBoard' },
    {
      menuName: '系统管理', path: 'system', icon: 'Setting',
      children: [
        { menuName: '用户管理', path: '/system/user', icon: 'User', visible: 1 },
        { menuName: '角色管理', path: '/system/role', icon: 'UserFilled', visible: 1 },
        { menuName: '菜单管理', path: '/system/menu', icon: 'Menu', visible: 0 }
      ]
    },
    {
      menuName: '商品管理', path: 'product', icon: 'Apple',
      children: [
        { menuName: '商品分类', path: '/product/category', icon: 'Grid', visible: 1 },
        { menuName: '商品列表', path: '/product/list', icon: 'Goods', visible: 1 }
      ]
    },
    { menuName: '采购管理', path: '/purchase/list', icon: 'ShoppingCart' },
    { menuName: '订单管理', path: '/order/list', icon: 'List' },
    { menuName: '库存管理', path: '/stock/list', icon: 'Box' }
  ]
}

const toggleCollapse = () => { isCollapse.value = !isCollapse.value }

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    }).then(() => { userStore.logout() }).catch(() => {})
  }
}

onMounted(() => { loadMenus() })
</script>

<style scoped>
.layout-container {
  height: 100vh;
  width: 100vw;
}

.layout-aside {
  background-color: #faf6f1;
  transition: width 0.3s;
  overflow: hidden;
  border-right: 1px solid #e8ddd0;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  background: linear-gradient(135deg, #f5e6d3, #faf6f1);
  gap: 10px;
  border-bottom: 1px solid #e8ddd0;
}

.logo-title {
  color: #3e2f1c;
  font-size: 16px;
  font-weight: 700;
  white-space: nowrap;
  letter-spacing: 1px;
}

.layout-aside :deep(.el-menu) {
  border-right: none;
}

.layout-aside :deep(.el-menu-item) {
  margin: 3px 10px;
  border-radius: 20px;
  height: 42px;
  line-height: 42px;
}

.layout-aside :deep(.el-sub-menu .el-sub-menu__title) {
  margin: 3px 10px;
  border-radius: 20px;
  height: 42px;
  line-height: 42px;
}

.layout-aside :deep(.el-menu-item.is-active) {
  background-color: #2d6a4f !important;
  color: #fff !important;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(45, 106, 79, 0.25);
}

.layout-aside :deep(.el-menu-item:hover) {
  background-color: #efe6d9 !important;
  color: #2d6a4f !important;
}

.layout-aside :deep(.el-sub-menu__title:hover) {
  background-color: #efe6d9 !important;
  color: #2d6a4f !important;
}

.layout-header {
  height: 70px;
  background: linear-gradient(135deg, #f5e6d3 0%, #fff8f0 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  border-bottom: 1px solid #e8ddd0;
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.collapse-btn {
  cursor: pointer;
  color: #5d4e37;
  transition: color 0.3s;
}

.collapse-btn:hover {
  color: #2d6a4f;
}

.system-title {
  font-size: 17px;
  font-weight: 700;
  color: #3e2f1c;
  letter-spacing: 2px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
  padding: 6px 12px;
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
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-icon {
  color: #9c8b7a;
  font-size: 12px;
}

.layout-main-container {
  flex-direction: column;
  overflow: hidden;
}

.layout-content {
  padding: 16px;
  background: #fefcf9;
  overflow-y: auto;
}
</style>
