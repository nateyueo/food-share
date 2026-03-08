import request from './request'

export const getBackgroundConfigs = () => {
  return request({
    url: '/site-config/backgrounds',
    method: 'get'
  })
}
