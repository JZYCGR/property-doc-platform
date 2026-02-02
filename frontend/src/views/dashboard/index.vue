<template>
  <div class="dashboard-container">
    <!-- 顶部刷新按钮 -->
    <div class="dashboard-header">
      <div class="header-left">
        <h2>数据看板</h2>
        <span class="update-time">最后更新: {{ updateTime }}</span>
      </div>
      <el-button
        type="primary"
        :icon="RefreshRight"
        :loading="loading"
        @click="handleRefresh"
      >
        刷新数据
      </el-button>
    </div>

    <el-skeleton :loading="loading" animated>
      <template #template>
        <div class="skeleton-cards">
          <el-skeleton-item v-for="i in 5" :key="i" variant="rect" style="height: 120px" />
        </div>
      </template>

      <template #default>
        <!-- 统计指标卡片 -->
        <el-row :gutter="20" class="stats-row">
          <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
            <el-card class="stat-card" shadow="hover" @click="navigateTo('/workflow/todo')">
              <div class="stat-content">
                <div class="stat-icon todo">
                  <el-icon :size="40"><Bell /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ statistics.todoCount || 0 }}</div>
                  <div class="stat-label">待办任务</div>
                </div>
              </div>
              <div class="stat-footer">
                <el-icon><Right /></el-icon>
              </div>
            </el-card>
          </el-col>

          <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
            <el-card class="stat-card" shadow="hover" @click="navigateTo('/document/list')">
              <div class="stat-content">
                <div class="stat-icon document">
                  <el-icon :size="40"><Document /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ statistics.weekDocumentCount || 0 }}</div>
                  <div class="stat-label">本周文档</div>
                </div>
              </div>
              <div class="stat-footer">
                <el-icon><Right /></el-icon>
              </div>
            </el-card>
          </el-col>

          <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
            <el-card class="stat-card" shadow="hover" @click="navigateTo('/workflow/todo')">
              <div class="stat-content">
                <div class="stat-icon approval">
                  <el-icon :size="40"><Connection /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ statistics.approvalInProgressCount || 0 }}</div>
                  <div class="stat-label">审批中</div>
                </div>
              </div>
              <div class="stat-footer">
                <el-icon><Right /></el-icon>
              </div>
            </el-card>
          </el-col>

          <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon risk">
                  <el-icon :size="40"><Warning /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ statistics.riskWarningCount || 0 }}</div>
                  <div class="stat-label">风险预警</div>
                </div>
              </div>
              <div class="stat-footer">
                <el-icon><Right /></el-icon>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 图表区域 -->
        <el-row :gutter="20" class="chart-row">
          <!-- 审批趋势图 -->
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-card class="chart-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>流程审批趋势（近30天）</span>
                  <el-tag type="info" size="small">申请数 & 通过率</el-tag>
                </div>
              </template>
              <div ref="approvalTrendChartRef" class="chart-container"></div>
            </el-card>
          </el-col>

          <!-- 文档统计柱状图 -->
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-card class="chart-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>文档生成统计（本月 vs 上月）</span>
                  <el-tag type="success" size="small">按文档类型</el-tag>
                </div>
              </template>
              <div ref="documentStatsChartRef" class="chart-container"></div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" class="chart-row">
          <!-- 风险雷达图 -->
          <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="8">
            <el-card class="chart-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>风险雷达</span>
                  <el-tag type="danger" size="small">风险等级</el-tag>
                </div>
              </template>
              <div ref="riskRadarChartRef" class="chart-container-small"></div>
            </el-card>
          </el-col>

          <!-- 项目进度 -->
          <el-col :xs="24" :sm="24" :md="12" :lg="16" :xl="16">
            <el-card class="chart-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>项目进度概览</span>
                  <el-link type="primary" @click="navigateTo('/project/list')">查看全部</el-link>
                </div>
              </template>
              <div class="project-list">
                <div
                  v-for="project in projectProgress"
                  :key="project.projectId"
                  class="project-item"
                >
                  <div class="project-header">
                    <div class="project-info">
                      <span class="project-name">{{ project.projectName }}</span>
                      <el-tag
                        :type="getProjectStatusType(project.status)"
                        size="small"
                      >
                        {{ getProjectStatusText(project.status) }}
                      </el-tag>
                      <el-tag v-if="project.isDelayed" type="danger" size="small">
                        延期{{ project.delayedDays }}天
                      </el-tag>
                    </div>
                    <span class="project-progress-value">{{ project.progress }}%</span>
                  </div>
                  <el-progress
                    :percentage="project.progress"
                    :status="project.isDelayed ? 'exception' : undefined"
                    :stroke-width="12"
                  />
                  <div class="project-footer">
                    <span class="project-date">{{ project.startDate }} ~ {{ project.endDate }}</span>
                    <span class="project-manager">负责人: {{ project.managerName }}</span>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 近期动态 -->
        <el-row :gutter="20" class="activity-row">
          <!-- 最新草稿 -->
          <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>最新草稿</span>
                  <el-link type="primary" @click="navigateTo('/document/draft')">更多</el-link>
                </div>
              </template>
              <el-timeline>
                <el-timeline-item
                  v-for="draft in recentActivities.recentDrafts"
                  :key="draft.id"
                  :timestamp="draft.createTime"
                  placement="top"
                >
                  <div class="activity-item">
                    <div class="activity-title">{{ draft.docName }}</div>
                    <div class="activity-meta">
                      <el-tag size="small">{{ draft.docType }}</el-tag>
                      <span>{{ draft.createBy }}</span>
                    </div>
                  </div>
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </el-col>

          <!-- 待审批 -->
          <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>待审批流程</span>
                  <el-badge :value="statistics.todoCount" class="badge-item" />
                </div>
              </template>
              <el-timeline>
                <el-timeline-item
                  v-for="approval in recentActivities.pendingApprovals"
                  :key="approval.id"
                  :timestamp="approval.startTime"
                  placement="top"
                  :type="approval.priority === 'HIGH' ? 'danger' : 'primary'"
                >
                  <div class="activity-item">
                    <div class="activity-title">{{ approval.title }}</div>
                    <div class="activity-meta">
                      <el-tag size="small">{{ approval.processType }}</el-tag>
                      <span>等待{{ approval.waitingDays }}天</span>
                    </div>
                    <el-button
                      link
                      type="primary"
                      size="small"
                      @click="navigateTo('/workflow/todo')"
                    >
                      立即处理
                    </el-button>
                  </div>
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </el-col>

          <!-- 重要通知 -->
          <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
            <el-card shadow="hover">
              <template #header>
                <span>系统通知</span>
              </template>
              <el-timeline>
                <el-timeline-item
                  v-for="notice in recentActivities.importantNotices"
                  :key="notice.id"
                  :timestamp="notice.publishTime"
                  placement="top"
                  :type="getNoticeType(notice.type)"
                >
                  <div class="activity-item">
                    <div class="activity-title">{{ notice.title }}</div>
                    <div class="activity-content">{{ notice.content }}</div>
                  </div>
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </el-col>
        </el-row>

        <!-- 高风险项目列表 -->
        <el-row v-if="riskRadar.highRiskItems && riskRadar.highRiskItems.length > 0" :gutter="20">
          <el-col :span="24">
            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>🚨 高风险项提醒</span>
                  <el-tag type="danger">{{ riskRadar.highRiskItems.length }} 项</el-tag>
                </div>
              </template>
              <el-alert
                v-for="item in riskRadar.highRiskItems"
                :key="item.title"
                :title="`【${item.category}】${item.title}`"
                :type="item.level === 'HIGH' ? 'error' : 'warning'"
                :description="item.description"
                show-icon
                :closable="false"
                class="risk-alert"
              >
                <template #default>
                  <el-button link type="primary" @click="navigateTo(item.link)">
                    查看详情 <el-icon><Right /></el-icon>
                  </el-button>
                </template>
              </el-alert>
            </el-card>
          </el-col>
        </el-row>
      </template>
    </el-skeleton>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { RefreshRight, Bell, Document, Connection, Warning, Right } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import * as dashboardApi from '@/api/dashboard'
import dayjs from 'dayjs'

const router = useRouter()

// 数据
const loading = ref(false)
const updateTime = ref('')
const statistics = ref<any>({})
const approvalTrend = ref<any>({})
const documentStatistics = ref<any>({})
const riskRadar = ref<any>({ highRiskItems: [] })
const projectProgress = ref<any[]>([])
const recentActivities = ref<any>({
  recentDrafts: [],
  pendingApprovals: [],
  importantNotices: []
})

// 图表实例
const approvalTrendChartRef = ref<HTMLElement>()
const documentStatsChartRef = ref<HTMLElement>()
const riskRadarChartRef = ref<HTMLElement>()
let approvalTrendChart: echarts.ECharts | null = null
let documentStatsChart: echarts.ECharts | null = null
let riskRadarChart: echarts.ECharts | null = null

// 定时刷新
let refreshTimer: NodeJS.Timeout | null = null

// 加载数据
const loadDashboard = async () => {
  try {
    loading.value = true
    const data = await dashboardApi.getDashboard()

    statistics.value = data.statisticsCards || {}
    approvalTrend.value = data.approvalTrend || {}
    documentStatistics.value = data.documentStatistics || {}
    riskRadar.value = data.riskRadar || { highRiskItems: [] }
    projectProgress.value = data.projectProgress || []
    recentActivities.value = data.recentActivities || {}

    updateTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')

    // 渲染图表
    await nextTick()
    renderCharts()
  } catch (error) {
    console.error('加载数据看板失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 渲染图表
const renderCharts = () => {
  renderApprovalTrendChart()
  renderDocumentStatsChart()
  renderRiskRadarChart()
}

// 审批趋势图
const renderApprovalTrendChart = () => {
  if (!approvalTrendChartRef.value) return

  if (!approvalTrendChart) {
    approvalTrendChart = echarts.init(approvalTrendChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['申请数', '通过率']
    },
    xAxis: {
      type: 'category',
      data: approvalTrend.value.dates || [],
      axisLabel: {
        interval: 4
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '申请数',
        position: 'left'
      },
      {
        type: 'value',
        name: '通过率(%)',
        position: 'right',
        max: 100
      }
    ],
    series: [
      {
        name: '申请数',
        type: 'bar',
        data: approvalTrend.value.applyCount || [],
        itemStyle: {
          color: '#409EFF'
        }
      },
      {
        name: '通过率',
        type: 'line',
        yAxisIndex: 1,
        data: approvalTrend.value.passRate || [],
        smooth: true,
        itemStyle: {
          color: '#67C23A'
        }
      }
    ],
    grid: {
      left: '50px',
      right: '50px',
      bottom: '30px',
      top: '50px'
    }
  }

  approvalTrendChart.setOption(option)
}

// 文档统计柱状图
const renderDocumentStatsChart = () => {
  if (!documentStatsChartRef.value) return

  if (!documentStatsChart) {
    documentStatsChart = echarts.init(documentStatsChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['本月', '上月']
    },
    xAxis: {
      type: 'category',
      data: documentStatistics.value.documentTypes || []
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '本月',
        type: 'bar',
        data: documentStatistics.value.currentMonthCount || [],
        itemStyle: {
          color: '#409EFF'
        }
      },
      {
        name: '上月',
        type: 'bar',
        data: documentStatistics.value.lastMonthCount || [],
        itemStyle: {
          color: '#E6A23C'
        }
      }
    ],
    grid: {
      left: '40px',
      right: '40px',
      bottom: '30px',
      top: '50px'
    }
  }

  documentStatsChart.setOption(option)
}

// 风险雷达图
const renderRiskRadarChart = () => {
  if (!riskRadarChartRef.value) return

  if (!riskRadarChart) {
    riskRadarChart = echarts.init(riskRadarChartRef.value)
  }

  const indicators = (riskRadar.value.dimensions || []).map((name: string) => ({
    name,
    max: 100
  }))

  const option = {
    tooltip: {},
    radar: {
      indicator: indicators,
      radius: '65%'
    },
    series: [
      {
        type: 'radar',
        data: [
          {
            value: riskRadar.value.riskValues || [],
            name: '风险值',
            areaStyle: {
              color: 'rgba(245, 108, 108, 0.3)'
            },
            itemStyle: {
              color: '#F56C6C'
            }
          }
        ]
      }
    ]
  }

  riskRadarChart.setOption(option)
}

// 刷新数据
const handleRefresh = async () => {
  await loadDashboard()
  ElMessage.success('数据已刷新')
}

// 跳转
const navigateTo = (path: string) => {
  router.push(path)
}

// 项目状态
const getProjectStatusType = (status: string) => {
  const map: Record<string, any> = {
    ONGOING: 'success',
    PAUSED: 'warning',
    COMPLETED: 'info',
    PLANNING: 'info'
  }
  return map[status] || 'info'
}

const getProjectStatusText = (status: string) => {
  const map: Record<string, string> = {
    ONGOING: '进行中',
    PAUSED: '已暂停',
    COMPLETED: '已完成',
    PLANNING: '筹备中'
  }
  return map[status] || status
}

// 通知类型
const getNoticeType = (type: string) => {
  const map: Record<string, any> = {
    SYSTEM: 'warning',
    FEATURE: 'success',
    UPDATE: 'info'
  }
  return map[type] || 'primary'
}

// 响应式处理
const handleResize = () => {
  approvalTrendChart?.resize()
  documentStatsChart?.resize()
  riskRadarChart?.resize()
}

onMounted(() => {
  loadDashboard()

  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)

  // 设置定时刷新（每5分钟）
  refreshTimer = setInterval(() => {
    loadDashboard()
  }, 5 * 60 * 1000)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)

  if (refreshTimer) {
    clearInterval(refreshTimer)
  }

  // 销毁图表实例
  approvalTrendChart?.dispose()
  documentStatsChart?.dispose()
  riskRadarChart?.dispose()
})
</script>

<style scoped lang="scss">
.dashboard-container {
  padding: 0;

  .dashboard-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    .header-left {
      h2 {
        margin: 0;
        font-size: 24px;
        font-weight: 600;
      }

      .update-time {
        margin-left: 15px;
        color: #909399;
        font-size: 14px;
      }
    }
  }

  .skeleton-cards {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 20px;
  }

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
      }

      .stat-content {
        display: flex;
        align-items: center;
        gap: 20px;

        .stat-icon {
          width: 70px;
          height: 70px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;

          &.todo {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
          }

          &.document {
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
            color: #fff;
          }

          &.approval {
            background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
            color: #fff;
          }

          &.risk {
            background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
            color: #fff;
          }
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 32px;
            font-weight: 700;
            color: #303133;
            line-height: 1;
          }

          .stat-label {
            margin-top: 8px;
            color: #909399;
            font-size: 14px;
          }
        }
      }

      .stat-footer {
        margin-top: 15px;
        padding-top: 15px;
        border-top: 1px solid #f0f0f0;
        text-align: right;
        color: #409EFF;
      }
    }
  }

  .chart-row {
    margin-bottom: 20px;

    .chart-card {
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .chart-container {
        height: 350px;
      }

      .chart-container-small {
        height: 300px;
      }

      .project-list {
        .project-item {
          padding: 15px 0;
          border-bottom: 1px solid #f0f0f0;

          &:last-child {
            border-bottom: none;
          }

          .project-header {
            display: flex;
            justify-content: space-between;
            margin-bottom: 10px;

            .project-info {
              display: flex;
              align-items: center;
              gap: 10px;

              .project-name {
                font-weight: 600;
                color: #303133;
              }
            }

            .project-progress-value {
              font-size: 18px;
              font-weight: 700;
              color: #409EFF;
            }
          }

          .project-footer {
            display: flex;
            justify-content: space-between;
            margin-top: 10px;
            font-size: 13px;
            color: #909399;
          }
        }
      }
    }
  }

  .activity-row {
    margin-bottom: 20px;

    .activity-item {
      .activity-title {
        font-weight: 600;
        color: #303133;
        margin-bottom: 5px;
      }

      .activity-content {
        color: #606266;
        font-size: 13px;
        margin: 5px 0;
      }

      .activity-meta {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-top: 5px;
        font-size: 13px;
        color: #909399;
      }
    }
  }

  .risk-alert {
    margin-bottom: 10px;

    &:last-child {
      margin-bottom: 0;
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .badge-item {
    margin-left: 10px;
  }
}

// 响应式
@media (max-width: 768px) {
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start !important;
    gap: 10px;

    .header-left {
      h2 {
        font-size: 20px;
      }
    }
  }

  .chart-container,
  .chart-container-small {
    height: 250px !important;
  }
}
</style>
