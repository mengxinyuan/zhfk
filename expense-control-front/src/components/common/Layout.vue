<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapsed ? '64px' : '220px'" class="aside">
      <div class="logo">
        <div class="logo-icon">
          <svg viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg">
            <defs>
              <linearGradient id="sidebarLogoGradient" x1="0" y1="0" x2="32" y2="32" gradientUnits="userSpaceOnUse">
                <stop stop-color="#2563EB"/>
                <stop offset="1" stop-color="#3B82F6"/>
              </linearGradient>
            </defs>
            <rect width="32" height="32" rx="8" fill="url(#sidebarLogoGradient)"/>
            <rect x="5" y="7" width="16" height="20" rx="2" fill="white" fill-opacity="0.95"/>
            <rect x="7" y="10" width="8" height="2" rx="1" fill="#2563EB" fill-opacity="0.6"/>
            <rect x="7" y="14" width="10" height="1.5" rx="0.75" fill="#94A3B8"/>
            <rect x="7" y="17" width="8" height="1.5" rx="0.75" fill="#94A3B8"/>
            <circle cx="22" cy="22" r="7" fill="#10B981"/>
            <path d="M19 22L21 24L25 20" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <span v-show="!isCollapsed" class="logo-text">费控系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        :collapse="isCollapsed"
        @select="handleMenuSelect"
      >
        <!-- 一级菜单（分组） -->
        <template v-for="menu in parentMenus" :key="menu.id">
          <el-sub-menu :index="menu.path" v-if="menu.visible === 1 && menu.status === 1">
            <template #title>
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.name }}</span>
            </template>
            <!-- 二级菜单 -->
            <template v-for="subMenu in getChildMenus(menu.id)" :key="subMenu.id">
              <el-menu-item 
                :index="subMenu.path" 
                v-if="subMenu.visible === 1 && subMenu.status === 1"
              >
                <el-icon><component :is="subMenu.icon" /></el-icon>
                <template #title>{{ subMenu.name }}</template>
              </el-menu-item>
            </template>
          </el-sub-menu>
        </template>
      </el-menu>
      <div class="collapse-btn" @click="toggleCollapse">
        <el-icon><component :is="isCollapsed ? 'Expand' : 'Fold'" /></el-icon>
      </div>
    </el-aside>
    <el-container class="main-container">
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentParentMenu">{{ currentParentMenu.name }}</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentMenu">{{ currentMenu.name }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click">
            <div class="user-info">
              <el-avatar :size="32" class="user-avatar">
                {{ userInfo?.name?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="user-name">{{ userInfo?.name || '用户' }}</span>
              <el-icon class="arrow-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 标签页区域 -->
      <div class="tabs-container">
        <el-tabs
          v-model="activeTab"
          type="card"
          closable
          @tab-click="handleTabClick"
          @tab-remove="handleTabRemove"
        >
          <el-tab-pane
            v-for="tab in tabs"
            :key="tab.path"
            :label="tab.title"
            :name="tab.path"
          >
          </el-tab-pane>
        </el-tabs>
        <div class="tabs-actions">
          <el-dropdown trigger="click" @command="handleTabCommand">
            <el-button size="small" type="primary" plain>
              <el-icon><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="closeOthers">关闭其他</el-dropdown-item>
                <el-dropdown-item command="closeAll">关闭全部</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
      
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <keep-alive :include="cachedViews">
            <component :is="Component" :key="route.path" />
          </keep-alive>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../store'
import { menuApi } from '../../api'
import { routes } from '../../router'
import {
  HomeFilled,
  Document,
  Tickets,
  DocumentCopy,
  DataAnalysis,
  DataLine,
  PieChart,
  OfficeBuilding,
  User,
  Key,
  ArrowDown,
  Fold,
  Expand,
  SwitchButton,
  Menu,
  Setting,
  Money,
  Files,
  Check,
  List,
  DocumentChecked,
  DocumentCopy as Profile,
  Connection as Workflow
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapsed = ref(false)
const menuList = ref<any[]>([])

// 标签页相关
const tabs = ref<{ path: string; title: string; name: string }[]>([
  { path: '/home', title: '首页', name: 'Home' }
])
const activeTab = ref('/home')
const cachedViews = ref<string[]>(['Home'])

const iconMap: Record<string, any> = {
  'HomeFilled': HomeFilled,
  'Document': Document,
  'Tickets': Tickets,
  'DocumentCopy': DocumentCopy,
  'DataAnalysis': DataAnalysis,
  'DataLine': DataLine,
  'PieChart': PieChart,
  'OfficeBuilding': OfficeBuilding,
  'User': User,
  'Key': Key,
  'Menu': Menu,
  'Setting': Setting,
  'Money': Money,
  'Files': Files,
  'Check': Check,
  'List': List,
  'Form': DocumentChecked,
  'Profile': Profile,
  'Workflow': Workflow
}

const activeMenu = computed(() => route.path)

// 获取一级菜单（parent_id = 0）
const parentMenus = computed(() => {
  return menuList.value
    .filter((item: any) => item.parentId === 0 || item.parent_id === 0)
    .sort((a: any, b: any) => a.sort - b.sort)
    .map((item: any) => ({
      ...item,
      icon: iconMap[item.icon] || Setting
    }))
})

// 获取子菜单
const getChildMenus = (parentId: number) => {
  return menuList.value
    .filter((item: any) => (item.parentId === parentId || item.parent_id === parentId) && item.type === 2)
    .sort((a: any, b: any) => a.sort - b.sort)
    .map((item: any) => ({
      ...item,
      icon: iconMap[item.icon] || Document
    }))
}

// 当前选中的菜单
const currentMenu = computed(() => {
  return menuList.value.find((item: any) => item.path === route.path)
})

// 当前选中菜单的父菜单
const currentParentMenu = computed(() => {
  const current = currentMenu.value
  if (current && (current.parentId || current.parent_id)) {
    return menuList.value.find((item: any) => item.id === (current.parentId || current.parent_id))
  }
  return null
})

const userInfo = computed(() => userStore.userInfo)

// 处理菜单选择
const handleMenuSelect = (path: string) => {
  const menu = menuList.value.find((item: any) => item.path === path)
  if (menu) {
    addTab(path, menu.name, menu.component || route.name || 'Component')
  } else {
    // 如果没有菜单数据，基于路由信息添加标签页
    // 移除路径前的斜杠进行匹配
    const normalizedPath = path.startsWith('/') ? path.slice(1) : path
    const routeConfig = routes.find(r => 
      r.path === path || 
      r.path === normalizedPath ||
      r.children?.some(c => c.path === normalizedPath)
    )
    const childRoute = routeConfig?.children?.find(c => c.path === normalizedPath)
    const title = childRoute?.name || routeConfig?.name || path
    addTab(path, title as string, route.name || 'Component')
  }
  router.push(path)
}

// 添加标签页
const addTab = (path: string, title: string, name: string) => {
  const existingTab = tabs.value.find(tab => tab.path === path)
  if (!existingTab) {
    tabs.value.push({ path, title, name })
    if (!cachedViews.value.includes(name)) {
      cachedViews.value.push(name)
    }
  }
  activeTab.value = path
}

// 点击标签页
const handleTabClick = (tab: any) => {
  router.push(tab.props.name)
}

// 关闭标签页
const handleTabRemove = (path: string) => {
  const index = tabs.value.findIndex(tab => tab.path === path)
  if (index > -1) {
    const tab = tabs.value[index]
    tabs.value.splice(index, 1)
    
    // 从缓存中移除
    const cacheIndex = cachedViews.value.indexOf(tab.name)
    if (cacheIndex > -1) {
      cachedViews.value.splice(cacheIndex, 1)
    }
    
    // 如果关闭的是当前标签，切换到前一个
    if (activeTab.value === path) {
      const newTab = tabs.value[index - 1] || tabs.value[0]
      if (newTab) {
        activeTab.value = newTab.path
        router.push(newTab.path)
      }
    }
  }
}

// 标签页操作命令
const handleTabCommand = (command: string) => {
  if (command === 'closeOthers') {
    const currentTab = tabs.value.find(tab => tab.path === activeTab.value)
    if (currentTab) {
      tabs.value = [currentTab]
      cachedViews.value = [currentTab.name]
    }
  } else if (command === 'closeAll') {
    tabs.value = [{ path: '/home', title: '首页', name: 'Home' }]
    cachedViews.value = ['Home']
    activeTab.value = '/home'
    router.push('/home')
  }
}

// 监听路由变化
watch(() => route.path, (newPath) => {
  const menu = menuList.value.find((item: any) => item.path === newPath)
  if (menu) {
    const existingTab = tabs.value.find(tab => tab.path === newPath)
    if (!existingTab) {
      tabs.value.push({ path: newPath, title: menu.name, name: menu.component || route.name || 'Component' })
    }
    activeTab.value = newPath
  } else {
    // 如果没有菜单数据，基于路由信息添加标签页
    const existingTab = tabs.value.find(tab => tab.path === newPath)
    if (!existingTab) {
      // 移除路径前的斜杠进行匹配
      const normalizedPath = newPath.startsWith('/') ? newPath.slice(1) : newPath
      const routeConfig = routes.find(r => 
        r.path === newPath || 
        r.path === normalizedPath ||
        r.children?.some(c => c.path === normalizedPath)
      )
      const childRoute = routeConfig?.children?.find(c => c.path === normalizedPath)
      const title = childRoute?.name || routeConfig?.name || newPath
      tabs.value.push({ path: newPath, title: title as string, name: route.name || 'Component' })
    }
    activeTab.value = newPath
  }
})

const loadMenuList = async () => {
  try {
    const res = await menuApi.list() as any
    menuList.value = res || []
  } catch (error) {
    console.error('加载菜单失败', error)
  }
}

const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  loadMenuList()
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  overflow: hidden;
}

.aside {
  background: linear-gradient(180deg, #1E3A5F 0%, #0F2744 100%);
  display: flex;
  flex-direction: column;
  transition: width 0.25s ease;
  overflow: hidden;
}

.logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-icon {
  width: 32px;
  height: 32px;
  color: #2563EB;
  flex-shrink: 0;
}

.logo-icon svg {
  width: 100%;
  height: 100%;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #FFFFFF;
  white-space: nowrap;
  overflow: hidden;
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  background: transparent;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px 0;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 220px;
}

:deep(.el-sub-menu__title) {
  height: 48px;
  line-height: 48px;
  margin: 2px 12px;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.85);
  background: transparent;
  transition: all 0.15s ease;
}

:deep(.el-sub-menu__title:hover) {
  background: rgba(37, 99, 235, 0.2);
  color: #FFFFFF;
}

:deep(.el-sub-menu.is-active .el-sub-menu__title) {
  color: #FFFFFF;
}

/* 二级菜单背景色 */
:deep(.el-sub-menu .el-menu) {
  background: transparent !important;
}

:deep(.el-sub-menu .el-menu-item) {
  background: transparent;
}

:deep(.el-menu-item) {
  height: 40px;
  line-height: 40px;
  margin: 2px 12px 2px 24px;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  background: transparent;
  transition: all 0.15s ease;
  font-size: 13px;
}

:deep(.el-menu-item:hover) {
  background: rgba(37, 99, 235, 0.2);
  color: #FFFFFF;
}

:deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #2563EB 0%, #3B82F6 100%);
  color: #FFFFFF;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.4);
}

:deep(.el-menu-item.is-active::before) {
  display: none;
}

:deep(.el-menu-item .el-icon) {
  font-size: 16px;
}

:deep(.el-sub-menu__title .el-icon) {
  font-size: 18px;
}

:deep(.el-menu--collapse) {
  width: 64px;
}

:deep(.el-menu--collapse .el-menu-item) {
  margin: 2px 8px;
  padding: 0 !important;
  justify-content: center;
}

:deep(.el-menu--collapse .el-sub-menu__title) {
  margin: 2px 8px;
  padding: 0 !important;
  justify-content: center;
}

.collapse-btn {
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.15s ease;
}

.collapse-btn:hover {
  color: #FFFFFF;
  background: rgba(37, 99, 235, 0.2);
}

.main-container {
  display: flex;
  flex-direction: column;
  background-color: #F8FAFC;
}

.header {
  height: 56px;
  background: #FFFFFF;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
}

:deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #2563EB;
  font-weight: 500;
}

:deep(.el-breadcrumb__inner a),
:deep(.el-breadcrumb__inner.is-link) {
  color: #64748B;
  font-weight: 400;
}

:deep(.el-breadcrumb__inner a:hover),
:deep(.el-breadcrumb__inner.is-link:hover) {
  color: #2563EB;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: all 0.15s ease;
}

.user-info:hover {
  background: #F1F5F9;
}

.user-avatar {
  background: linear-gradient(135deg, #2563EB 0%, #3B82F6 100%);
  color: #FFFFFF;
  font-weight: 600;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #1E293B;
}

.arrow-icon {
  color: #94A3B8;
  font-size: 12px;
  transition: transform 0.15s ease;
}

.user-info:hover .arrow-icon {
  color: #64748B;
}

/* 标签页样式 */
.tabs-container {
  background: #FFFFFF;
  border-bottom: 1px solid #E2E8F0;
  display: flex;
  align-items: center;
  padding: 0 16px;
  height: 40px;
}

.tabs-container :deep(.el-tabs) {
  flex: 1;
}

.tabs-container :deep(.el-tabs__header) {
  margin: 0;
  border-bottom: none;
}

.tabs-container :deep(.el-tabs__nav) {
  border: none;
}

.tabs-container :deep(.el-tabs__item) {
  height: 32px;
  line-height: 32px;
  padding: 0 16px;
  margin-right: 4px;
  border: 1px solid #E2E8F0;
  border-radius: 4px 4px 0 0;
  background: #F8FAFC;
  color: #64748B;
  font-size: 13px;
  transition: all 0.2s ease;
}

.tabs-container :deep(.el-tabs__item:hover) {
  color: #2563EB;
  background: #EFF6FF;
}

.tabs-container :deep(.el-tabs__item.is-active) {
  background: #FFFFFF;
  color: #2563EB;
  border-bottom-color: #FFFFFF;
  font-weight: 500;
}

.tabs-container :deep(.el-tabs__item .el-icon-close) {
  margin-left: 8px;
  font-size: 12px;
  width: 14px;
  height: 14px;
  line-height: 14px;
  border-radius: 50%;
  transition: all 0.2s ease;
}

.tabs-container :deep(.el-tabs__item .el-icon-close:hover) {
  background: #FEE2E2;
  color: #DC2626;
}

.tabs-actions {
  margin-left: 8px;
}

.main {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  background: #F8FAFC;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .aside {
    position: fixed;
    left: 0;
    top: 0;
    height: 100vh;
    z-index: 100;
    transform: translateX(-100%);
  }
  
  .aside:not(.el-aside--collapsed) {
    transform: translateX(0);
  }
  
  .main {
    padding: 12px;
  }
  
  .tabs-container {
    padding: 0 8px;
  }
}
</style>
