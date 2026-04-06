import request from '../utils/request'

// 岗位相关API
export const postApi = {
  // 获取岗位列表
  list: () => request.get('/post/list'),
  // 创建岗位
  create: (data: any) => request.post('/post/create', data),
  // 更新岗位
  update: (data: any) => request.put('/post/update', data),
  // 删除岗位
  delete: (id: number) => request.delete(`/post/delete/${id}`)
}
