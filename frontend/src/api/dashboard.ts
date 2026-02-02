import request from '@/utils/request'

/**
 * 数据看板API
 */

// 获取完整数据看板
export const getDashboard = () => {
  return request({
    url: '/api/v1/dashboard',
    method: 'get'
  })
}

// 获取统计指标
export const getStatistics = () => {
  return request({
    url: '/api/v1/dashboard/statistics',
    method: 'get'
  })
}

// 获取审批趋势
export const getApprovalTrend = () => {
  return request({
    url: '/api/v1/dashboard/approval-trend',
    method: 'get'
  })
}

// 获取文档统计
export const getDocumentStatistics = () => {
  return request({
    url: '/api/v1/dashboard/document-statistics',
    method: 'get'
  })
}

// 获取风险雷达
export const getRiskRadar = () => {
  return request({
    url: '/api/v1/dashboard/risk-radar',
    method: 'get'
  })
}

// 获取项目进度
export const getProjectProgress = () => {
  return request({
    url: '/api/v1/dashboard/project-progress',
    method: 'get'
  })
}

// 获取近期动态
export const getRecentActivities = () => {
  return request({
    url: '/api/v1/dashboard/recent-activities',
    method: 'get'
  })
}

// 刷新数据看板
export const refreshDashboard = () => {
  return request({
    url: '/api/v1/dashboard/refresh',
    method: 'post'
  })
}
