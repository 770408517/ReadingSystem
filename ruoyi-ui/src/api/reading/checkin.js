import request from '@/utils/request'

export function listCheckin(query) {
  return request({
    url: '/reading/checkin/list',
    method: 'get',
    params: query
  })
}

export function getCheckin(checkinId) {
  return request({
    url: '/reading/checkin/' + checkinId,
    method: 'get'
  })
}

export function addCheckin(data) {
  return request({
    url: '/reading/checkin',
    method: 'post',
    data: data
  })
}

export function updateCheckin(data) {
  return request({
    url: '/reading/checkin',
    method: 'put',
    data: data
  })
}

export function delCheckin(checkinId) {
  return request({
    url: '/reading/checkin/' + checkinId,
    method: 'delete'
  })
}
