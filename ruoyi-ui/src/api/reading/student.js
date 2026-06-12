import request from '@/utils/request'

export function listStudent(query) {
  return request({ url: '/reading/student/list', method: 'get', params: query })
}

export function getStudent(studentId) {
  return request({ url: '/reading/student/' + studentId, method: 'get' })
}

export function addStudent(data) {
  return request({ url: '/reading/student', method: 'post', data })
}

export function updateStudent(data) {
  return request({ url: '/reading/student', method: 'put', data })
}

export function delStudent(studentId) {
  return request({ url: '/reading/student/' + studentId, method: 'delete' })
}
