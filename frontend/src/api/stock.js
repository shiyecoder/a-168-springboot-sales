import request from '../utils/request'

// 分页查询库存列表
export function getStockList(params) {
  return request({ url: '/stock/list', method: 'get', params })
}

// 更新库存信息
export function updateStock(data) {
  return request({ url: '/stock', method: 'put', data })
}

// 获取库存预警列表
export function getWarningList(params) {
  return request({ url: '/stock/warning', method: 'get', params })
}
