<template>
  <div class="home-page">
    <div class="page-header">
      <h1 class="page-title">首页</h1>
      <p class="page-desc">欢迎回来，{{ userInfo?.name || '用户' }}</p>
    </div>
    
    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-icon pending">
          <el-icon :size="24"><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-label">待审批</span>
          <span class="stat-value">{{ stats.pendingApproval }}</span>
        </div>
        <div class="stat-trend up">
          <el-icon><Top /></el-icon>
          <span>较昨日 +3</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon expense">
          <el-icon :size="24"><Wallet /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-label">本月报销</span>
          <span class="stat-value">¥{{ formatNumber(stats.monthExpense) }}</span>
        </div>
        <div class="stat-trend up">
          <el-icon><Top /></el-icon>
          <span>12.5%</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon contract">
          <el-icon :size="24"><Document /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-label">本月合同</span>
          <span class="stat-value">¥{{ formatNumber(stats.monthContract) }}</span>
        </div>
        <div class="stat-trend down">
          <el-icon><Bottom /></el-icon>
          <span>5.2%</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon invoice">
          <el-icon :size="24"><Tickets /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-label">发票池</span>
          <span class="stat-value">{{ stats.invoiceCount }}</span>
        </div>
        <div class="stat-trend up">
          <el-icon><Top /></el-icon>
          <span>+8</span>
        </div>
      </div>
    </div>
    
    <div class="content-grid">
      <div class="card chart-card">
        <div class="card-header">
          <h3 class="card-title">报销趋势</h3>
          <el-select v-model="chartPeriod" size="small" style="width: 100px;">
            <el-option label="本月" value="month" />
            <el-option label="本季度" value="quarter" />
            <el-option label="本年" value="year" />
          </el-select>
        </div>
        <div class="chart-container">
          <div class="chart-placeholder">
            <el-icon :size="48" color="#BFDBFE"><TrendCharts /></el-icon>
            <p>报销趋势图表</p>
            <p class="chart-hint">近6个月报销金额走势</p>
          </div>
        </div>
      </div>
      
      <div class="card">
        <div class="card-header">
          <h3 class="card-title">待我审批</h3>
          <el-badge :value="approvalList.length" type="primary" />
        </div>
        <div class="approval-list">
          <div 
            v-for="item in approvalList" 
            :key="item.id" 
            class="approval-item"
          >
            <div class="approval-info">
              <el-avatar :size="36" class="approval-avatar">
                {{ item.applicant.charAt(0) }}
              </el-avatar>
              <div class="approval-detail">
                <span class="approval-name">{{ item.applicant }}</span>
                <span class="approval-type">{{ item.type }}</span>
              </div>
            </div>
            <div class="approval-meta">
              <span class="approval-amount">¥{{ formatNumber(item.amount) }}</span>
              <span class="approval-time">{{ item.time }}</span>
            </div>
          </div>
          <el-empty v-if="approvalList.length === 0" description="暂无待审批项目" />
        </div>
      </div>
      
      <div class="card">
        <div class="card-header">
          <h3 class="card-title">最近报销单</h3>
          <el-button type="primary" link @click="goToExpense">
            查看全部
            <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div class="recent-list">
          <div 
            v-for="item in recentExpenses" 
            :key="item.id" 
            class="recent-item"
          >
            <div class="recent-info">
              <span class="recent-no">{{ item.claimNo }}</span>
              <span class="recent-user">{{ item.applicant }}</span>
            </div>
            <div class="recent-meta">
              <span class="recent-amount">¥{{ formatNumber(item.amount) }}</span>
              <el-tag 
                :type="getStatusType(item.status)" 
                size="small"
                effect="light"
              >
                {{ getStatusText(item.status) }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>
      
      <div class="card">
        <div class="card-header">
          <h3 class="card-title">快捷操作</h3>
        </div>
        <div class="quick-actions">
          <div class="action-item" @click="goToExpense">
            <div class="action-icon expense">
              <el-icon :size="24"><Edit /></el-icon>
            </div>
            <span>新建报销</span>
          </div>
          <div class="action-item" @click="goToInvoice">
            <div class="action-icon invoice">
              <el-icon :size="24"><Upload /></el-icon>
            </div>
            <span>上传发票</span>
          </div>
          <div class="action-item" @click="goToContract">
            <div class="action-icon contract">
              <el-icon :size="24"><DocumentAdd /></el-icon>
            </div>
            <span>录入合同</span>
          </div>
          <div class="action-item" @click="goToReport">
            <div class="action-icon report">
              <el-icon :size="24"><DataAnalysis /></el-icon>
            </div>
            <span>查看报表</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store'
import {
  Clock,
  Wallet,
  Document,
  Tickets,
  Top,
  Bottom,
  TrendCharts,
  ArrowRight,
  Edit,
  Upload,
  DocumentAdd,
  DataAnalysis
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const userInfo = computed(() => userStore.userInfo)

const chartPeriod = ref('month')

const stats = ref({
  pendingApproval: 12,
  monthExpense: 125800,
  monthContract: 890000,
  invoiceCount: 156
})

const approvalList = ref([
  { id: 1, applicant: '张三', type: '差旅费', amount: 5000, time: '2小时前' },
  { id: 2, applicant: '李四', type: '办公用品', amount: 1200, time: '5小时前' },
  { id: 3, applicant: '王五', type: '招待费', amount: 3500, time: '1天前' },
  { id: 4, applicant: '赵六', type: '交通费', amount: 800, time: '2天前' }
])

const recentExpenses = ref([
  { id: 1, claimNo: 'BK2024001', applicant: '张三', amount: 3200, status: 'pending' },
  { id: 2, claimNo: 'BK2024002', applicant: '李四', amount: 1800, status: 'approved' },
  { id: 3, claimNo: 'BK2024003', applicant: '王五', amount: 2100, status: 'rejected' },
  { id: 4, claimNo: 'BK2024004', applicant: '赵六', amount: 4500, status: 'processing' }
])

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN')
}

const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    pending: 'primary',
    processing: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    pending: '待审批',
    processing: '审批中',
    approved: '已通过',
    rejected: '已驳回'
  }
  return map[status] || status
}

const goToExpense = () => router.push('/expense')
const goToInvoice = () => router.push('/invoice')
const goToContract = () => router.push('/contract')
const goToReport = () => router.push('/report')
</script>

<style scoped>
.home-page {
  padding: 0;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #1E293B;
  margin: 0 0 4px;
}

.page-desc {
  font-size: 14px;
  color: #64748B;
  margin: 0;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #FFFFFF;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  transition: all 0.2s ease;
}

.stat-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon.pending {
  background: linear-gradient(135deg, #EFF6FF 0%, #DBEAFE 100%);
  color: #2563EB;
}

.stat-icon.expense {
  background: linear-gradient(135deg, #ECFDF5 0%, #D1FAE5 100%);
  color: #10B981;
}

.stat-icon.contract {
  background: linear-gradient(135deg, #FEF3C7 0%, #FDE68A 100%);
  color: #F59E0B;
}

.stat-icon.invoice {
  background: linear-gradient(135deg, #FCE7F3 0%, #FBCFE8 100%);
  color: #EC4899;
}

.stat-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 13px;
  color: #64748B;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #1E293B;
  line-height: 1.2;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}

.stat-trend.up {
  color: #10B981;
}

.stat-trend.down {
  color: #EF4444;
}

.content-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.card {
  background: #FFFFFF;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #F1F5F9;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1E293B;
  margin: 0;
}

.chart-card {
  grid-column: span 2;
}

.chart-container {
  height: 240px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #94A3B8;
}

.chart-placeholder p {
  margin: 0;
  font-size: 14px;
}

.chart-hint {
  font-size: 12px !important;
  color: #CBD5E1;
}

.approval-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 280px;
  overflow-y: auto;
}

.approval-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px;
  background: #F8FAFC;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.approval-item:hover {
  background: #EFF6FF;
}

.approval-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.approval-avatar {
  background: linear-gradient(135deg, #2563EB 0%, #3B82F6 100%);
  color: #FFFFFF;
  font-weight: 600;
}

.approval-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.approval-name {
  font-size: 14px;
  font-weight: 500;
  color: #1E293B;
}

.approval-type {
  font-size: 12px;
  color: #64748B;
}

.approval-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
}

.approval-amount {
  font-size: 14px;
  font-weight: 600;
  color: #1E293B;
}

.approval-time {
  font-size: 12px;
  color: #94A3B8;
}

.recent-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recent-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px;
  background: #F8FAFC;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.recent-item:hover {
  background: #EFF6FF;
}

.recent-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.recent-no {
  font-size: 14px;
  font-weight: 500;
  color: #2563EB;
}

.recent-user {
  font-size: 12px;
  color: #64748B;
}

.recent-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.recent-amount {
  font-size: 14px;
  font-weight: 600;
  color: #1E293B;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  background: #F8FAFC;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.action-item:hover {
  background: #EFF6FF;
  transform: translateY(-2px);
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-icon.expense {
  background: linear-gradient(135deg, #2563EB 0%, #3B82F6 100%);
  color: #FFFFFF;
}

.action-icon.invoice {
  background: linear-gradient(135deg, #10B981 0%, #34D399 100%);
  color: #FFFFFF;
}

.action-icon.contract {
  background: linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%);
  color: #FFFFFF;
}

.action-icon.report {
  background: linear-gradient(135deg, #8B5CF6 0%, #A78BFA 100%);
  color: #FFFFFF;
}

.action-item span {
  font-size: 13px;
  color: #1E293B;
  font-weight: 500;
}

@media (max-width: 1200px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .chart-card {
    grid-column: span 2;
  }
}

@media (max-width: 768px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
  
  .content-grid {
    grid-template-columns: 1fr;
  }
  
  .chart-card {
    grid-column: span 1;
  }
  
  .quick-actions {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
