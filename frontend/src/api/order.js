import request from '../utils/request'

// 分页查询订单列表
export function getOrderList(params) {
  return request({ url: '/order/list', method: 'get', params })
}

// 根据ID获取订单详情
export function getOrderById(id) {
  return request({ url: `/order/${id}`, method: 'get' })
}

// 新增订单
export function addOrder(data) {
  return request({ url: '/order', method: 'post', data })
}

// 更新订单
export function updateOrder(data) {
  return request({ url: '/order', method: 'put', data })
}

// 删除订单
export function deleteOrder(id) {
  return request({ url: `/order/${id}`, method: 'delete' })
}

// 更新订单状态
export function updateOrderStatus(data) {
  return request({ url: '/order/status', method: 'put', data })
}

// 用户余额支付订单
export function payOrder(data) {
  return request({ url: '/order/pay', method: 'post', data })
}
