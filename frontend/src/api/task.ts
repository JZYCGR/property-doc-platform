import request from '@/utils/request'

// ==================== 类型定义 ====================

/** 任务类型 */
export type TaskType =
  | 'APPROVAL'
  | 'DOCUMENT_EDIT'
  | 'DOCUMENT_REVIEW'
  | 'PROJECT_TASK'
  | 'RISK_HANDLING'
  | 'CONTRACT_REVIEW'
  | 'PROCUREMENT_APPROVAL'
  | 'OTHER'

/** 任务状态 */
export type TaskStatus =
  | 'PENDING'
  | 'IN_PROGRESS'
  | 'OVERDUE'
  | 'COMPLETED'
  | 'REJECTED'
  | 'TRANSFERRED'
  | 'CANCELLED'

/** 优先级 */
export type Priority = 'HIGH' | 'MEDIUM' | 'LOW'

/** 审批结果 */
export type ApprovalResult = 'APPROVED' | 'REJECTED' | 'TRANSFERRED' | 'PENDING'

/** 任务信息 */
export interface TaskVO {
  taskId: number
  title: string
  description: string
  type: TaskType
  status: TaskStatus
  priority: Priority
  projectId?: string
  projectName?: string
  documentId?: string
  documentName?: string
  applicant: string
  applicantName: string
  applicantAvatar?: string
  currentApprover?: string
  currentApproverName?: string
  createTime: string
  dueTime: string
  updateTime: string
  remainingDays: number
  isOverdue: boolean
  isUrgent: boolean
  isFavorite: boolean
  tags?: string[]
  link: string
}

/** 附件信息 */
export interface Attachment {
  fileId: number
  fileName: string
  fileType: string
  fileSize: number
  url: string
  uploadBy: string
  uploadTime: string
}

/** 审批历史 */
export interface ApprovalHistory {
  nodeId: number
  nodeName: string
  approver: string
  approverName: string
  approverAvatar?: string
  result: ApprovalResult
  opinion: string
  approvalTime?: string
  attachments?: Attachment[]
}

/** 工作流节点 */
export interface WorkflowNode {
  nodeId: string
  nodeName: string
  nodeType: string
  approvers: string[]
  status: string
  sequence: number
}

/** 工作流信息 */
export interface WorkflowInfo {
  workflowId: string
  workflowName: string
  currentNode: string
  totalNodes: number
  completedNodes: number
  nodes: WorkflowNode[]
}

/** 任务详情 */
export interface TaskDetail {
  taskId: number
  title: string
  description: string
  type: TaskType
  status: TaskStatus
  priority: Priority
  content: string
  projectId?: string
  projectName?: string
  documentId?: string
  documentName?: string
  documentNo?: string
  applicant: string
  applicantName: string
  applicantAvatar?: string
  applicantDepartment?: string
  currentApprover?: string
  currentNode?: string
  createTime: string
  dueTime: string
  updateTime: string
  remainingDays: number
  isOverdue: boolean
  attachments: Attachment[]
  history: ApprovalHistory[]
  workflow: WorkflowInfo
}

/** 类型统计 */
export interface TypeStatistics {
  approvalCount: number
  documentEditCount: number
  documentReviewCount: number
  projectTaskCount: number
  riskHandlingCount: number
  otherCount: number
}

/** 优先级统计 */
export interface PriorityStatistics {
  highCount: number
  mediumCount: number
  lowCount: number
}

/** 任务统计 */
export interface TaskStatistics {
  totalCount: number
  pendingCount: number
  inProgressCount: number
  overdueCount: number
  urgentCount: number
  todayCount: number
  weekCount: number
  typeStatistics: TypeStatistics
  priorityStatistics: PriorityStatistics
}

/** 任务查询条件 */
export interface TaskQueryDTO {
  keyword?: string
  types?: TaskType[]
  statuses?: TaskStatus[]
  priorities?: Priority[]
  projectIds?: string[]
  createTimeStart?: string
  createTimeEnd?: string
  dueTimeStart?: string
  dueTimeEnd?: string
  isOverdue?: boolean
  isUrgent?: boolean
  isFavorite?: boolean
  applicant?: string
  currentApprover?: string
  sortField?: string
  sortOrder?: 'ASC' | 'DESC'
  page?: number
  pageSize?: number
}

/** 审批操作 */
export interface ApprovalActionDTO {
  taskId?: number
  approvalResult: 'approve' | 'reject' | 'transfer' | 'defer'
  opinion: string
  transferTo?: string
  transferReason?: string
  attachmentIds?: number[]
  notifyRelated?: boolean
  signature?: string
}

/** 分页结果 */
export interface PageResult<T> {
  data: T[]
  total: number
  page: number
  pageSize: number
}

// ==================== API 接口 ====================

/**
 * 查询待办任务
 */
export function queryTasks(queryDTO: TaskQueryDTO) {
  return request<PageResult<TaskVO>>({
    url: '/api/v1/tasks/query',
    method: 'post',
    data: queryDTO
  })
}

/**
 * 获取任务详情
 */
export function getTaskDetail(taskId: number) {
  return request<TaskDetail>({
    url: `/api/v1/tasks/${taskId}`,
    method: 'get'
  })
}

/**
 * 获取任务统计
 */
export function getTaskStatistics() {
  return request<TaskStatistics>({
    url: '/api/v1/tasks/statistics',
    method: 'get'
  })
}

/**
 * 获取审批历史
 */
export function getApprovalHistory(taskId: number) {
  return request<ApprovalHistory[]>({
    url: `/api/v1/tasks/${taskId}/history`,
    method: 'get'
  })
}

/**
 * 执行审批
 */
export function executeApproval(taskId: number, actionDTO: ApprovalActionDTO) {
  return request<void>({
    url: `/api/v1/tasks/${taskId}/approve`,
    method: 'post',
    data: actionDTO
  })
}

/**
 * 批量审批
 */
export function batchApproval(taskIds: number[], approvalResult: string, opinion?: string) {
  return request<void>({
    url: '/api/v1/tasks/batch-approve',
    method: 'post',
    params: { taskIds, approvalResult, opinion }
  })
}

/**
 * 收藏/取消收藏任务
 */
export function toggleFavorite(taskId: number, favorite: boolean) {
  return request<void>({
    url: `/api/v1/tasks/${taskId}/favorite`,
    method: 'put',
    params: { favorite }
  })
}

/**
 * 标记已读
 */
export function markAsRead(taskId: number) {
  return request<void>({
    url: `/api/v1/tasks/${taskId}/read`,
    method: 'put'
  })
}

/**
 * 批量标记已读
 */
export function batchMarkAsRead(taskIds: number[]) {
  return request<void>({
    url: '/api/v1/tasks/batch-read',
    method: 'put',
    params: { taskIds }
  })
}

/**
 * 转交任务
 */
export function transferTask(taskId: number, transferTo: string, reason: string) {
  return request<void>({
    url: `/api/v1/tasks/${taskId}/transfer`,
    method: 'post',
    params: { transferTo, reason }
  })
}

/**
 * 获取我发起的任务
 */
export function getMyInitiatedTasks(queryDTO: TaskQueryDTO) {
  return request<PageResult<TaskVO>>({
    url: '/api/v1/tasks/my-initiated',
    method: 'post',
    data: queryDTO
  })
}

/**
 * 获取我处理过的任务
 */
export function getMyProcessedTasks(queryDTO: TaskQueryDTO) {
  return request<PageResult<TaskVO>>({
    url: '/api/v1/tasks/my-processed',
    method: 'post',
    data: queryDTO
  })
}

/**
 * 校验权限
 */
export function checkPermission(taskId: number, userId: string) {
  return request<boolean>({
    url: `/api/v1/tasks/${taskId}/permission`,
    method: 'get',
    params: { userId }
  })
}

/**
 * 导出任务列表
 */
export function exportTasks(queryDTO: TaskQueryDTO) {
  return request<string>({
    url: '/api/v1/tasks/export',
    method: 'post',
    data: queryDTO
  })
}

export default {
  queryTasks,
  getTaskDetail,
  getTaskStatistics,
  getApprovalHistory,
  executeApproval,
  batchApproval,
  toggleFavorite,
  markAsRead,
  batchMarkAsRead,
  transferTask,
  getMyInitiatedTasks,
  getMyProcessedTasks,
  checkPermission,
  exportTasks
}
