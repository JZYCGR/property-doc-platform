import request from '@/utils/request'

// ==================== 类型定义 ====================

/** 用户信息 */
export interface UserInfo {
  userId: string
  username: string
  realName: string
  avatar: string
  departmentName: string
  position: string
  email: string
  phone: string
  tenantName: string
  greeting: string
  lastLoginTime: string
}

/** 待办任务项 */
export interface TodoItem {
  id: number
  title: string
  type: 'APPROVAL' | 'REVIEW' | 'TASK'
  priority: 'HIGH' | 'NORMAL' | 'LOW'
  status: 'PENDING' | 'PROCESSING' | 'OVERDUE'
  description: string
  createTime: string
  dueTime: string
  remainingDays: number
  assignBy: string
  link: string
  isOverdue: boolean
}

/** 待办任务 */
export interface TodoTasks {
  totalCount: number
  urgentCount: number
  dueSoonCount: number
  items: TodoItem[]
}

/** 文档项 */
export interface DocumentItem {
  id: number
  docName: string
  docNo: string
  docType: string
  status: 'DRAFT' | 'REVIEWING' | 'APPROVED' | 'ARCHIVED'
  templateName: string
  projectName?: string
  version: number
  updateTime: string
  createTime: string
  isCollaborative: boolean
  collaborators?: string[]
}

/** 近期文档 */
export interface RecentDocuments {
  totalCount: number
  draftCount: number
  reviewingCount: number
  items: DocumentItem[]
}

/** 项目信息 */
export interface MyProject {
  projectId: number
  projectName: string
  projectCode: string
  projectType: string
  status: 'ONGOING' | 'PAUSED' | 'COMPLETED'
  progress: number
  startDate: string
  endDate: string
  role: 'MANAGER' | 'MEMBER' | 'VIEWER'
  documentCount: number
  taskCount: number
  completedTaskCount: number
  isDelayed: boolean
  delayedDays: number
  nextMilestone: string
  nextMilestoneDate: string
}

/** 收藏模板 */
export interface FavoriteTemplate {
  templateId: number
  templateName: string
  templateCode: string
  templateType: string
  category: string
  icon: string
  usageCount: number
  lastUsedTime: string
  isFavorite: boolean
  description: string
}

/** 通知项 */
export interface NotificationItem {
  id: number
  title: string
  content: string
  type: 'SYSTEM' | 'APPROVAL' | 'DOCUMENT' | 'ANNOUNCEMENT'
  level: 'INFO' | 'WARNING' | 'ERROR'
  publishTime: string
  isRead: boolean
  link?: string
  sender: string
}

/** 系统通知 */
export interface SystemNotifications {
  unreadCount: number
  items: NotificationItem[]
}

/** 快捷操作 */
export interface QuickAction {
  id: string
  name: string
  icon: string
  color: string
  link: string
  description: string
  order: number
  isVisible: boolean
}

/** 每日工作 */
export interface DailyWork {
  date: string
  documentCount: number
  taskCount: number
}

/** 工作统计 */
export interface WorkStatistics {
  todayDocuments: number
  weekDocuments: number
  monthDocuments: number
  todayTasks: number
  weekTasks: number
  projectCount: number
  pendingApprovals: number
  weeklyTrend: DailyWork[]
}

/** 工作台VO */
export interface WorkbenchVO {
  userInfo: UserInfo
  todoTasks: TodoTasks
  recentDocuments: RecentDocuments
  myProjects: MyProject[]
  favoriteTemplates: FavoriteTemplate[]
  systemNotifications: SystemNotifications
  quickActions: QuickAction[]
  workStatistics: WorkStatistics
}

/** 模块配置 */
export interface ModuleConfig {
  moduleId: string
  moduleName: string
  isVisible: boolean
  order: number
}

/** 主题配置 */
export interface ThemeConfig {
  primaryColor: string
  fontSize: 'SMALL' | 'MEDIUM' | 'LARGE'
  mode: 'LIGHT' | 'DARK'
  layout: 'ONE_COLUMN' | 'TWO_COLUMN' | 'THREE_COLUMN'
}

/** 工作台配置DTO */
export interface WorkbenchConfigDTO {
  userId: string
  modules?: ModuleConfig[]
  theme: ThemeConfig
  quickActions: string[]
}

// ==================== API 接口 ====================

/**
 * 获取完整工作台数据
 */
export function getWorkbench() {
  return request<WorkbenchVO>({
    url: '/api/v1/workbench',
    method: 'get'
  })
}

/**
 * 获取待办任务
 */
export function getTodoTasks(limit?: number) {
  return request<TodoTasks>({
    url: '/api/v1/workbench/todo-tasks',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取近期文档
 */
export function getRecentDocuments(limit?: number) {
  return request<RecentDocuments>({
    url: '/api/v1/workbench/recent-documents',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取我的项目
 */
export function getMyProjects(limit?: number) {
  return request<MyProject[]>({
    url: '/api/v1/workbench/my-projects',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取收藏模板
 */
export function getFavoriteTemplates(limit?: number) {
  return request<FavoriteTemplate[]>({
    url: '/api/v1/workbench/favorite-templates',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取系统通知
 */
export function getSystemNotifications(limit?: number) {
  return request<SystemNotifications>({
    url: '/api/v1/workbench/system-notifications',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取快捷操作
 */
export function getQuickActions() {
  return request<QuickAction[]>({
    url: '/api/v1/workbench/quick-actions',
    method: 'get'
  })
}

/**
 * 获取工作统计
 */
export function getWorkStatistics() {
  return request<WorkStatistics>({
    url: '/api/v1/workbench/work-statistics',
    method: 'get'
  })
}

/**
 * 保存工作台配置
 */
export function saveWorkbenchConfig(config: WorkbenchConfigDTO) {
  return request<void>({
    url: '/api/v1/workbench/config',
    method: 'post',
    data: config
  })
}

/**
 * 获取工作台配置
 */
export function getWorkbenchConfig() {
  return request<WorkbenchConfigDTO>({
    url: '/api/v1/workbench/config',
    method: 'get'
  })
}

/**
 * 标记通知已读
 */
export function markNotificationAsRead(notificationId: number) {
  return request<void>({
    url: `/api/v1/workbench/notifications/${notificationId}/read`,
    method: 'put'
  })
}

/**
 * 添加模板收藏
 */
export function addTemplateFavorite(templateId: number) {
  return request<void>({
    url: `/api/v1/workbench/templates/${templateId}/favorite`,
    method: 'post'
  })
}

/**
 * 移除模板收藏
 */
export function removeTemplateFavorite(templateId: number) {
  return request<void>({
    url: `/api/v1/workbench/templates/${templateId}/favorite`,
    method: 'delete'
  })
}

export default {
  getWorkbench,
  getTodoTasks,
  getRecentDocuments,
  getMyProjects,
  getFavoriteTemplates,
  getSystemNotifications,
  getQuickActions,
  getWorkStatistics,
  saveWorkbenchConfig,
  getWorkbenchConfig,
  markNotificationAsRead,
  addTemplateFavorite,
  removeTemplateFavorite
}
