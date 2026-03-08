import request from './request'

export const getFoodList = (params) => {
  return request({
    url: '/food/list',
    method: 'get',
    params
  })
}

export const getHotFoods = () => {
  return request({
    url: '/food/hot',
    method: 'get'
  })
}

export const getFoodDetail = (id) => {
  return request({
    url: `/food/${id}`,
    method: 'get'
  })
}

export const publishFood = (data) => {
  return request({
    url: '/food',
    method: 'post',
    data
  })
}

export const updateFood = (id, data) => {
  return request({
    url: `/food/${id}`,
    method: 'put',
    data
  })
}

export const offShelfFood = (id) => {
  return request({
    url: `/food/${id}/off-shelf`,
    method: 'put'
  })
}

export const uploadFoodImage = (data) => {
  return request({
    url: '/food/image',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const getMyFoods = (params) => {
  return request({
    url: '/food/my',
    method: 'get',
    params
  })
}

export const getCollectedFoods = (params) => {
  return request({
    url: '/food/collected',
    method: 'get',
    params
  })
}

export const getCategories = () => {
  return request({
    url: '/category/list',
    method: 'get'
  })
}