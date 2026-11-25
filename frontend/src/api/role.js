import request from '../utils/request'

// 分页查询角色列表
export function getRoleList(params) {
  return request({ url: '/role/list', method: 'get', params })
}

// 获取所有角色（不分页，用于下拉选择）
export function getAllRoles() {
  return request({ url: '/role/all', method: 'get' })
}

// 新增角色
export function addRole(data) {
  return request({ url: '/role', method: 'post', data })
}

// 更新角色
export function updateRole(data) {
  return request({ url: '/role', method: 'put', data })
}

// 删除角色
export function deleteRole(id) {
  return request({ url: `/role/${id}`, method: 'delete' })
}
