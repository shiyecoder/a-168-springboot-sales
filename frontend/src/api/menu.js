import request from '../utils/request'

// 获取菜单列表（树形结构）
export function getMenuList() {
  return request({ url: '/menu/list', method: 'get' })
}

// 根据角色ID获取菜单
export function getMenusByRoleId(roleId) {
  return request({ url: `/menu/role/${roleId}`, method: 'get' })
}

// 新增菜单
export function addMenu(data) {
  return request({ url: '/menu', method: 'post', data })
}

// 更新菜单
export function updateMenu(data) {
  return request({ url: '/menu', method: 'put', data })
}

// 删除菜单
export function deleteMenu(id) {
  return request({ url: `/menu/${id}`, method: 'delete' })
}
