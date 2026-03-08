import request from './request'

export const login = (data) => {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

export const register = (data) => {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

export const verifyForgotPassword = (data) => {
  return request({
    url: '/user/password/forgot/verify',
    method: 'post',
    data
  })
}

export const resetForgotPassword = (data) => {
  return request({
    url: '/user/password/forgot/reset',
    method: 'post',
    data
  })
}

export const logout = () => {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

export const getUserInfo = () => {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

export const updateUserInfo = (data) => {
  return request({
    url: '/user/info',
    method: 'put',
    data
  })
}

export const uploadAvatar = (data) => {
  return request({
    url: '/user/avatar',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const importAvatarByUrl = (url) => {
  return request({
    url: '/user/avatar/import',
    method: 'post',
    data: { url }
  })
}

export const getUserProfile = (id) => {
  return request({
    url: `/user/${id}/profile`,
    method: 'get'
  })
}

export const toggleFollow = (id) => {
  return request({
    url: `/user/follow/${id}`,
    method: 'post'
  })
}

export const getFollowers = () => {
  return request({
    url: '/user/followers',
    method: 'get'
  })
}

export const getFollowings = () => {
  return request({
    url: '/user/followings',
    method: 'get'
  })
}