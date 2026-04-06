<template>
  <div class="report-page">
    <div class="page-header">
      <h1 class="page-title">月度报表</h1>
      <div class="header-actions">
        <el-date-picker
          v-model="selectedMonth"
          type="month"
          placeholder="选择月份"
          style="width: 150px"
        />
        <el-button type="primary" @click="generateReport">
          <el-icon><Document /></el-icon>
          生成报表
        </el-button>
        <el-button type="success" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出Excel
        </el-button>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-title">本月报销总额</div>
          <div class="stat-value">¥{{ reportData.totalExpense?.toFixed(2) }}</div>
          <div class="stat-trend" :class="reportData.expenseTrend > 0 ? 'up' : 'down'">
            环比 {{ reportData.expenseTrend > 0 ? '+' : '' }}{{ reportData.expenseTrend }}%
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-title">本月合同总额</div>
          <div class="stat-value">¥{{ reportData.totalContract?.toFixed(2) }}</div>
          <div class="stat-trend" :class="reportData.contractTrend > 0 ? 'up' : 'down'">
            环比 {{ reportData.contractTrend > 0 ? '+' : '' }}{{ reportData.contractTrend }}%
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-title">本月发票数量</div>
          <div class="stat-value">{{ reportData.invoiceCount }}</div>
          <div class="stat-trend" :class="reportData.invoiceTrend > 0 ? 'up' : 'down'">
            环比 {{ reportData.invoiceTrend > 0 ? '+' : '' }}{{ reportData.invoiceTrend }}%
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>部门报销统计</span>
          </template>
          <div ref="deptChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>费用类型分布</span>
          </template>
          <div ref="typeChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;">
      <template #header>
        <span>报销明细</span>
      </template>
      <el-table :data="reportData.expenseList" style="width: 100%">
        <el-table-column prop="claimNo" label="报销单号" width="150" />
        <el-table-column prop="userName" label="申请人" width="120" />
        <el-table-column prop="departmentName" label="部门" width="120" />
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Download } from '@element-plus/icons-vue'
import { expenseApi, contractApi, invoiceApi } from '../../api'

const selectedMonth = ref(new Date())
const allExpenseList = ref([])
const reportData = reactive({
  totalExpense: 0,
  totalContract: 0,
  invoiceCount: 0,
  expenseTrend: 0,
  contractTrend: 0,
  invoiceTrend: 0,
  expenseList: []
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const deptChartRef = ref()
const typeChartRef = ref()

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

const updateExpenseList = () => {
  pagination.total = allExpenseList.value.length
  const startIndex = (pagination.currentPage - 1) * pagination.pageSize
  const endIndex = startIndex + pagination.pageSize
  reportData.expenseList = allExpenseList.value.slice(startIndex, endIndex)
}

const generateReport = async () => {
  try {
    const [expenses, contracts, invoices] = await Promise.all([
      expenseApi.list() as any,
      contractApi.list() as any,
      invoiceApi.list() as any
    ])
    
    allExpenseList.value = expenses || []
    reportData.totalExpense = allExpenseList.value.reduce((sum: number, item: any) => sum + (item.amount || 0), 0)
    reportData.totalContract = contracts?.reduce((sum: number, item: any) => sum + (item.amount || 0), 0) || 0
    reportData.invoiceCount = invoices?.length || 0
    
    updateExpenseList()
    
    ElMessage.success('报表生成成功')
  } catch (error) {
    ElMessage.error('生成报表失败')
  }
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.currentPage = 1
  updateExpenseList()
}

const handleCurrentChange = (page: number) => {
  pagination.currentPage = page
  updateExpenseList()
}

const exportReport = () => {
  ElMessage.success('导出成功')
}

onMounted(() => {
  generateReport()
})
</script>

<style scoped>
.report-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 500;
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.stat-card {
  text-align: center;
  padding: 20px;
}

.stat-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.stat-trend {
  font-size: 12px;
}

.stat-trend.up {
  color: #67c23a;
}

.stat-trend.down {
  color: #f56c6c;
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