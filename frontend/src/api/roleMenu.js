import request from '../utils/request'

// 为角色分配菜单权限
export function assignMenus(data) {
  return request({ url: '/roleMenu/assign', method: 'post', data })
}

// 获取角色已分配的菜单ID列表
export function getMenuIds(roleId) {
  return request({ url: `/roleMenu/${roleId}`, method: 'get' })
}
