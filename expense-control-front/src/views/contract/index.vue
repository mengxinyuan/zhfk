<template>
  <div class="contract-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="合同编号">
          <el-input v-model="searchForm.contractNo" placeholder="请输入合同编号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="合同名称">
          <el-input v-model="searchForm.name" placeholder="请输入合同名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="有效" value="ACTIVE" />
            <el-option label="已到期" value="EXPIRED" />
            <el-option label="已终止" value="TERMINATED" />
          </el-select>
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
            新增合同
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table :data="contractList" v-loading="loading" style="width: 100%">
        <el-table-column prop="contractNo" label="合同编号" width="150" />
        <el-table-column prop="name" label="合同名称" />
        <el-table-column prop="amount" label="合同金额" width="120">
          <template #default="scope">
            {{ scope.row.amount?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="合同编号" prop="contractNo">
          <el-input v-model="form.contractNo" placeholder="请输入合同编号" />
        </el-form-item>
        <el-form-item label="合同名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入合同名称" />
        </el-form-item>
        <el-form-item label="合同金额" prop="amount">
          <el-input-number v-model="form.amount" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" placeholder="选择开始日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="form.endDate" type="date" placeholder="选择结束日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="有效" value="ACTIVE" />
            <el-option label="已到期" value="EXPIRED" />
            <el-option label="已终止" value="TERMINATED" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { contractApi } from '../../api'

const loading = ref(false)
const contractList = ref([])
const allContracts = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const isEdit = ref(false)

const searchForm = reactive({
  contractNo: '',
  name: '',
  status: ''
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  contractNo: '',
  name: '',
  amount: 0,
  startDate: '',
  endDate: '',
  status: 'ACTIVE',
  description: ''
})

const rules = {
  contractNo: [{ required: true, message: '请输入合同编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入合同名称', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入合同金额', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const getStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    'ACTIVE': 'success',
    'EXPIRED': 'warning',
    'TERMINATED': 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    'ACTIVE': '有效',
    'EXPIRED': '已到期',
    'TERMINATED': '已终止'
  }
  return textMap[status] || status
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await contractApi.list() as any
    allContracts.value = res || []
    filterAndPaginate()
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const filterAndPaginate = () => {
  let filtered = [...allContracts.value]
  
  if (searchForm.contractNo) {
    filtered = filtered.filter((item: any) => 
      item.contractNo?.toLowerCase().includes(searchForm.contractNo.toLowerCase())
    )
  }
  
  if (searchForm.name) {
    filtered = filtered.filter((item: any) => 
      item.name?.toLowerCase().includes(searchForm.name.toLowerCase())
    )
  }
  
  if (searchForm.status) {
    filtered = filtered.filter((item: any) => 
      item.status === searchForm.status
    )
  }
  
  pagination.total = filtered.length
  
  const startIndex = (pagination.currentPage - 1) * pagination.pageSize
  const endIndex = startIndex + pagination.pageSize
  contractList.value = filtered.slice(startIndex, endIndex)
}

const handleSearch = () => {
  pagination.currentPage = 1
  filterAndPaginate()
}

const handleReset = () => {
  searchForm.contractNo = ''
  searchForm.name = ''
  searchForm.status = ''
  pagination.currentPage = 1
  filterAndPaginate()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.currentPage = 1
  filterAndPaginate()
}

const handleCurrentChange = (page: number) => {
  pagination.currentPage = page
  filterAndPaginate()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增合同'
  Object.assign(form, {
    id: null,
    contractNo: '',
    name: '',
    amount: 0,
    startDate: '',
    endDate: '',
    status: 'ACTIVE',
    description: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '编辑合同'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除该合同吗？', '提示', {
      type: 'warning'
    })
    await contractApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    // 用户取消
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await contractApi.update(form)
          ElMessage.success('更新成功')
        } else {
          await contractApi.create(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.contract-page {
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
</style>