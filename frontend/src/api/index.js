import request from '@/utils/request'

export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

export function getUserInfo(id) {
  return request({
    url: `/user/info/${id}`,
    method: 'get'
  })
}

export function updateUser(data) {
  return request({
    url: '/user/update',
    method: 'put',
    data
  })
}

export function getProductList(params) {
  return request({
    url: '/product/list',
    method: 'get',
    params
  })
}

export function getProductById(id) {
  return request({
    url: `/product/${id}`,
    method: 'get'
  })
}

export function publishProduct(data) {
  return request({
    url: '/product/publish',
    method: 'post',
    data
  })
}

export function updateProduct(id, data) {
  return request({
    url: `/product/${id}`,
    method: 'put',
    data
  })
}

export function createOrder(productId, orderData) {
  return request({
    url: '/order/create',
    method: 'post',
    data: {
      productId,
      ...orderData
    }
  })
}

export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/upload/image',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getCarousels() {
  return request({
    url: '/admin/carousel/list',
    method: 'get'
  })
}

export function getCategories() {
  return request({
    url: '/admin/category/list',
    method: 'get'
  })
}

export function getStatistics() {
  return request({
    url: '/admin/statistics',
    method: 'get'
  })
}

export function getUserProducts(userId, params) {
  return request({
    url: `/product/user/${userId}`,
    method: 'get',
    params
  })
}

export function deleteProduct(id) {
  return request({
    url: `/product/${id}`,
    method: 'delete'
  })
}

export function addFavorite(productId) {
  return request({
    url: '/favorite/add',
    method: 'post',
    params: { productId }
  })
}

export function removeFavorite(productId) {
  return request({
    url: '/favorite/remove',
    method: 'delete',
    params: { productId }
  })
}

export function getFavorites(params) {
  return request({
    url: '/favorite/list',
    method: 'get',
    params
  })
}

export function checkFavorite(productId) {
  return request({
    url: `/favorite/check/${productId}`,
    method: 'get'
  })
}
