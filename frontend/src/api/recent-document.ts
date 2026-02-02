import request from '@/utils/request'

// ==================== 类型定义 ====================

/** 文档状态 */
export type DocumentStatus =
  | 'DRAFT'
  | 'EDITING'
  | 'REVIEWING'
  | 'APPROVED'
  | 'ARCHIVED'
  | 'DELETED'

/** 活动类型 */
export type ActivityType =
  | 'CREATE'
  | 'EDIT'
  | 'COMMENT'
  | 'SHARE'
  | 'ARCHIVE'
  | 'VERSION'

/** 时间范围 */
export type TimeRange =
  | 'TODAY'
  | 'YESTERDAY'
  | 'LAST_7_DAYS'
  | 'LAST_30_DAYS'
  | 'THIS_MONTH'
  | 'LAST_MONTH'
  | 'CUSTOM'

/** 协作者信息 */
export interface Collaborator {
  userId: string
  userName: string
  avatar?: string
  role: string
  isOnline: boolean
  lastActiveTime?: string
}

/** 近期文档信息 */
export interface RecentDocumentVO {
  documentId: number
  documentNo: string
  documentName: string
  documentType: string
  status: DocumentStatus
  projectId?: string
  projectName?: string
  templateId?: string
  templateName?: string
  category: string
  version: number
  fileSize: number
  fileUrl: string
  thumbnailUrl?: string
  creator: string
  creatorName: string
  creatorAvatar?: string
  lastEditor?: string
  lastEditorName?: string
  lastEditorAvatar?: string
  createTime: string
  updateTime: string
  lastAccessTime: string
  lastEditTime?: string
  isCollaborative: boolean
  collaborators?: Collaborator[]
  isArchived: boolean
  isFavorite: boolean
  isShared: boolean
  hasNewVersion: boolean
  tags?: string[]
  description?: string
}

/** 文档活动 */
export interface DocumentActivity {
  activityId: number
  type: ActivityType
  userId: string
  userName: string
  userAvatar?: string
  content: string
  details?: string
  activityTime: string
}

/** 版本历史 */
export interface VersionHistory {
  versionId: number
  versionNumber: number
  versionName: string
  changeLog: string
  userId: string
  userName: string
  userAvatar?: string
  fileSize: number
  fileUrl: string
  createTime: string
}

/** 文档详情 */
export interface DocumentDetail {
  documentId: number
  documentNo: string
  documentName: string
  documentType: string
  status: DocumentStatus
  content: string
  summary: string
  projectId?: string
  projectName?: string
  templateId?: string
  templateName?: string
  category: string
  version: number
  fileSize: number
  fileUrl: string
  thumbnailUrl?: string
  creator: string
  creatorName: string
  creatorAvatar?: string
  creatorDepartment?: string
  createTime: string
  updateTime: string
  lastAccessTime: string
  lastEditTime?: string
  isCollaborative: boolean
  collaborators?: Collaborator[]
  isArchived: boolean
  isFavorite: boolean
  isShared: boolean
  accessCount: number
  editCount: number
  tags?: string[]
  description?: string
  activities: DocumentActivity[]
  versions: VersionHistory[]
}

/** 类型统计 */
export interface TypeStatistics {
  contractCount: number
  reportCount: number
  planCount: number
  noticeCount: number
  otherCount: number
}

/** 分类统计 */
export interface CategoryStatistics {
  legalCount: number
  procurementCount: number
  hrCount: number
  financeCount: number
  operationCount: number
  otherCount: number
}

/** 文档统计 */
export interface DocumentStatistics {
  totalCount: number
  draftCount: number
  editingCount: number
  reviewingCount: number
  archivedCount: number
  todayCount: number
  weekCount: number
  monthCount: number
  typeStatistics: TypeStatistics
  categoryStatistics: CategoryStatistics
}

/** 文档查询条件 */
export interface RecentDocumentQueryDTO {
  keyword?: string
  documentTypes?: string[]
  statuses?: DocumentStatus[]
  categories?: string[]
  projectIds?: string[]
  createTimeStart?: string
  createTimeEnd?: string
  accessTimeStart?: string
  accessTimeEnd?: string
  editTimeStart?: string
  editTimeEnd?: string
  isCollaborative?: boolean
  isArchived?: boolean
  isFavorite?: boolean
  isShared?: boolean
  hasNewVersion?: boolean
  creator?: string
  lastEditor?: string
  tags?: string[]
  timeRange?: TimeRange
  sortField?: string
  sortOrder?: 'ASC' | 'DESC'
  page?: number
  pageSize?: number
}

/** 文档操作 */
export interface DocumentActionDTO {
  documentId: number
  action: 'view' | 'edit' | 'download' | 'share' | 'archive' | 'delete' | 'favorite' | 'restore'
  shareToUsers?: string[]
  sharePermission?: 'view' | 'edit'
  shareMessage?: string
  archiveReason?: string
  forceDelete?: boolean
  deleteReason?: string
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
 * 查询近期文档
 */
export function queryRecentDocuments(queryDTO: RecentDocumentQueryDTO) {
  return request<PageResult<RecentDocumentVO>>({
    url: '/api/v1/recent-documents/query',
    method: 'post',
    data: queryDTO
  })
}

/**
 * 获取文档详情
 */
export function getDocumentDetail(documentId: number) {
  return request<DocumentDetail>({
    url: `/api/v1/recent-documents/${documentId}`,
    method: 'get'
  })
}

/**
 * 获取文档统计
 */
export function getDocumentStatistics() {
  return request<DocumentStatistics>({
    url: '/api/v1/recent-documents/statistics',
    method: 'get'
  })
}

/**
 * 获取文档动态
 */
export function getDocumentActivities(documentId: number, limit = 10) {
  return request<DocumentActivity[]>({
    url: `/api/v1/recent-documents/${documentId}/activities`,
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取版本历史
 */
export function getVersionHistory(documentId: number) {
  return request<VersionHistory[]>({
    url: `/api/v1/recent-documents/${documentId}/versions`,
    method: 'get'
  })
}

/**
 * 执行文档操作
 */
export function executeDocumentAction(actionDTO: DocumentActionDTO) {
  return request<void>({
    url: '/api/v1/recent-documents/action',
    method: 'post',
    data: actionDTO
  })
}

/**
 * 批量操作文档
 */
export function batchDocumentAction(documentIds: number[], action: string) {
  return request<void>({
    url: '/api/v1/recent-documents/batch-action',
    method: 'post',
    params: { documentIds, action }
  })
}

/**
 * 收藏/取消收藏文档
 */
export function toggleFavorite(documentId: number, favorite: boolean) {
  return request<void>({
    url: `/api/v1/recent-documents/${documentId}/favorite`,
    method: 'put',
    params: { favorite }
  })
}

/**
 * 归档文档
 */
export function archiveDocument(documentId: number, reason?: string) {
  return request<void>({
    url: `/api/v1/recent-documents/${documentId}/archive`,
    method: 'post',
    params: { reason }
  })
}

/**
 * 分享文档
 */
export function shareDocument(
  documentId: number,
  shareToUsers: string[],
  permission: string,
  message?: string
) {
  return request<void>({
    url: `/api/v1/recent-documents/${documentId}/share`,
    method: 'post',
    params: { shareToUsers, permission, message }
  })
}

/**
 * 下载文档
 */
export function downloadDocument(documentId: number) {
  return request<string>({
    url: `/api/v1/recent-documents/${documentId}/download`,
    method: 'get'
  })
}

/**
 * 预览文档
 */
export function previewDocument(documentId: number) {
  return request<string>({
    url: `/api/v1/recent-documents/${documentId}/preview`,
    method: 'get'
  })
}

/**
 * 记录访问
 */
export function recordAccess(documentId: number) {
  return request<void>({
    url: `/api/v1/recent-documents/${documentId}/access`,
    method: 'post'
  })
}

/**
 * 获取协作者
 */
export function getCollaborators(documentId: number) {
  return request<Collaborator[]>({
    url: `/api/v1/recent-documents/${documentId}/collaborators`,
    method: 'get'
  })
}

/**
 * 导出文档列表
 */
export function exportDocuments(queryDTO: RecentDocumentQueryDTO) {
  return request<string>({
    url: '/api/v1/recent-documents/export',
    method: 'post',
    data: queryDTO
  })
}

/**
 * 版本对比
 */
export function compareVersions(documentId: number, version1: number, version2: number) {
  return request<string>({
    url: `/api/v1/recent-documents/${documentId}/compare`,
    method: 'get',
    params: { version1, version2 }
  })
}

export default {
  queryRecentDocuments,
  getDocumentDetail,
  getDocumentStatistics,
  getDocumentActivities,
  getVersionHistory,
  executeDocumentAction,
  batchDocumentAction,
  toggleFavorite,
  archiveDocument,
  shareDocument,
  downloadDocument,
  previewDocument,
  recordAccess,
  getCollaborators,
  exportDocuments,
  compareVersions
}
