import request from '../utils/request'

// 用户登录
export function login(data) {
  return request({ url: '/user/login', method: 'post', data })
}

// 用户注册
export function register(data) {
  return request({ url: '/user/register', method: 'post', data })
}

// 获取当前登录用户信息
export function getUserInfo() {
  return request({ url: '/user/info', method: 'get' })
}

// 分页查询用户列表
export function getUserList(params) {
  return request({ url: '/user/list', method: 'get', params })
}

// 新增用户
export function addUser(data) {
  return request({ url: '/user', method: 'post', data })
}

// 更新用户信息
export function updateUser(data) {
  return request({ url: '/user', method: 'put', data })
}

// 删除用户
export function deleteUser(id) {
  return request({ url: `/user/${id}`, method: 'delete' })
}

// 修改密码
export function updatePassword(data) {
  return request({ url: '/user/password', method: 'put', data })
}

// 更新用户头像
export function updateAvatar(data) {
  return request({ url: '/user/avatar', method: 'put', data })
}

// 用户自助充值
export function recharge(data) {
  return request({ url: '/user/recharge', method: 'post', data })
}

// 管理员给用户充值
export function adminRecharge(data) {
  return request({ url: '/user/adminRecharge', method: 'post', data })
}

// 设置/修改支付密码
export function setPayPassword(data) {
  return request({ url: '/user/payPassword', method: 'put', data })
}

// 查询余额流水
export function getBalanceLogs(params) {
  return request({ url: '/user/balanceLogs', method: 'get', params })
}
