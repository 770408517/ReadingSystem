import request from '@/utils/request'

export function listTask(query) {
  return request({ url: '/reading/task/list', method: 'get', params: query })
}

export function getTask(taskId) {
  return request({ url: '/reading/task/' + taskId, method: 'get' })
}

export function addTask(data) {
  return request({ url: '/reading/task', method: 'post', data })
}

export function updateTask(data) {
  return request({ url: '/reading/task', method: 'put', data })
}

export function delTask(taskId) {
  return request({ url: '/reading/task/' + taskId, method: 'delete' })
}
