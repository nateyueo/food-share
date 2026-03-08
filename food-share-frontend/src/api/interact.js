import request from './request'

export const toggleLikeFood = (id) => {
  return request({
    url: `/like/food/${id}`,
    method: 'post'
  })
}

export const toggleCollectFood = (foodId) => {
  return request({
    url: `/collect/${foodId}`,
    method: 'post'
  })
}

export const getComments = (foodId) => {
  return request({
    url: `/comment/${foodId}`,
    method: 'get'
  })
}

export const postComment = (data) => {
  return request({
    url: '/comment',
    method: 'post',
    data
  })
}
