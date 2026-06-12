import request from '@/utils/request'

export function getReadingDashboard() {
  return request({
    url: '/reading/dashboard',
    method: 'get'
  })
}
