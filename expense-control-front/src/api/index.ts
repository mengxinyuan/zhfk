import request from '../utils/request'
import { encrypt } from '../utils/crypto'

export const userApi = {
  login: (username: string, password: string) => 
    request.post('/user/login', null, { params: { username, password: password } }),
  
  register: (data: any) => {
    // 注册时也加密密码
    if (data.password) {
      data.password = encrypt(data.password)
    }
    return request.post('/user/register', data)
  },
  
  getInfo: (username: string) => 
    request.get('/user/info', { params: { username } }),
  
  list: () => 
    request.get('/user/list'),
  
  update: (data: any) => {
    // 更新用户时如果修改密码也加密
    if (data.password) {
      data.password = encrypt(data.password)
    }
    return request.put('/user/update', data)
  },
  
  delete: (id: number) => 
    request.delete(`/user/delete/${id}`)
}

export const departmentApi = {
  list: () => 
    request.get('/department/list'),
  
  create: (data: any) => 
    request.post('/department/create', data),
  
  update: (data: any) => 
    request.put('/department/update', data),
  
  delete: (id: number) => 
    request.delete(`/department/delete/${id}`)
}

export const expenseApi = {
  submit: (data: any) => 
    request.post('/expense/submit', data),
  
  list: () => 
    request.get('/expense/list'),
  
  listByUser: (userId: number) => 
    request.get(`/expense/list/${userId}`),
  
  listByDepartment: (departmentId: number) => 
    request.get('/expense/listByDepartment', { params: { departmentId } }),
  
  update: (data: any) => 
    request.put('/expense/update', data),
  
  delete: (id: number) => 
    request.delete(`/expense/delete/${id}`)
}

export const contractApi = {
  list: () => 
    request.get('/contract/list'),
  
  create: (data: any) => 
    request.post('/contract/create', data),
  
  update: (data: any) => 
    request.put('/contract/update', data),
  
  delete: (id: number) => 
    request.delete(`/contract/delete/${id}`)
}

export const invoiceApi = {
  list: () => 
    request.get('/invoice/list'),
  
  create: (data: any) => 
    request.post('/invoice/create', data),
  
  update: (data: any) => 
    request.put('/invoice/update', data),
  
  updateStatus: (id: number, status: string) => 
    request.put('/invoice/updateStatus', null, { params: { id, status } }),
  
  delete: (id: number) => 
    request.delete(`/invoice/delete/${id}`)
}

export const attachmentApi = {
  upload: (file: File, moduleType: string, moduleId: number) => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('moduleType', moduleType)
    formData.append('moduleId', moduleId.toString())
    return request.post('/attachment/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  get: (id: number) => 
    request.get(`/attachment/get/${id}`)
}

export const roleApi = {
  list: () => 
    request.get('/role/list'),
  
  create: (data: any) => 
    request.post('/role/create', data),
  
  update: (data: any) => 
    request.put('/role/update', data),
  
  delete: (id: number) => 
    request.delete(`/role/delete/${id}`),
  
  saveMenus: (roleId: number, menuIds: number[]) => 
    request.post(`/role/menus/${roleId}`, menuIds),
  
  getMenuIds: (roleId: number) => 
    request.get(`/role/menus/${roleId}`)
}

export const menuApi = {
  list: () => 
    request.get('/menu/list'),
  
  tree: () => 
    request.get('/menu/tree'),
  
  getByRoleId: (roleId: number) => 
    request.get(`/menu/role/${roleId}`),
  
  getMenuIdsByRoleId: (roleId: number) => 
    request.get(`/menu/roleIds/${roleId}`),
  
  create: (data: any) => 
    request.post('/menu/create', data),
  
  update: (data: any) => 
    request.put('/menu/update', data),
  
  delete: (id: number) => 
    request.delete(`/menu/delete/${id}`)
}
