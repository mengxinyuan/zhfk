<template>
  <div class="expense-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="报销单号">
          <el-input v-model="searchForm.claimNo" placeholder="请输入报销单号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="用途">
          <el-input v-model="searchForm.purpose" placeholder="请输入用途" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item v-if="!isMyMode" label="申请人">
          <el-input v-model="searchForm.userName" placeholder="请输入申请人" clearable style="width: 150px" />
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
          <el-button v-if="isClaimMode" type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增报销
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table :data="expenseList" v-loading="loading" style="width: 100%">
        <el-table-column prop="claimNo" label="报销单号" width="150" />
        <el-table-column prop="userName" label="申请人" width="120" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="scope">
            {{ scope.row.amount?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="用途" />
        <el-table-column prop="submitDate" label="提交日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" link @click="handleView(scope.row)">查看</el-button>
            <el-button v-if="isClaimMode && canEdit(scope.row)" type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-if="isClaimMode && canEdit(scope.row)" type="danger" link @click="handleDelete(scope.row)">删除</el-button>
            <el-button v-if="isApproveMode && scope.row.status === 'PENDING'" type="success" link @click="handleApprove(scope.row)">审批</el-button>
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

    <!-- 新增/编辑/查看弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" :rules="isViewMode ? {} : rules" ref="formRef" label-width="100px" :disabled="isViewMode">
        <el-form-item label="报销单号" prop="claimNo">
          <el-input v-model="form.claimNo" placeholder="请输入报销单号" />
        </el-form-item>
        <el-form-item label="用途" prop="purpose">
          <el-input v-model="form.purpose" placeholder="请输入用途" />
        </el-form-item>
        <el-form-item label="总金额" prop="amount">
          <el-input-number v-model="form.amount" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" rows="3" placeholder="请输入备注" />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            v-if="!isViewMode"
            action="/api/attachment/upload"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :limit="5"
          >
            <el-button type="primary">上传附件</el-button>
          </el-upload>
          <span v-else>{{ form.attachmentId ? '已上传' : '无附件' }}</span>
        </el-form-item>
        <el-form-item label="选择发票">
          <el-select v-if="!isViewMode" v-model="selectedInvoices" multiple placeholder="请选择发票" style="width: 100%" @change="handleInvoiceSelect">
            <el-option
              v-for="invoice in invoiceList"
              :key="invoice.id"
              :label="`${invoice.invoiceNo} - ${invoice.seller}`"
              :value="invoice.id"
            />
          </el-select>
          <span v-else>{{ selectedInvoices.length > 0 ? `已选择${selectedInvoices.length}张发票` : '未选择发票' }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button v-if="!isViewMode" type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 审批弹窗 -->
    <el-dialog v-model="approveDialogVisible" title="审批报销" width="500px">
      <el-form :model="approveForm" ref="approveFormRef" label-width="100px">
        <el-form-item label="审批结果" prop="status">
          <el-radio-group v-model="approveForm.status">
            <el-radio label="APPROVED">通过</el-radio>
            <el-radio label="REJECTED">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见" prop="comment">
          <el-input v-model="approveForm.comment" type="textarea" rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleApproveSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { expenseApi, invoiceApi } from '../../api'
import { useUserStore } from '../../store'

const route = useRoute()
const userStore = useUserStore()

// 根据路由判断当前模式
const isClaimMode = computed(() => route.path === '/expense/claim')
const isMyMode = computed(() => route.path === '/expense/my')
const isApproveMode = computed(() => route.path === '/expense/approve')

// 页面标题
const pageTitle = computed(() => {
  if (isClaimMode.value) return '报销申请'
  if (isMyMode.value) return '报销查询'
  if (isApproveMode.value) return '报销审批'
  return '报销管理'
})

const loading = ref(false)
const expenseList = ref([])
const invoiceList = ref([])
const dialogVisible = ref(false)
const approveDialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const approveFormRef = ref()
const isEdit = ref(false)
const isViewMode = ref(false)
const currentRow = ref<any>(null)
const selectedInvoices = ref([])
const allExpenses = ref([])

const searchForm = reactive({
  claimNo: '',
  purpose: '',
  userName: ''
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  claimNo: '',
  purpose: '',
  amount: 0,
  remark: '',
  attachmentId: null
})

const approveForm = reactive({
  status: 'APPROVED',
  comment: ''
})

const rules = {
  claimNo: [{ required: true, message: '请输入报销单号', trigger: 'blur' }],
  purpose: [{ required: true, message: '请输入用途', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }]
}

const getStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    'PENDING': '待审批',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝'
  }
  return textMap[status] || status
}

// 判断是否可编辑（待审批状态的都可以编辑删除）
const canEdit = (row: any) => {
  return row.status === 'PENDING'
}

const loadData = async () => {
  loading.value = true
  try {
    const [expensesRes, invoicesRes] = await Promise.all([
      expenseApi.list() as any,
      invoiceApi.list() as any
    ])
    
    let allData = expensesRes?.code === 200 ? (expensesRes.data || []) : []
    const allInvoices = invoicesRes?.code === 200 ? (invoicesRes.data || []) : []
    
    // 根据模式过滤数据
    if (isMyMode.value) {
      // 我的报销：只显示自己的
      allData = allData.filter((item: any) => item.userId === userStore.userInfo?.id)
    } else if (isApproveMode.value) {
      // 报销审批：只显示待审批的
      allData = allData.filter((item: any) => item.status === 'PENDING')
    }
    // 报销申请：显示所有
    
    allExpenses.value = allData
    invoiceList.value = allInvoices.filter((item: any) => item.status === 'UNUSED')
    
    filterAndPaginate()
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const filterAndPaginate = () => {
  let filtered = [...allExpenses.value]
  
  if (searchForm.claimNo) {
    filtered = filtered.filter((item: any) => 
      item.claimNo?.toLowerCase().includes(searchForm.claimNo.toLowerCase())
    )
  }
  
  if (searchForm.purpose) {
    filtered = filtered.filter((item: any) => 
      item.purpose?.toLowerCase().includes(searchForm.purpose.toLowerCase())
    )
  }
  
  if (searchForm.userName) {
    filtered = filtered.filter((item: any) => 
      item.userName?.toLowerCase().includes(searchForm.userName.toLowerCase())
    )
  }
  
  pagination.total = filtered.length
  
  const startIndex = (pagination.currentPage - 1) * pagination.pageSize
  const endIndex = startIndex + pagination.pageSize
  expenseList.value = filtered.slice(startIndex, endIndex)
}

const handleSearch = () => {
  pagination.currentPage = 1
  filterAndPaginate()
}

const handleReset = () => {
  searchForm.claimNo = ''
  searchForm.purpose = ''
  searchForm.userName = ''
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
  isViewMode.value = false
  dialogTitle.value = '新增报销'
  Object.assign(form, {
    id: null,
    claimNo: '',
    purpose: '',
    amount: 0,
    remark: '',
    attachmentId: null
  })
  selectedInvoices.value = []
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  isViewMode.value = false
  dialogTitle.value = '编辑报销'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleView = (row: any) => {
  isEdit.value = false
  isViewMode.value = true
  dialogTitle.value = '查看报销'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除该报销单吗？', '提示', {
      type: 'warning'
    })
    await expenseApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    // 用户取消
  }
}

const handleApprove = (row: any) => {
  currentRow.value = row
  approveForm.status = 'APPROVED'
  approveForm.comment = ''
  approveDialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        const submitData = {
          ...form,
          userId: userStore.userInfo?.id
        }
        let res: any
        if (isEdit.value) {
          res = await expenseApi.update(submitData)
        } else {
          res = await expenseApi.submit(submitData)
        }
        if (res && res.code === 200) {
          ElMessage.success(isEdit.value ? '更新成功' : '提交成功')
          dialogVisible.value = false
          loadData()
        } else {
          ElMessage.error(res?.message || '操作失败')
        }
      } catch (error: any) {
        ElMessage.error(error?.response?.data?.message || '操作失败')
      }
    }
  })
}

const handleApproveSubmit = async () => {
  if (!currentRow.value) return
  
  try {
    await expenseApi.approve(
      currentRow.value.id,
      userStore.userInfo?.id,
      approveForm.status,
      approveForm.comment
    )
    ElMessage.success('审批成功')
    approveDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('审批失败')
  }
}

const handleUploadSuccess = (response: any) => {
  form.attachmentId = response
  ElMessage.success('上传成功')
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

const handleInvoiceSelect = (values: number[]) => {
  if (values && values.length > 0) {
    const selectedInvoice = invoiceList.value.find((item: any) => item.id === values[0])
    if (selectedInvoice) {
      form.amount = selectedInvoice.amount
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.expense-page {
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
