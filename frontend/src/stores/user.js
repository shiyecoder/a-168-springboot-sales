import { defineStore } from 'pinia'
import { login as loginApi, getUserInfo as getUserInfoApi } from '../api/user'
import { getMenusByRoleId } from '../api/menu'
import router from '../router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
    menus: []
  }),

  getters: {
    isUser: (state) => state.userInfo.roleId === 4,
    isAdmin: (state) => state.userInfo.roleId === 1,
    isMerchant: (state) => state.userInfo.roleId === 2,
    isSupplier: (state) => state.userInfo.roleId === 3
  },

  actions: {
    async login(loginForm) {
      const res = await loginApi(loginForm)
      this.token = res.data.token || res.data
      localStorage.setItem('token', this.token)
      if (res.data.user) {
        this.userInfo = res.data.user
        localStorage.setItem('userInfo', JSON.stringify(res.data.user))
      }
      return res
    },

    async getUserInfo() {
      const res = await getUserInfoApi()
      this.userInfo = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      return res
    },

    updateBalance(balance) {
      this.userInfo.balance = balance
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    },

    setMenus(menus) {
      this.menus = menus
    },

    logout() {
      this.token = ''
      this.userInfo = {}
      this.menus = []
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
    }
  }
})
