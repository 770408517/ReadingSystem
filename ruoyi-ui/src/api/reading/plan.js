import request from '@/utils/request'

export function listPlan(query) {
  return request({ url: '/reading/plan/list', method: 'get', params: query })
}

export function getPlan(planId) {
  return request({ url: '/reading/plan/' + planId, method: 'get' })
}

export function addPlan(data) {
  return request({ url: '/reading/plan', method: 'post', data })
}

export function updatePlan(data) {
  return request({ url: '/reading/plan', method: 'put', data })
}

export function delPlan(planId) {
  return request({ url: '/reading/plan/' + planId, method: 'delete' })
}
