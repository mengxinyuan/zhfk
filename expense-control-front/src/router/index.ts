import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

export const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/index.vue')
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../components/common/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/home/index.vue')
      },
      // 系统管理
      {
        path: 'system/user',
        name: 'User',
        component: () => import('../views/user/index.vue')
      },
      {
        path: 'system/role',
        name: 'Role',
        component: () => import('../views/role/index.vue')
      },
      {
        path: 'system/dept',
        name: 'Department',
        component: () => import('../views/department/index.vue')
      },
      {
        path: 'system/menu',
        name: 'Menu',
        component: () => import('../views/menu/index.vue')
      },
      {
        path: 'system/workflow',
        name: 'Workflow',
        component: () => import('../views/workflow/index.vue')
      },
      // 报销管理
      {
        path: 'expense/claim',
        name: 'ExpenseClaim',
        component: () => import('../views/expense/index.vue')
      },
      {
        path: 'expense/my',
        name: 'MyExpense',
        component: () => import('../views/expense/index.vue')
      },
      {
        path: 'expense/approve',
        name: 'ExpenseApprove',
        component: () => import('../views/expense/index.vue')
      },
      {
        path: 'invoice/list',
        name: 'InvoiceManage',
        component: () => import('../views/invoice/index.vue')
      },
      // 合同管理
      {
        path: 'contract/list',
        name: 'ContractList',
        component: () => import('../views/contract/index.vue')
      },
      {
        path: 'contract/approve',
        name: 'ContractApprove',
        component: () => import('../views/contract/index.vue')
      },
      // 报表管理
      {
        path: 'report/monthly',
        name: 'MonthlyReport',
        component: () => import('../views/report/index.vue')
      },
      {
        path: 'report/stats',
        name: 'ExpenseStats',
        component: () => import('../views/report/index.vue')
      },
      {
        path: 'report/dept',
        name: 'DeptReport',
        component: () => import('../views/report/index.vue')
      },
      // 兼容旧路由
      {
        path: 'user',
        redirect: '/system/user'
      },
      {
        path: 'department',
        redirect: '/system/dept'
      },
      {
        path: 'expense',
        redirect: '/expense/claim'
      },
      {
        path: 'contract',
        redirect: '/contract/list'
      },
      {
        path: 'expense/invoice',
        redirect: '/invoice/list'
      },
      {
        path: 'report',
        redirect: '/report/monthly'
      },
      {
        path: 'role',
        redirect: '/system/role'
      },
      {
        path: 'menu',
        redirect: '/system/menu'
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  // 未登录且访问非登录页，跳转到登录页
  if (to.path !== '/login' && !token) {
    next('/login')
    return
  }
  
  // 已登录且访问登录页，跳转到首页
  if (to.path === '/login' && token) {
    next('/home')
    return
  }
  
  next()
})

export default router
