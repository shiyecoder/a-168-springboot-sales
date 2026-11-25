import request from '../utils/request'

export function getAddressList() {
  return request({ url: '/address/list', method: 'get' })
}

export function getDefaultAddress() {
  return request({ url: '/address/default', method: 'get' })
}

export function addAddress(data) {
  return request({ url: '/address', method: 'post', data })
}

export function updateAddress(data) {
  return request({ url: '/address', method: 'put', data })
}

export function deleteAddress(id) {
  return request({ url: `/address/${id}`, method: 'delete' })
}

export function setDefaultAddress(id) {
  return request({ url: `/address/default/${id}`, method: 'put' })
}
