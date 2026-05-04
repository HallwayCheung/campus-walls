import { getToken, removeToken } from './storage'

const BASE_URL = 'http://172.24.122.52:8088'

function request(options) {
  return new Promise((resolve, reject) => {
    const token = getToken()
    const header = {
      'Content-Type': 'application/json',
      ...(options.header || {}),
    }
    if (token) {
      header['Authorization'] = `Bearer ${token}`
    }

    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data,
      header,
      success(res) {
        const data = res.data
        if (data.code === 401) {
          removeToken()
          uni.reLaunch({ url: '/pages/login/index' })
          uni.showToast({ title: '登录已过期', icon: 'none' })
          reject(new Error('未授权'))
          return
        }
        if (data.code !== 200) {
          uni.showToast({ title: data.message || '请求失败', icon: 'none' })
          reject(new Error(data.message || '请求失败'))
          return
        }
        resolve(data)
      },
      fail(err) {
        uni.showToast({ title: '网络错误', icon: 'none' })
        reject(err)
      },
    })
  })
}

export function get(url, params) {
  const query = params
    ? '?' + Object.entries(params).filter(([, v]) => v != null).map(([k, v]) => `${k}=${encodeURIComponent(v)}`).join('&')
    : ''
  return request({ url: url + query, method: 'GET' })
}

export function post(url, data) {
  return request({ url, method: 'POST', data })
}

export function del(url, params) {
  const query = params
    ? '?' + Object.entries(params).filter(([, v]) => v != null).map(([k, v]) => `${k}=${encodeURIComponent(v)}`).join('&')
    : ''
  return request({ url: url + query, method: 'DELETE' })
}

export default { get, post, del }
