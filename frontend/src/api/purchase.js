import request from '../utils/request'

// 分页查询采购单列表
export function getPurchaseList(params) {
  return request({ url: '/purchase/list', method: 'get', params })
}

// 根据ID获取采购单详情
export function getPurchaseById(id) {
  return request({ url: `/purchase/${id}`, method: 'get' })
}

// 新增采购单
export function addPurchase(data) {
  return request({ url: '/purchase', method: 'post', data })
}

// 更新采购单
export function updatePurchase(data) {
  return request({ url: '/purchase', method: 'put', data })
}

// 删除采购单
export function deletePurchase(id) {
  return request({ url: `/purchase/${id}`, method: 'delete' })
}

// 更新采购单状态
export function updatePurchaseStatus(data) {
  return request({ url: '/purchase/status', method: 'put', data })
}
