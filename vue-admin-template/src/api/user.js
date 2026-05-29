import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

export function getInfo(token) {
  return Promise.resolve({
    data: {
      roles: ['user'],
      name: 'test',
      avatar: ''
    }
  })
}
export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}
