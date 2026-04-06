import request from '../utils/request'

// 工作流相关API
export const workflowApi = {
  // 获取工作流列表
  list: (params?: any) => request.get('/workflow/list', { params }),
  // 获取工作流详情
  get: (id: number) => request.get(`/workflow/get/${id}`),
  // 获取工作流节点
  getNodes: (workflowId: number) => request.get(`/workflow/nodes/${workflowId}`),
  // 保存工作流
  save: (data: any) => request.post('/workflow/save', data),
  // 更新工作流
  update: (data: any) => request.post('/workflow/update', data),
  // 删除工作流
  delete: (id: number) => request.delete(`/workflow/delete/${id}`)
}
