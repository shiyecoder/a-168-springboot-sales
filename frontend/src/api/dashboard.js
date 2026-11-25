import request from '../utils/request'

// 获取今日统计数据（订单数、销售额、商品数、库存预警数）
export function getTodayStats() {
  return request({ url: '/dashboard/todayStats', method: 'get' })
}

// 获取销售额趋势图表数据
export function getSalesChart() {
  return request({ url: '/dashboard/salesChart', method: 'get' })
}

// 获取订单数量趋势图表数据
export function getOrderChart() {
  return request({ url: '/dashboard/orderChart', method: 'get' })
}

// 获取商品分类销售占比图表数据
export function getCategoryChart() {
  return request({ url: '/dashboard/categoryChart', method: 'get' })
}

// 获取库存预警统计图表数据
export function getStockWarningChart() {
  return request({ url: '/dashboard/stockWarningChart', method: 'get' })
}

// 获取采购金额趋势图表数据
export function getPurchaseChart() {
  return request({ url: '/dashboard/purchaseChart', method: 'get' })
}

// 获取用户增长趋势图表数据
export function getUserGrowthChart() {
  return request({ url: '/dashboard/userGrowthChart', method: 'get' })
}
