import request from '../utils/request'

export function getRefundList(params) {
  return request({ url: '/refund/list', method: 'get', params })
}

export function getRefundById(id) {
  return request({ url: `/refund/${id}`, method: 'get' })
}

export function applyRefund(data) {
  return request({ url: '/refund', method: 'post', data })
}

export function approveRefund(data) {
  return request({ url: '/refund/approve', method: 'put', data })
}

export function rejectRefund(data) {
  return request({ url: '/refund/reject', method: 'put', data })
}

export function escalateRefund(id) {
  return request({ url: `/refund/escalate/${id}`, method: 'put' })
}
