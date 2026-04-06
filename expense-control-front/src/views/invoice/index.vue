<template>
  <div class="invoice-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="发票号码">
          <el-input v-model="searchForm.invoiceNo" placeholder="请输入发票号码" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="发票代码">
          <el-input v-model="searchForm.invoiceCode" placeholder="请输入发票代码" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="销售方">
          <el-input v-model="searchForm.seller" placeholder="请输入销售方" clearable style="width: 200px" />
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
            手工录入
          </el-button>
          <el-button type="warning" @click="handleUpload">
            <el-icon><Upload /></el-icon>
            图片识别
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table :data="invoiceList" v-loading="loading" style="width: 100%">
        <el-table-column prop="invoiceNo" label="发票号码" width="150" />
        <el-table-column prop="invoiceCode" label="发票代码" width="150" />
        <el-table-column prop="invoiceDate" label="开票日期" width="120" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="scope">
            {{ scope.row.amount?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="seller" label="销售方" />
        <el-table-column prop="buyer" label="购买方" />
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
        <el-form-item label="发票号码" prop="invoiceNo">
          <el-input v-model="form.invoiceNo" placeholder="请输入发票号码" />
        </el-form-item>
        <el-form-item label="发票代码" prop="invoiceCode">
          <el-input v-model="form.invoiceCode" placeholder="请输入发票代码" />
        </el-form-item>
        <el-form-item label="开票日期" prop="invoiceDate">
          <el-date-picker v-model="form.invoiceDate" type="date" placeholder="选择开票日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="form.amount" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="销售方" prop="seller">
          <el-input v-model="form.seller" placeholder="请输入销售方" />
        </el-form-item>
        <el-form-item label="购买方" prop="buyer">
          <el-input v-model="form.buyer" placeholder="请输入购买方" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="未使用" value="UNUSED" />
            <el-option label="已使用" value="USED" />
            <el-option label="已作废" value="VOID" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="uploadDialogVisible" title="上传发票图片" width="500px">
      <el-upload
        class="upload-demo"
        drag
        action="/api/attachment/upload"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        accept="image/*"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          拖拽文件到此处或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持jpg、png格式图片，将自动识别发票信息
          </div>
        </template>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload, UploadFilled, Search, Refresh } from '@element-plus/icons-vue'
import { invoiceApi } from '../../api'

const loading = ref(false)
const invoiceList = ref([])
const allInvoices = ref([])
const dialogVisible = ref(false)
const uploadDialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const isEdit = ref(false)

const searchForm = reactive({
  invoiceNo: '',
  invoiceCode: '',
  seller: ''
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  invoiceNo: '',
  invoiceCode: '',
  invoiceDate: '',
  amount: 0,
  seller: '',
  buyer: '',
  status: 'UNUSED'
})

const rules = {
  invoiceNo: [{ required: true, message: '请输入发票号码', trigger: 'blur' }],
  invoiceCode: [{ required: true, message: '请输入发票代码', trigger: 'blur' }],
  invoiceDate: [{ required: true, message: '请选择开票日期', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  seller: [{ required: true, message: '请输入销售方', trigger: 'blur' }],
  buyer: [{ required: true, message: '请输入购买方', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const getStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    'UNUSED': 'info',
    'USED': 'success',
    'VOID': 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    'UNUSED': '未使用',
    'USED': '已使用',
    'VOID': '已作废'
  }
  return textMap[status] || status
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await invoiceApi.list() as any
    allInvoices.value = res?.code === 200 ? (res.data || []) : []
    filterAndPaginate()
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const filterAndPaginate = () => {
  let filtered = [...allInvoices.value]
  
  if (searchForm.invoiceNo) {
    filtered = filtered.filter((item: any) => 
      item.invoiceNo?.toLowerCase().includes(searchForm.invoiceNo.toLowerCase())
    )
  }
  
  if (searchForm.invoiceCode) {
    filtered = filtered.filter((item: any) => 
      item.invoiceCode?.toLowerCase().includes(searchForm.invoiceCode.toLowerCase())
    )
  }
  
  if (searchForm.seller) {
    filtered = filtered.filter((item: any) => 
      item.seller?.toLowerCase().includes(searchForm.seller.toLowerCase())
    )
  }
  
  pagination.total = filtered.length
  
  const startIndex = (pagination.currentPage - 1) * pagination.pageSize
  const endIndex = startIndex + pagination.pageSize
  invoiceList.value = filtered.slice(startIndex, endIndex)
}

const handleSearch = () => {
  pagination.currentPage = 1
  filterAndPaginate()
}

const handleReset = () => {
  searchForm.invoiceNo = ''
  searchForm.invoiceCode = ''
  searchForm.seller = ''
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
  dialogTitle.value = '新增发票'
  Object.assign(form, {
    id: null,
    invoiceNo: '',
    invoiceCode: '',
    invoiceDate: '',
    amount: 0,
    seller: '',
    buyer: '',
    status: 'UNUSED'
  })
  dialogVisible.value = true
}

const handleUpload = () => {
  uploadDialogVisible.value = true
}

const handleUploadSuccess = (response: any) => {
  ElMessage.success('上传成功，正在识别发票信息...')
  uploadDialogVisible.value = false
  loadData()
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '编辑发票'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除该发票吗？', '提示', {
      type: 'warning'
    })
    await invoiceApi.delete(row.id)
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
          await invoiceApi.update(form)
          ElMessage.success('更新成功')
        } else {
          await invoiceApi.create(form)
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
.invoice-page {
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

.search-form :deep(.el-button--warning) {
  background: linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%);
  border: none;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.15s ease;
}

.search-form :deep(.el-button--warning:hover) {
  background: linear-gradient(135deg, #D97706 0%, #F59E0B 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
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

.upload-demo {
  text-align: center;
}
</style>