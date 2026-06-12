import request from '@/utils/request'

export function listArticle(query) {
  return request({
    url: '/reading/article/list',
    method: 'get',
    params: query
  })
}

export function getArticle(articleId) {
  return request({
    url: '/reading/article/' + articleId,
    method: 'get'
  })
}

export function addArticle(data) {
  return request({
    url: '/reading/article',
    method: 'post',
    data: data
  })
}

export function updateArticle(data) {
  return request({
    url: '/reading/article',
    method: 'put',
    data: data
  })
}

export function delArticle(articleId) {
  return request({
    url: '/reading/article/' + articleId,
    method: 'delete'
  })
}
