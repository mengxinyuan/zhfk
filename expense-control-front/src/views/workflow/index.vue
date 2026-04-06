<template>
  <div class="workflow-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="工作流名称">
          <el-input v-model="searchForm.workflowName" placeholder="请输入工作流名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="工作流代码">
          <el-input v-model="searchForm.workflowCode" placeholder="请输入工作流代码" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增工作流
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table v-loading="loading" :data="workflowList" style="width: 100%">
        <el-table-column prop="workflowCode" label="工作流代码" width="180" />
        <el-table-column prop="workflowName" label="工作流名称" width="200" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ENABLED' ? 'success' : 'info'">
              {{ scope.row.status === 'ENABLED' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createDate" label="创建时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="success" link @click="handleManageNodes(scope.row)">管理节点</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 工作流编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      destroy-on-close
    >
      <el-form :model="form" label-width="100px" class="workflow-form">
        <el-form-item label="工作流代码" prop="workflowCode">
          <el-input v-model="form.workflowCode" placeholder="请输入工作流代码" />
        </el-form-item>
        <el-form-item label="工作流名称" prop="workflowName">
          <el-input v-model="form.workflowName" placeholder="请输入工作流名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入描述" :rows="3" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="ENABLED">启用</el-radio>
            <el-radio label="DISABLED">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 节点管理弹窗 -->
    <el-dialog
      v-model="nodeDialogVisible"
      :title="`管理工作流节点 - ${currentWorkflow?.workflowName}`"
      width="900px"
      destroy-on-close
    >
      <div class="nodes-container">
        <el-button type="primary" size="small" @click="async () => await handleAddNode()" style="margin-bottom: 16px">
          <el-icon><Plus /></el-icon>
          添加节点
        </el-button>
        
        <el-table :data="form.nodes" style="width: 100%" border>
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="nodeName" label="节点名称" width="150" />
          <el-table-column prop="nodeOrder" label="节点顺序" width="100" />
          <el-table-column label="部门" width="150">
            <template #default="scope">
              {{ getDepartmentName(scope.row.departmentId) }}
            </template>
          </el-table-column>
          <el-table-column label="角色" width="150">
            <template #default="scope">
              {{ getRoleName(scope.row.roleId) }}
            </template>
          </el-table-column>
          <el-table-column label="岗位" width="150">
            <template #default="scope">
              {{ getPostName(scope.row.postId) }}
            </template>
          </el-table-column>
          <el-table-column label="用户" width="150">
            <template #default="scope">
              {{ getUserName(scope.row.userId) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button type="primary" size="small" @click="async () => await handleEditNode(scope.row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="removeNode(scope.$index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="nodeDialogVisible = false">取消</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 节点编辑弹窗 -->
    <el-dialog
      v-model="nodeEditDialogVisible"
      :title="nodeEditDialogTitle"
      width="600px"
      destroy-on-close
    >
      <el-form :model="nodeForm" label-width="100px" class="workflow-form">
        <el-form-item label="节点名称" prop="nodeName">
          <el-input v-model="nodeForm.nodeName" placeholder="请输入节点名称" />
        </el-form-item>
        <el-form-item label="节点顺序" prop="nodeOrder">
          <el-input v-model="nodeForm.nodeOrder" type="number" placeholder="顺序" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select 
            v-model="nodeForm.departmentId" 
            placeholder="选择部门" 
            style="width: 100%"
            clearable
          >
            <el-option 
              v-for="dept in filteredDepartmentList" 
              :key="dept.id" 
              :label="dept.name" 
              :value="dept.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select 
            v-model="nodeForm.roleId" 
            placeholder="选择角色" 
            style="width: 100%"
            clearable
          >
            <el-option 
              v-for="role in roleList" 
              :key="role.id" 
              :label="role.name" 
              :value="role.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="岗位">
          <el-select 
            v-model="nodeForm.postId" 
            placeholder="选择岗位" 
            style="width: 100%"
            clearable
          >
            <el-option 
              v-for="post in postList" 
              :key="post.id" 
              :label="post.postName" 
              :value="post.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="用户">
          <el-select 
            v-model="nodeForm.userId" 
            placeholder="选择用户" 
            style="width: 100%"
            clearable
          >
            <el-option 
              v-for="user in filteredUserList" 
              :key="user.id" 
              :label="user.name" 
              :value="user.id" 
            />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="nodeEditDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitNode">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete } from '@element-plus/icons-vue'
import { workflowApi } from '@/api/workflow'
import { userApi, departmentApi, roleApi } from '@/api'
import { postApi } from '@/api/post'
import { useUserStore } from '@/store'

// 搜索表单
const searchForm = reactive({
  workflowName: '',
  workflowCode: ''
})

// 工作流列表
const workflowList = ref([])
const loading = ref(false)

// 当前用户信息
const userStore = useUserStore()
const currentUser = computed(() => userStore.userInfo || {})

// 用户、部门、角色、岗位列表
const userList = ref([])
const departmentList = ref([])
const roleList = ref([])
const postList = ref([])

// 构建部门树
const buildDepartmentTree = (departments) => {
  const departmentMap = new Map()
  const rootDepartments = []
  
  // 首先创建所有部门的映射
  departments.forEach(dept => {
    departmentMap.set(dept.id, {
      ...dept,
      children: []
    })
  })
  
  // 构建树结构
  departments.forEach(dept => {
    if (dept.parentId === null || dept.parentId === 0) {
      rootDepartments.push(departmentMap.get(dept.id))
    } else {
      const parent = departmentMap.get(dept.parentId)
      if (parent) {
        parent.children.push(departmentMap.get(dept.id))
      }
    }
  })
  
  return rootDepartments
}

// 获取所有子部门ID
const getAllSubDepartmentIds = (departmentId, departments) => {
  const departmentMap = new Map()
  departments.forEach(dept => {
    departmentMap.set(dept.id, dept)
  })
  
  const result = [departmentId]
  
  const findChildren = (id) => {
    departments.forEach(dept => {
      if (dept.parentId === id) {
        result.push(dept.id)
        findChildren(dept.id)
      }
    })
  }
  
  findChildren(departmentId)
  return result
}

// 过滤后的部门和用户列表
const filteredDepartmentList = computed(() => {
  if (!currentUser.value?.departmentId) {
    return departmentList.value
  }
  
  const userDepartmentId = currentUser.value.departmentId
  const allDepartmentIds = getAllSubDepartmentIds(userDepartmentId, departmentList.value)
  
  return departmentList.value.filter(dept => allDepartmentIds.includes(dept.id))
})

const filteredUserList = computed(() => {
  if (!currentUser.value?.departmentId) {
    return userList.value
  }
  
  const userDepartmentId = currentUser.value.departmentId
  const allDepartmentIds = getAllSubDepartmentIds(userDepartmentId, departmentList.value)
  
  // 如果选择了部门，则只显示该部门下的用户
  if (nodeForm.departmentId) {
    return userList.value.filter(user => user.departmentId === nodeForm.departmentId)
  }
  
  // 否则显示所有可访问部门的用户
  return userList.value.filter(user => allDepartmentIds.includes(user.departmentId))
})

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 弹窗
const dialogVisible = ref(false)
const nodeDialogVisible = ref(false)
const nodeEditDialogVisible = ref(false)
const dialogTitle = ref('新增工作流')
const nodeEditDialogTitle = ref('新增节点')
const currentWorkflow = ref(null)
const currentNodeIndex = ref(-1)
const form = reactive({
  id: null,
  workflowCode: '',
  workflowName: '',
  description: '',
  status: 'ENABLED',
  nodes: []
})

// 节点表单
const nodeForm = reactive({
  id: null,
  nodeName: '',
  nodeOrder: 0,
  departmentId: null,
  roleId: null,
  postId: null,
  userId: null
})

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await workflowApi.list(searchForm) as any
    // 后端返回 Result 对象，实际数据在 data 字段中
    const data = res?.data || res
    workflowList.value = Array.isArray(data) ? data : []
    pagination.total = workflowList.value.length
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  // 这里可以根据搜索条件过滤数据
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.workflowName = ''
  searchForm.workflowCode = ''
  loadData()
}

// 新增
const handleAdd = () => {
  form.id = null
  form.workflowCode = ''
  form.workflowName = ''
  form.description = ''
  form.status = 'ENABLED'
  form.nodes = []
  dialogTitle.value = '新增工作流'
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row: any) => {
  dialogTitle.value = '编辑工作流'
  form.id = row.id
  form.workflowCode = row.workflowCode
  form.workflowName = row.workflowName
  form.description = row.description
  form.status = row.status
  
  // 获取工作流节点
  try {
    const res = await workflowApi.getNodes(row.id) as any
    form.nodes = res?.code === 200 ? (res.data || []) : []
  } catch (error) {
    ElMessage.error('加载节点数据失败')
    form.nodes = []
  }
  
  dialogVisible.value = true
}

// 删除
const handleDelete = (id: number) => {
  ElMessageBox.confirm('确定要删除该工作流吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await workflowApi.delete(id) as any
      if (res) {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error('删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 管理节点
const handleManageNodes = async (workflow: any) => {
  currentWorkflow.value = workflow
  form.id = workflow.id
  form.workflowCode = workflow.workflowCode
  form.workflowName = workflow.workflowName
  form.description = workflow.description
  form.status = workflow.status
  
  // 加载用户、部门、角色、岗位列表
  await loadReferenceData()
  
  // 获取工作流节点
  try {
    const res = await workflowApi.getNodes(workflow.id) as any
    // 后端返回 Result 对象，实际数据在 data 字段中
    const data = res?.data || res
    form.nodes = Array.isArray(data) ? data : []
  } catch (error) {
    ElMessage.error('加载节点数据失败')
    form.nodes = []
  }
  
  nodeDialogVisible.value = true
}

// 加载用户、部门、角色、岗位数据
const loadReferenceData = async () => {
  try {
    // 加载用户列表
    const userRes = await userApi.list() as any
    const userData = userRes?.data || userRes
    userList.value = Array.isArray(userData) ? userData : []
    
    // 加载部门列表
    const deptRes = await departmentApi.list() as any
    const deptData = deptRes?.data || deptRes
    departmentList.value = Array.isArray(deptData) ? deptData : []
    
    // 加载角色列表
    const roleRes = await roleApi.list() as any
    const roleData = roleRes?.data || roleRes
    roleList.value = Array.isArray(roleData) ? roleData : []
    
    // 加载岗位列表
    const postRes = await postApi.list() as any
    const postData = postRes?.data || postRes
    postList.value = Array.isArray(postData) ? postData : []
  } catch (error) {
    console.error('加载参考数据失败', error)
    ElMessage.error('加载参考数据失败')
  }
}

// 保存节点
const handleSaveNodes = async () => {
  const requestData = {
    workflow: {
      id: form.id,
      workflowCode: form.workflowCode,
      workflowName: form.workflowName,
      description: form.description,
      status: form.status
    },
    nodes: form.nodes
  }
  
  try {
    const res = await workflowApi.update(requestData) as any
    if (res) {
      ElMessage.success('保存节点成功')
      nodeDialogVisible.value = false
      loadData()
    } else {
      ElMessage.error('保存节点失败')
    }
  } catch (error) {
    ElMessage.error('保存节点失败')
  }
}

// 处理添加节点
const handleAddNode = async () => {
  // 确保参考数据已加载
  if (userList.value.length === 0 || departmentList.value.length === 0 || roleList.value.length === 0 || postList.value.length === 0) {
    await loadReferenceData()
  }
  
  nodeForm.id = null
  nodeForm.nodeName = ''
  nodeForm.nodeOrder = form.nodes.length + 1
  nodeForm.departmentId = null
  nodeForm.roleId = null
  nodeForm.postId = null
  nodeForm.userId = null
  nodeEditDialogTitle.value = '新增节点'
  currentNodeIndex.value = -1
  nodeEditDialogVisible.value = true
}

// 处理编辑节点
const handleEditNode = async (node: any) => {
  // 确保参考数据已加载
  if (userList.value.length === 0 || departmentList.value.length === 0 || roleList.value.length === 0 || postList.value.length === 0) {
    await loadReferenceData()
  }
  
  nodeForm.id = node.id
  nodeForm.nodeName = node.nodeName
  nodeForm.nodeOrder = node.nodeOrder
  nodeForm.departmentId = node.departmentId
  nodeForm.roleId = node.roleId
  nodeForm.postId = node.postId
  nodeForm.userId = node.userId
  nodeEditDialogTitle.value = '编辑节点'
  currentNodeIndex.value = form.nodes.findIndex(n => n.id === node.id)
  nodeEditDialogVisible.value = true
}

// 提交节点
const handleSubmitNode = () => {
  if (!nodeForm.nodeName) {
    ElMessage.warning('请输入节点名称')
    return
  }
  
  if (currentNodeIndex.value === -1) {
    // 新增节点
    form.nodes.push({
      id: nodeForm.id,
      nodeName: nodeForm.nodeName,
      nodeOrder: nodeForm.nodeOrder,
      departmentId: nodeForm.departmentId,
      roleId: nodeForm.roleId,
      postId: nodeForm.postId,
      userId: nodeForm.userId
    })
  } else {
    // 编辑节点
    form.nodes[currentNodeIndex.value] = {
      id: nodeForm.id,
      nodeName: nodeForm.nodeName,
      nodeOrder: nodeForm.nodeOrder,
      departmentId: nodeForm.departmentId,
      roleId: nodeForm.roleId,
      postId: nodeForm.postId,
      userId: nodeForm.userId
    }
  }
  
  // 自动保存节点到后端
  handleSaveNodes()
  
  nodeEditDialogVisible.value = false
}

// 删除节点
const removeNode = (index: number) => {
  form.nodes.splice(index, 1)
  // 更新节点顺序
  form.nodes.forEach((node, i) => {
    node.nodeOrder = i + 1
  })
  // 自动保存节点到后端
  handleSaveNodes()
}

// 获取部门名称
const getDepartmentName = (id: number) => {
  const dept = departmentList.value.find(d => d.id === id)
  return dept ? dept.name : ''
}

// 获取角色名称
const getRoleName = (id: number) => {
  const role = roleList.value.find(r => r.id === id)
  return role ? role.name : ''
}

// 获取岗位名称
const getPostName = (id: number) => {
  const post = postList.value.find(p => p.id === id)
  return post ? post.postName : ''
}

// 获取用户名称
const getUserName = (id: number) => {
  const user = userList.value.find(u => u.id === id)
  return user ? user.name : ''
}

// 提交
const handleSubmit = async () => {
  if (!form.workflowCode) {
    ElMessage.warning('请输入工作流代码')
    return
  }
  if (!form.workflowName) {
    ElMessage.warning('请输入工作流名称')
    return
  }
  
  const requestData = {
    workflow: {
      id: form.id,
      workflowCode: form.workflowCode,
      workflowName: form.workflowName,
      description: form.description,
      status: form.status
    },
    nodes: form.nodes
  }
  
  try {
    let res
    if (form.id) {
      res = await workflowApi.update(requestData) as any
    } else {
      res = await workflowApi.save(requestData) as any
    }
    
    if (res) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error('保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// 分页
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadData()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadData()
}

// 初始化
onMounted(() => {
  // 初始化用户信息
  userStore.init()
  loadData()
})
</script>

<style scoped>
.workflow-page {
  padding: 20px;
}

.search-card {
  margin-bottom: 16px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 0;
  margin-right: 16px;
}

.search-form :deep(.el-form-item:last-child) {
  margin-right: 0;
}

.search-form :deep(.el-input__wrapper) {
  border-radius: 6px;
  transition: all 0.15s ease;
}

.search-form :deep(.el-input__wrapper:hover) {
  border-color: #2563EB;
}

.search-form :deep(.el-input__wrapper.is-focus) {
  border-color: #2563EB;
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.1);
}

.search-form :deep(.el-select .el-input__wrapper) {
  border-radius: 6px;
  transition: all 0.15s ease;
}

.search-form :deep(.el-select .el-input__wrapper:hover) {
  border-color: #2563EB;
}

.search-form :deep(.el-select .el-input__wrapper.is-focus) {
  border-color: #2563EB;
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.1);
}

.search-form :deep(.el-button--primary) {
  background: linear-gradient(135deg, #2563EB 0%, #3B82F6 100%);
  border: none;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.15s ease;
}

.search-form :deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #1D4ED8 0%, #2563EB 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}

.search-form :deep(.el-button--success) {
  background: linear-gradient(135deg, #10B981 0%, #34D399 100%);
  border: none;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.15s ease;
}

.search-form :deep(.el-button--success:hover) {
  background: linear-gradient(135deg, #059669 0%, #10B981 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}

.search-form :deep(.el-button--default) {
  border-radius: 6px;
  border: 1px solid #E2E8F0;
  color: #64748B;
  transition: all 0.15s ease;
}

.search-form :deep(.el-button--default:hover) {
  color: #2563EB;
  border-color: #2563EB;
  background-color: #EFF6FF;
}

.table-card {
  margin-top: 0;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0 8px;
  border-top: 1px solid #F1F5F9;
}

:deep(.el-pagination.is-background .el-pager li) {
  background-color: #FFFFFF;
  border: 1px solid #E2E8F0;
  color: #64748B;
  font-weight: 400;
  transition: all 0.15s ease;
}

:deep(.el-pagination.is-background .el-pager li:hover) {
  color: #2563EB;
  border-color: #2563EB;
  background-color: #EFF6FF;
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
  background: linear-gradient(135deg, #2563EB 0%, #3B82F6 100%);
  border-color: #2563EB;
  color: #FFFFFF;
  font-weight: 500;
}

:deep(.el-pagination.is-background .btn-prev),
:deep(.el-pagination.is-background .btn-next) {
  background-color: #FFFFFF;
  border: 1px solid #E2E8F0;
  color: #64748B;
  transition: all 0.15s ease;
}

:deep(.el-pagination.is-background .btn-prev:hover),
:deep(.el-pagination.is-background .btn-next:hover) {
  color: #2563EB;
  border-color: #2563EB;
  background-color: #EFF6FF;
}

:deep(.el-pagination.is-background .el-pagination__sizes .el-select .el-input__wrapper) {
  background-color: #FFFFFF;
  border: 1px solid #E2E8F0;
  border-radius: 6px;
}

:deep(.el-pagination.is-background .el-pagination__jump .el-input__wrapper) {
  background-color: #FFFFFF;
  border: 1px solid #E2E8F0;
  border-radius: 6px;
}

:deep(.el-pagination__total) {
  color: #64748B;
  font-size: 14px;
  font-weight: 400;
}

.workflow-form {
  max-height: 600px;
  overflow-y: auto;
}

.nodes-container {
  border: 1px solid #E2E8F0;
  border-radius: 6px;
  padding: 16px;
  background: #F8FAFC;
}

.node-item {
  margin-bottom: 16px;
}

.node-card {
  margin-bottom: 12px;
}

.node-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #E2E8F0;
}

.node-title {
  font-weight: 500;
  color: #334155;
}

.node-form {
  margin-top: 12px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
