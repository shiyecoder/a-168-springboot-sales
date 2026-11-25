import request from '../utils/request'

export function getCartList() {
  return request({ url: '/cart/list', method: 'get' })
}

export function addToCart(data) {
  return request({ url: '/cart/add', method: 'post', data })
}

export function updateCartQuantity(data) {
  return request({ url: '/cart/quantity', method: 'put', data })
}

export function updateCartChecked(data) {
  return request({ url: '/cart/check', method: 'put', data })
}

export function updateCartCheckedAll(data) {
  return request({ url: '/cart/checkAll', method: 'put', data })
}

export function deleteCartItem(id) {
  return request({ url: `/cart/${id}`, method: 'delete' })
}

export function deleteCartChecked() {
  return request({ url: '/cart/checked', method: 'delete' })
}

export function getCartCount() {
  return request({ url: '/cart/count', method: 'get' })
}
