import request from './request'

export const getDashboardStats = () => {
  return request({
    url: '/admin/dashboard',
    method: 'get'
  })
}

export const getAdminFoodList = (params) => {
  return request({
    url: '/admin/food/list',
    method: 'get',
    params
  })
}

export const auditFood = (id, params) => {
  return request({
    url: `/admin/food/${id}/audit`,
    method: 'put',
    data: params
  })
}

export const deleteFood = (id) => {
  return request({
    url: `/admin/food/${id}`,
    method: 'delete'
  })
}

export const getUserList = (params) => {
  return request({
    url: '/admin/user/list',
    method: 'get',
    params
  })
}

export const updateUserStatus = (id, params) => {
  return request({
    url: `/admin/user/${id}/status`,
    method: 'put',
    data: params
  })
}

export const getCategoryList = () => {
  return request({
    url: '/admin/category/list',
    method: 'get'
  })
}

export const createCategory = (data) => {
  return request({
    url: '/admin/category',
    method: 'post',
    data
  })
}

export const updateCategory = (id, data) => {
  return request({
    url: `/admin/category/${id}`,
    method: 'put',
    data
  })
}

export const deleteCategory = (id) => {
  return request({
    url: `/admin/category/${id}`,
    method: 'delete'
  })
}

export const uploadCategoryIcon = (data) => {
  return request({
    url: '/admin/category/icon',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const getAdminBackgroundConfigs = () => {
  return request({
    url: '/admin/site-config/backgrounds',
    method: 'get'
  })
}

export const updateBackgroundConfig = (data) => {
  return request({
    url: '/admin/site-config/background',
    method: 'put',
    data
  })
}
