import request from './request'

/* 通用能力 / 首页 / 搜索 / 通知 / 文件 */
export const commonApi = {
  home: () => request.get('/home'),
  search: (params) => request.get('/search', { params }),
  categories: (params) => request.get('/categories/tree', { params }),
  categoryAttributes: (id) => request.get(`/categories/${id}/attributes`),
  saveCategoryAttributes: (id, data) => request.put(`/categories/${id}/attributes`, data),
  dictionaries: (type) => request.get(`/dictionaries/${type}`),
  regions: (params) => request.get('/regions/tree', { params }),
  upload: (file, bizType) => {
    const form = new FormData()
    form.append('file', file)
    if (bizType) form.append('bizType', bizType)
    return request.post('/files', form, { headers: { 'Content-Type': 'multipart/form-data' } })
  },
  fileInfo: (id) => request.get(`/files/${id}`),
  notifications: (params) => request.get('/notifications/page', { params }),
  markRead: (id) => request.put(`/notifications/${id}/read`),
  readAll: () => request.put('/notifications/read-all'),
  unreadCount: () => request.get('/notifications/unread-count'),
}

/* 账户中心 */
export const userApi = {
  me: () => request.get('/users/me'),
  updateMe: (data) => request.put('/users/me', data),
  uploadAvatar: (file) => {
    const form = new FormData()
    form.append('file', file)
    return request.post('/users/me/avatar', form, { headers: { 'Content-Type': 'multipart/form-data' } })
  },
  changePassword: (data) => request.put('/users/me/password', data),
  addresses: () => request.get('/users/me/addresses'),
  addAddress: (data) => request.post('/users/me/addresses', data),
  updateAddress: (id, data) => request.put(`/users/me/addresses/${id}`, data),
  deleteAddress: (id) => request.delete(`/users/me/addresses/${id}`),
  defaultAddress: (id) => request.put(`/users/me/addresses/${id}/default`),
}

/* 货源 */
export const goodsApi = {
  page: (params) => request.get('/goods/page', { params }),
  search: (params) => request.get('/goods/search', { params }),
  detail: (id) => request.get(`/goods/${id}`),
  recommend: (params) => request.get('/goods/recommend', { params }),
  myPage: (params) => request.get('/goods/my/page', { params }),
  mySearch: (params) => request.get('/goods/my/search', { params }),
  create: (data) => request.post('/goods', data),
  update: (id, data) => request.put(`/goods/${id}`, data),
  remove: (id) => request.delete(`/goods/${id}`),
  status: (id, goodsStatus) => request.put(`/goods/${id}/status`, { goodsStatus }),
  stock: (id, data) => request.put(`/goods/${id}/stock`, data),
  auditPage: (params) => request.get('/goods/audit/page', { params }),
  audit: (id, data) => request.put(`/goods/${id}/audit`, data),
  createCategory: (data) => request.post('/categories', data),
  updateCategory: (id, data) => request.put(`/categories/${id}`, data),
  removeCategory: (id) => request.delete(`/categories/${id}`),
}

/* 求购需求 */
export const demandApi = {
  page: (params) => request.get('/demands/page', { params }),
  search: (params) => request.get('/demands/search', { params }),
  detail: (id) => request.get(`/demands/${id}`),
  recommend: (params) => request.get('/demands/recommend', { params }),
  myPage: (params) => request.get('/demands/my/page', { params }),
  mySearch: (params) => request.get('/demands/my/search', { params }),
  create: (data) => request.post('/demands', data),
  update: (id, data) => request.put(`/demands/${id}`, data),
  remove: (id) => request.delete(`/demands/${id}`),
  status: (id, demandStatus) => request.put(`/demands/${id}/status`, { demandStatus }),
  auditPage: (params) => request.get('/demands/audit/page', { params }),
  audit: (id, data) => request.put(`/demands/${id}/audit`, data),
}

/* 农业知识 */
export const knowledgeApi = {
  page: (params) => request.get('/knowledges/page', { params }),
  search: (params) => request.get('/knowledges/search', { params }),
  detail: (id) => request.get(`/knowledges/${id}`),
  recommend: (params) => request.get('/knowledges/recommend', { params }),
  myPage: (params) => request.get('/knowledges/my/page', { params }),
  create: (data) => request.post('/knowledges', data),
  update: (id, data) => request.put(`/knowledges/${id}`, data),
  remove: (id) => request.delete(`/knowledges/${id}`),
  status: (id, knowledgeStatus) => request.put(`/knowledges/${id}/status`, { knowledgeStatus }),
  auditPage: (params) => request.get('/knowledges/audit/page', { params }),
  audit: (id, data) => request.put(`/knowledges/${id}/audit`, data),
  categories: () => request.get('/knowledges/categories'),
}

/* 评论 */
export const commentApi = {
  list: (params) => request.get('/comments', { params }),
  create: (data) => request.post('/comments', data),
  remove: (id) => request.delete(`/comments/${id}`),
  myPage: (params) => request.get('/comments/my/page', { params }),
  managePage: (params) => request.get('/comments/manage/page', { params }),
  status: (id, data) => request.put(`/comments/${id}/status`, data),
}

/* 专家 / 问答 / 预约 */
export const expertApi = {
  page: (params) => request.get('/experts/page', { params }),
  search: (params) => request.get('/experts/search', { params }),
  detail: (id) => request.get(`/experts/${id}`),
  fields: () => request.get('/experts/fields'),
  me: () => request.get('/experts/me'),
  updateMe: (data) => request.put('/experts/me', data),
  schedules: (id) => request.get(`/experts/${id}/schedules`),
  addSchedule: (data) => request.post('/experts/me/schedules', data),
  removeSchedule: (id) => request.delete(`/experts/me/schedules/${id}`),
}

export const qaApi = {
  page: (params) => request.get('/qa/page', { params }),
  search: (params) => request.get('/qa/search', { params }),
  detail: (id) => request.get(`/qa/${id}`),
  create: (data) => request.post('/qa', data),
  myPage: (params) => request.get('/qa/my/page', { params }),
  myDetail: (id) => request.get(`/qa/my/${id}`),
  update: (id, data) => request.put(`/qa/${id}`, data),
  remove: (id) => request.delete(`/qa/${id}`),
  close: (id) => request.put(`/qa/${id}/close`),
  answer: (id, data) => request.post(`/qa/${id}/answers`, data),
  pending: (params) => request.get('/qa/expert/pending/page', { params }),
  answered: (params) => request.get('/qa/expert/answered/page', { params }),
}

export const appointmentApi = {
  create: (data) => request.post('/appointments', data),
  myPage: (params) => request.get('/appointments/my/page', { params }),
  detail: (id) => request.get(`/appointments/${id}`),
  update: (id, data) => request.put(`/appointments/${id}`, data),
  cancel: (id) => request.delete(`/appointments/${id}`),
  expertPage: (params) => request.get('/appointments/expert/page', { params }),
  handle: (id, data) => request.put(`/appointments/${id}/handle`, data),
  complete: (id, data) => request.put(`/appointments/${id}/complete`, data),
}

/* 购物车与订单 */
export const cartApi = {
  add: (data) => request.post('/cart/items', data),
  list: () => request.get('/cart/items'),
  count: () => request.get('/cart/count'),
  update: (id, data) => request.put(`/cart/items/${id}`, data),
  remove: (id) => request.delete(`/cart/items/${id}`),
  batchRemove: (ids) => request.delete('/cart/items', { data: { ids } }),
  clear: () => request.delete('/cart'),
}

export const orderApi = {
  create: (data) => request.post('/orders', data),
  pay: (id, data) => request.put(`/orders/${id}/pay`, data || {}),
  purchasePage: (params) => request.get('/orders/my/purchase/page', { params }),
  salePage: (params) => request.get('/orders/my/sale/page', { params }),
  detail: (id) => request.get(`/orders/${id}`),
  cancel: (id, data) => request.put(`/orders/${id}/cancel`, data),
  deliver: (id, data) => request.put(`/orders/${id}/deliver`, data),
  receive: (id) => request.put(`/orders/${id}/receive`),
  complete: (id) => request.put(`/orders/${id}/complete`),
  counts: (role) => request.get('/orders/my/count', { params: { role } }),
  adminPage: (params) => request.get('/admin/orders/page', { params }),
  adminDetail: (id) => request.get(`/admin/orders/${id}`),
}

/* 融资 */
export const bankApi = {
  list: (params) => request.get('/banks/list', { params }),
  detail: (id) => request.get(`/banks/${id}`),
  products: (id) => request.get(`/banks/${id}/products`),
  statistics: () => request.get('/bank/statistics'),
  finances: (params) => request.get('/bank/finances/page', { params }),
  financeDetail: (id) => request.get(`/bank/finances/${id}`),
  review: (id, data) => request.put(`/bank/finances/${id}/review`, data),
  removeFinance: (id) => request.delete(`/bank/finances/${id}`),
  match: (params) => request.get('/bank/finances/match', { params }),
  profile: () => request.get('/bank/profile'),
  updateProfile: (data) => request.put('/bank/profile', data),
}

export const financeApi = {
  create: (data) => request.post('/finances', data),
  myPage: (params) => request.get('/finances/my/page', { params }),
  detail: (id) => request.get(`/finances/${id}`),
  update: (id, data) => request.put(`/finances/${id}`, data),
  remove: (id) => request.delete(`/finances/${id}`),
  materials: (id) => request.get(`/finances/${id}/materials`),
  addMaterial: (id, data) => request.post(`/finances/${id}/materials`, data),
  removeMaterial: (id, materialId) => request.delete(`/finances/${id}/materials/${materialId}`),
  progress: (id) => request.get(`/finances/${id}/progress`),
  match: (financeId) => request.get('/finances/match', { params: { financeId } }),
  counts: () => request.get('/finances/my/count'),
}

/* 平台管理 */
export const adminApi = {
  statistics: () => request.get('/admin/statistics'),
  users: (params) => request.get('/admin/users/page', { params }),
  userDetail: (id) => request.get(`/admin/users/${id}`),
  updateUser: (id, data) => request.put(`/admin/users/${id}`, data),
  userStatus: (id, data) => request.put(`/admin/users/${id}/status`, data),
  resetPassword: (id, data) => request.put(`/admin/users/${id}/password`, data),
  removeUser: (id) => request.delete(`/admin/users/${id}`),
  experts: (params) => request.get('/admin/experts/page', { params }),
  createExpert: (data) => request.post('/admin/experts', data),
  updateExpert: (id, data) => request.put(`/admin/experts/${id}`, data),
  removeExpert: (id) => request.delete(`/admin/experts/${id}`),
  finances: (params) => request.get('/admin/finances/page', { params }),
  financeDetail: (id) => request.get(`/admin/finances/${id}`),
  logs: (params) => request.get('/admin/logs/page', { params }),
  saveDictionary: (type, data) => request.put(`/admin/dictionaries/${type}`, data),
  banks: (params) => request.get('/admin/banks/page', { params }),
  createBank: (data) => request.post('/admin/banks', data),
  updateBank: (id, data) => request.put(`/admin/banks/${id}`, data),
  removeBank: (id) => request.delete(`/admin/banks/${id}`),
}
