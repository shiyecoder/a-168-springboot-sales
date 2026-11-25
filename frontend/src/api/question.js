import request from '../utils/request'

export function getQuestionList(params) {
  return request({ url: '/question/list', method: 'get', params })
}

export function addQuestion(data) {
  return request({ url: '/question', method: 'post', data })
}

export function replyQuestion(data) {
  return request({ url: '/question/reply', method: 'put', data })
}
