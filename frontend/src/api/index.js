import http from './http'

/** 用户 */
export const userApi = {
  register: (data) => http.post('/api/user/register', data),
  login: (data) => http.post('/api/user/login', data),
  me: () => http.get('/api/user/me')
}

/** 商品 */
export const productApi = {
  list: (page = 1, size = 12) =>
    http.get('/api/product/list', { params: { page, size } }),
  search: (params) =>
    http.get('/api/product/search', { params: { page: params.page || 1, size: params.size || 12, keyword: params.keyword || undefined, category: params.category || undefined } }),
  detail: (id) => http.get(`/api/product/${id}`),
  publish: (data) => http.post('/api/product/publish', data),
  offShelf: (id) => http.put(`/api/product/${id}/off-shelf`),
  my: () => http.get('/api/product/my')
}

/** 订单 */
export const orderApi = {
  place: (productId) => http.post(`/api/order/place/${productId}`),
  confirm: (id) => http.put(`/api/order/${id}/confirm`),
  complete: (id) => http.put(`/api/order/${id}/complete`),
  cancel: (id) => http.put(`/api/order/${id}/cancel`),
  myOrders: () => http.get('/api/order/my'),
  mySales: () => http.get('/api/order/my-sales')
}
