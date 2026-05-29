import request from '@/utils/request'

export function getGoodsList(params) {
  return request({
    url: '/goods/list',
    method: 'get',
    params
  })
}

export function addGoods(data) {
  return request({
    url: '/goods/publish',
    method: 'post',
    data
  })
}

export function getCategoryList() {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

export function getGoodsDetail(id) {
  return request({
    url: `/goods/detail/${id}`,
    method: 'get'
  })
}

export function getMyGoods(params) {
  return request({
    url: '/goods/my',
    method: 'get',
    params
  })
}

export function deleteGoods(id) {
  return request({
    url: `/goods/delete/${id}`,
    method: 'delete'
  })
}

export function updateGoods(data) {
  return request({
    url: '/goods/update',
    method: 'put',
    data
  })
}

export function searchGoods(params) {
  return request({
    url: '/goods/search',
    method: 'get',
    params
  })
}

