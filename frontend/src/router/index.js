import { createRouter, createWebHistory } from 'vue-router'

import Layout from '../layout/Layout.vue'
import UserLayout from '../layout/UserLayout.vue'

const publicRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  }
]

// 管理后台路由（管理员、商家、供应商）
const adminRoutes = {
  path: '/',
  component: Layout,
  redirect: '/dashboard',
  children: [
    {
      path: 'dashboard',
      name: 'AdminDashboard',
      component: () => import('../views/Dashboard.vue'),
      meta: { title: '首页概览' }
    },
    {
      path: 'profile',
      name: 'AdminProfile',
      component: () => import('../views/Profile.vue'),
      meta: { title: '个人信息' }
    },
    {
      path: 'system/user',
      name: 'User',
      component: () => import('../views/system/User.vue'),
      meta: { title: '用户管理' }
    },
    {
      path: 'system/role',
      name: 'Role',
      component: () => import('../views/system/Role.vue'),
      meta: { title: '角色管理' }
    },
    {
      path: 'system/menu',
      name: 'Menu',
      component: () => import('../views/system/Menu.vue'),
      meta: { title: '菜单管理' }
    },
    {
      path: 'product/category',
      name: 'Category',
      component: () => import('../views/product/Category.vue'),
      meta: { title: '商品分类' }
    },
    {
      path: 'product/list',
      name: 'AdminProductList',
      component: () => import('../views/product/ProductList.vue'),
      meta: { title: '商品列表' }
    },
    {
      path: 'product/detail/:id',
      name: 'AdminProductDetail',
      component: () => import('../views/product/ProductDetail.vue'),
      meta: { title: '商品详情' }
    },
    {
      path: 'purchase/list',
      name: 'PurchaseList',
      component: () => import('../views/purchase/PurchaseList.vue'),
      meta: { title: '采购管理' }
    },
    {
      path: 'order/list',
      name: 'AdminOrderList',
      component: () => import('../views/order/OrderList.vue'),
      meta: { title: '订单管理' }
    },
    {
      path: 'stock/list',
      name: 'StockList',
      component: () => import('../views/stock/StockList.vue'),
      meta: { title: '库存管理' }
    },
    {
      path: 'refund/list',
      name: 'AdminRefundList',
      component: () => import('../views/refund/RefundList.vue'),
      meta: { title: '退款管理' }
    },
    {
      path: 'address/list',
      name: 'AdminAddressList',
      component: () => import('../views/address/AddressList.vue'),
      meta: { title: '地址管理' }
    }
  ]
}

// 用户端路由（普通用户 roleId=4）
const userRoutes = {
  path: '/u',
  component: UserLayout,
  redirect: '/u/dashboard',
  children: [
    {
      path: 'dashboard',
      name: 'UserDashboard',
      component: () => import('../views/user/UserDashboard.vue'),
      meta: { title: '首页' }
    },
    {
      path: 'order',
      name: 'UserOrderList',
      component: () => import('../views/order/OrderList.vue'),
      meta: { title: '我的订单' }
    },
    {
      path: 'product/:id',
      name: 'ProductDetail',
      component: () => import('../views/product/ProductDetail.vue'),
      meta: { title: '商品详情' }
    },
    {
      path: 'cart',
      name: 'UserCart',
      component: () => import('../views/cart/CartPage.vue'),
      meta: { title: '购物车' }
    },
    {
      path: 'address',
      name: 'UserAddress',
      component: () => import('../views/address/AddressList.vue'),
      meta: { title: '地址管理' }
    },
    {
      path: 'refund',
      name: 'UserRefund',
      component: () => import('../views/refund/RefundList.vue'),
      meta: { title: '我的退款' }
    },
    {
      path: 'profile',
      name: 'UserProfile',
      component: () => import('../views/Profile.vue'),
      meta: { title: '个人中心' }
    }
  ]
}

const router = createRouter({
  history: createWebHistory(),
  routes: [...publicRoutes, adminRoutes, userRoutes]
})

// 用户角色路径映射：管理端路径 → 用户端路径
const userPathMap = {
  '/dashboard': '/u/dashboard',
  '/profile': '/u/profile',
  '/product/list': '/u/dashboard',
  '/order/list': '/u/order',
  '/refund/list': '/u/refund',
  '/address/list': '/u/address'
}

const adminPathMap = {
  '/u/dashboard': '/dashboard',
  '/u/profile': '/profile',
  '/u/order': '/order/list',
  '/u/refund': '/refund/list',
  '/u/address': '/address/list'
}

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 水果蔬菜销售管理系统` : '水果蔬菜销售管理系统'

  const token = localStorage.getItem('token')

  if (to.path === '/login' || to.path === '/register') {
    if (token) {
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      next(userInfo.roleId === 4 ? '/u/dashboard' : '/dashboard')
    } else {
      next()
    }
    return
  }

  if (!token) {
    next('/login')
    return
  }

  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  const roleId = userInfo.roleId

  if (roleId === 4) {
    // 普通用户访问管理端路径时重定向到用户端
    const userPath = userPathMap[to.path]
    if (userPath) {
      next({ path: userPath, query: to.query, replace: true })
      return
    }
    // 用户不能访问不在映射中的管理端路径
    if (!to.path.startsWith('/u/') && to.path !== '/') {
      next('/u/dashboard')
      return
    }
  } else {
    // 非用户角色访问用户端路径时重定向到管理端
    const aPath = adminPathMap[to.path]
    if (aPath) {
      next({ path: aPath, query: to.query, replace: true })
      return
    }
    if (to.path.startsWith('/u/')) {
      next('/dashboard')
      return
    }
  }

  next()
})

export default router
