import request from '../utils/request'

export function getReviewList(params) {
  return request({ url: '/review/list', method: 'get', params })
}

export function getReviewStats(productId) {
  return request({ url: '/review/stats', method: 'get', params: { productId } })
}

export function addReview(data) {
  return request({ url: '/review', method: 'post', data })
}
