<template>
  <div class="workbench-container">
    <!-- 用户信息卡片 -->
    <el-card class="user-info-card" shadow="hover">
      <div class="user-header">
        <el-avatar :size="80" :src="userInfo.avatar" />
        <div class="user-details">
          <div class="greeting">
            <span class="greeting-text">{{ userInfo.greeting }}，{{ userInfo.realName }}</span>
            <el-tag type="info" size="small">{{ userInfo.position }}</el-tag>
          </div>
          <div class="user-meta">
            <el-icon><OfficeBuilding /></el-icon>
            <span>{{ userInfo.departmentName }}</span>
            <el-divider direction="vertical" />
            <el-icon><Clock /></el-icon>
            <span>上次登录: {{ userInfo.lastLoginTime }}</span>
          </div>
        </div>
        <div class="user-actions">
          <el-button type="primary" :icon="Refresh" @click="handleRefresh" :loading="loading">
            刷新数据
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 主内容区 - 三列布局 -->
    <div class="workbench-content">
      <!-- 左列 -->
      <div class="left-column">
        <!-- 待办任务 -->
        <el-card class="module-card todo-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span><el-icon><Checked /></el-icon> 待办任务</span>
              <el-badge :value="todoTasks.urgentCount" type="danger">
                <el-tag type="danger" size="small">紧急</el-tag>
              </el-badge>
            </div>
          </template>
          <div class="todo-stats">
            <div class="stat-item">
              <span class="stat-value">{{ todoTasks.totalCount }}</span>
              <span class="stat-label">全部</span>
            </div>
            <div class="stat-item">
              <span class="stat-value text-danger">{{ todoTasks.urgentCount }}</span>
              <span class="stat-label">紧急</span>
            </div>
            <div class="stat-item">
              <span class="stat-value text-warning">{{ todoTasks.dueSoonCount }}</span>
              <span class="stat-label">即将到期</span>
            </div>
          </div>
          <el-divider />
          <div class="todo-list">
            <div
              v-for="item in todoTasks.items.slice(0, 5)"
              :key="item.id"
              class="todo-item"
              :class="{ 'is-overdue': item.isOverdue }"
              @click="navigateTo(item.link)"
            >
              <div class="todo-header">
                <el-tag :type="getPriorityType(item.priority)" size="small">
                  {{ getPriorityText(item.priority) }}
                </el-tag>
                <el-tag :type="getTaskTypeColor(item.type)" size="small" effect="plain">
                  {{ getTaskTypeText(item.type) }}
                </el-tag>
                <span v-if="item.isOverdue" class="overdue-badge">已逾期</span>
              </div>
              <div class="todo-title">{{ item.title }}</div>
              <div class="todo-meta">
                <span><el-icon><User /></el-icon> {{ item.assignBy }}</span>
                <span><el-icon><Clock /></el-icon> 剩余 {{ item.remainingDays }} 天</span>
              </div>
            </div>
          </div>
          <el-button text type="primary" class="view-all-btn" @click="navigateTo('/workflow/todo')">
            查看全部 →
          </el-button>
        </el-card>

        <!-- 工作统计 -->
        <el-card class="module-card statistics-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span><el-icon><DataAnalysis /></el-icon> 工作统计</span>
            </div>
          </template>
          <div class="stat-grid">
            <div class="stat-box">
              <div class="stat-icon today"><el-icon><Document /></el-icon></div>
              <div class="stat-content">
                <div class="stat-num">{{ workStatistics.todayDocuments }}</div>
                <div class="stat-text">今日文档</div>
              </div>
            </div>
            <div class="stat-box">
              <div class="stat-icon week"><el-icon><Files /></el-icon></div>
              <div class="stat-content">
                <div class="stat-num">{{ workStatistics.weekDocuments }}</div>
                <div class="stat-text">本周文档</div>
              </div>
            </div>
            <div class="stat-box">
              <div class="stat-icon task"><el-icon><List /></el-icon></div>
              <div class="stat-content">
                <div class="stat-num">{{ workStatistics.todayTasks }}</div>
                <div class="stat-text">今日任务</div>
              </div>
            </div>
            <div class="stat-box">
              <div class="stat-icon approval"><el-icon><CircleCheck /></el-icon></div>
              <div class="stat-content">
                <div class="stat-num">{{ workStatistics.pendingApprovals }}</div>
                <div class="stat-text">待审批</div>
              </div>
            </div>
          </div>
          <el-divider />
          <div ref="statisticsChartRef" style="height: 200px;"></div>
        </el-card>
      </div>

      <!-- 中列 -->
      <div class="middle-column">
        <!-- 快捷操作 -->
        <el-card class="module-card quick-actions-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span><el-icon><Lightning /></el-icon> 快捷操作</span>
            </div>
          </template>
          <div class="quick-actions-grid">
            <div
              v-for="action in quickActions.filter(a => a.isVisible)"
              :key="action.id"
              class="quick-action-item"
              :style="{ '--action-color': action.color }"
              @click="navigateTo(action.link)"
            >
              <div class="action-icon">
                <el-icon :color="action.color"><component :is="getIconComponent(action.icon)" /></el-icon>
              </div>
              <div class="action-name">{{ action.name }}</div>
            </div>
          </div>
        </el-card>

        <!-- 近期文档 -->
        <el-card class="module-card documents-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span><el-icon><FolderOpened /></el-icon> 近期文档</span>
              <el-tag size="small">{{ recentDocuments.totalCount }} 份</el-tag>
            </div>
          </template>
          <el-table :data="recentDocuments.items.slice(0, 6)" style="width: 100%" stripe>
            <el-table-column prop="docName" label="文档名称" min-width="200">
              <template #default="{ row }">
                <div class="doc-name-cell">
                  <el-icon><Document /></el-icon>
                  <span>{{ row.docName }}</span>
                  <el-tag v-if="row.isCollaborative" type="warning" size="small" effect="plain">
                    协作
                  </el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="docType" label="类型" width="100">
              <template #default="{ row }">
                <el-tag size="small" effect="plain">{{ row.docType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getDocStatusType(row.status)" size="small">
                  {{ getDocStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="updateTime" label="更新时间" width="160" />
          </el-table>
          <el-button text type="primary" class="view-all-btn" @click="navigateTo('/document/list')">
            查看全部文档 →
          </el-button>
        </el-card>

        <!-- 我的项目 -->
        <el-card class="module-card projects-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span><el-icon><Briefcase /></el-icon> 我的项目</span>
              <el-tag size="small">{{ myProjects.length }} 个</el-tag>
            </div>
          </template>
          <div class="project-list">
            <div
              v-for="project in myProjects"
              :key="project.projectId"
              class="project-item"
              :class="{ 'is-delayed': project.isDelayed }"
            >
              <div class="project-header">
                <span class="project-name">{{ project.projectName }}</span>
                <el-tag :type="getProjectStatusType(project.status)" size="small">
                  {{ getProjectStatusText(project.status) }}
                </el-tag>
              </div>
              <div class="project-progress">
                <el-progress :percentage="project.progress" :status="project.isDelayed ? 'exception' : undefined" />
              </div>
              <div class="project-meta">
                <span><el-icon><User /></el-icon> {{ getRoleText(project.role) }}</span>
                <span><el-icon><Document /></el-icon> {{ project.documentCount }} 份文档</span>
                <span><el-icon><List /></el-icon> {{ project.completedTaskCount }}/{{ project.taskCount }} 任务</span>
              </div>
              <div class="project-milestone" v-if="project.nextMilestone">
                <el-icon><Flag /></el-icon>
                <span>下一里程碑: {{ project.nextMilestone }} ({{ project.nextMilestoneDate }})</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 右列 -->
      <div class="right-column">
        <!-- 系统通知 -->
        <el-card class="module-card notifications-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span><el-icon><Bell /></el-icon> 系统通知</span>
              <el-badge :value="systemNotifications.unreadCount" type="danger" />
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="item in systemNotifications.items.slice(0, 8)"
              :key="item.id"
              :timestamp="item.publishTime"
              :type="getNotificationTimelineType(item.level)"
              placement="top"
            >
              <div class="notification-item" :class="{ 'is-unread': !item.isRead }" @click="handleNotificationClick(item)">
                <div class="notification-header">
                  <span class="notification-title">{{ item.title }}</span>
                  <el-tag :type="getNotificationLevelType(item.level)" size="small">
                    {{ getNotificationLevelText(item.level) }}
                  </el-tag>
                </div>
                <div class="notification-content">{{ item.content }}</div>
                <div class="notification-meta">
                  <span>{{ item.sender }}</span>
                  <el-link v-if="item.link" type="primary" :underline="false">查看详情 →</el-link>
                </div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <!-- 收藏模板 -->
        <el-card class="module-card templates-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span><el-icon><Star /></el-icon> 常用模板</span>
            </div>
          </template>
          <div class="template-grid">
            <div
              v-for="template in favoriteTemplates.filter(t => t.isFavorite).slice(0, 6)"
              :key="template.templateId"
              class="template-item"
              @click="navigateTo(`/template/use?id=${template.templateId}`)"
            >
              <div class="template-icon">
                <el-icon><component :is="getIconComponent(template.icon)" /></el-icon>
              </div>
              <div class="template-info">
                <div class="template-name">{{ template.templateName }}</div>
                <div class="template-meta">
                  <el-icon><View /></el-icon>
                  <span>使用 {{ template.usageCount }} 次</span>
                </div>
              </div>
            </div>
          </div>
          <el-button text type="primary" class="view-all-btn" @click="navigateTo('/template/center')">
            浏览更多模板 →
          </el-button>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Refresh, Checked, User, Clock, DataAnalysis, Document, Files,
  List, CircleCheck, Lightning, FolderOpened, Briefcase, Bell,
  Star, Flag, View, OfficeBuilding, DocumentAdd, ChatDotSquare,
  Warning, DataLine, Folder
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'
import * as workbenchApi from '@/api/workbench'
import type {
  WorkbenchVO, UserInfo, TodoTasks, RecentDocuments,
  MyProject, FavoriteTemplate, SystemNotifications,
  QuickAction, WorkStatistics, NotificationItem
} from '@/api/workbench'

const router = useRouter()

// 数据
const loading = ref(false)
const userInfo = ref<UserInfo>({
  userId: '',
  username: '',
  realName: '',
  avatar: '',
  departmentName: '',
  position: '',
  email: '',
  phone: '',
  tenantName: '',
  greeting: '',
  lastLoginTime: ''
})
const todoTasks = ref<TodoTasks>({ totalCount: 0, urgentCount: 0, dueSoonCount: 0, items: [] })
const recentDocuments = ref<RecentDocuments>({ totalCount: 0, draftCount: 0, reviewingCount: 0, items: [] })
const myProjects = ref<MyProject[]>([])
const favoriteTemplates = ref<FavoriteTemplate[]>([])
const systemNotifications = ref<SystemNotifications>({ unreadCount: 0, items: [] })
const quickActions = ref<QuickAction[]>([])
const workStatistics = ref<WorkStatistics>({
  todayDocuments: 0,
  weekDocuments: 0,
  monthDocuments: 0,
  todayTasks: 0,
  weekTasks: 0,
  projectCount: 0,
  pendingApprovals: 0,
  weeklyTrend: []
})

// 图表实例
const statisticsChartRef = ref<HTMLElement>()
let statisticsChart: ECharts | null = null
let autoRefreshTimer: number | null = null

// 加载数据
const loadWorkbench = async () => {
  try {
    loading.value = true
    const data = await workbenchApi.getWorkbench()

    userInfo.value = data.userInfo
    todoTasks.value = data.todoTasks
    recentDocuments.value = data.recentDocuments
    myProjects.value = data.myProjects
    favoriteTemplates.value = data.favoriteTemplates
    systemNotifications.value = data.systemNotifications
    quickActions.value = data.quickActions
    workStatistics.value = data.workStatistics

    // 渲染图表
    setTimeout(() => {
      renderStatisticsChart()
    }, 100)
  } catch (error) {
    console.error('加载工作台数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 渲染工作统计图表
const renderStatisticsChart = () => {
  if (!statisticsChartRef.value) return

  if (!statisticsChart) {
    statisticsChart = echarts.init(statisticsChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['文档数', '任务数'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: workStatistics.value.weeklyTrend.map(item => item.date),
      axisLabel: { fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { fontSize: 11 }
    },
    series: [
      {
        name: '文档数',
        type: 'bar',
        data: workStatistics.value.weeklyTrend.map(item => item.documentCount),
        itemStyle: { color: '#409EFF' }
      },
      {
        name: '任务数',
        type: 'bar',
        data: workStatistics.value.weeklyTrend.map(item => item.taskCount),
        itemStyle: { color: '#67C23A' }
      }
    ]
  }

  statisticsChart.setOption(option)
}

// 刷新数据
const handleRefresh = async () => {
  await loadWorkbench()
  ElMessage.success('数据已刷新')
}

// 处理通知点击
const handleNotificationClick = async (item: NotificationItem) => {
  if (!item.isRead) {
    await workbenchApi.markNotificationAsRead(item.id)
    item.isRead = true
    systemNotifications.value.unreadCount--
  }
  if (item.link) {
    navigateTo(item.link)
  }
}

// 导航
const navigateTo = (path: string) => {
  router.push(path)
}

// 获取图标组件
const getIconComponent = (iconName: string) => {
  const iconMap: Record<string, any> = {
    'document-add': DocumentAdd,
    'files': Files,
    'checked': Checked,
    'folder-opened': FolderOpened,
    'chat-dot-square': ChatDotSquare,
    'briefcase': Briefcase,
    'warning': Warning,
    'data-analysis': DataLine,
    'file-text': Document,
    'file-word': Document,
    'mail': Document,
    'tools': Document,
    'user-plus': User,
    'file-chart': DataAnalysis,
    'assessment': Document,
    'calendar': Document
  }
  return iconMap[iconName] || Document
}

// 优先级相关
const getPriorityType = (priority: string) => {
  const map: Record<string, any> = { HIGH: 'danger', NORMAL: 'warning', LOW: '' }
  return map[priority] || ''
}

const getPriorityText = (priority: string) => {
  const map: Record<string, string> = { HIGH: '高', NORMAL: '中', LOW: '低' }
  return map[priority] || priority
}

// 任务类型相关
const getTaskTypeColor = (type: string) => {
  const map: Record<string, any> = { APPROVAL: 'danger', REVIEW: 'warning', TASK: 'info' }
  return map[type] || ''
}

const getTaskTypeText = (type: string) => {
  const map: Record<string, string> = { APPROVAL: '审批', REVIEW: '审核', TASK: '任务' }
  return map[type] || type
}

// 文档状态相关
const getDocStatusType = (status: string) => {
  const map: Record<string, any> = { DRAFT: 'info', REVIEWING: 'warning', APPROVED: 'success', ARCHIVED: '' }
  return map[status] || ''
}

const getDocStatusText = (status: string) => {
  const map: Record<string, string> = { DRAFT: '草稿', REVIEWING: '审核中', APPROVED: '已通过', ARCHIVED: '已归档' }
  return map[status] || status
}

// 项目状态相关
const getProjectStatusType = (status: string) => {
  const map: Record<string, any> = { ONGOING: 'success', PAUSED: 'warning', COMPLETED: 'info' }
  return map[status] || ''
}

const getProjectStatusText = (status: string) => {
  const map: Record<string, string> = { ONGOING: '进行中', PAUSED: '暂停', COMPLETED: '已完成' }
  return map[status] || status
}

// 角色相关
const getRoleText = (role: string) => {
  const map: Record<string, string> = { MANAGER: '负责人', MEMBER: '成员', VIEWER: '查看者' }
  return map[role] || role
}

// 通知相关
const getNotificationTimelineType = (level: string) => {
  const map: Record<string, any> = { INFO: 'primary', WARNING: 'warning', ERROR: 'danger' }
  return map[level] || 'primary'
}

const getNotificationLevelType = (level: string) => {
  const map: Record<string, any> = { INFO: 'info', WARNING: 'warning', ERROR: 'danger' }
  return map[level] || 'info'
}

const getNotificationLevelText = (level: string) => {
  const map: Record<string, string> = { INFO: '通知', WARNING: '警告', ERROR: '紧急' }
  return map[level] || level
}

// 生命周期
onMounted(() => {
  loadWorkbench()

  // 定时刷新（5分钟）
  autoRefreshTimer = window.setInterval(() => {
    loadWorkbench()
  }, 5 * 60 * 1000)

  // 窗口大小改变时重新渲染图表
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (statisticsChart) {
    statisticsChart.dispose()
    statisticsChart = null
  }
  if (autoRefreshTimer) {
    clearInterval(autoRefreshTimer)
  }
  window.removeEventListener('resize', handleResize)
})

const handleResize = () => {
  statisticsChart?.resize()
}
</script>

<style scoped lang="scss">
.workbench-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

// 用户信息卡片
.user-info-card {
  margin-bottom: 20px;

  .user-header {
    display: flex;
    align-items: center;
    gap: 20px;
  }

  .user-details {
    flex: 1;

    .greeting {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 8px;

      .greeting-text {
        font-size: 20px;
        font-weight: 500;
        color: #303133;
      }
    }

    .user-meta {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #909399;
      font-size: 14px;
    }
  }

  .user-actions {
    display: flex;
    gap: 12px;
  }
}

// 三列布局
.workbench-content {
  display: grid;
  grid-template-columns: 400px 1fr 350px;
  gap: 20px;

  @media (max-width: 1600px) {
    grid-template-columns: 350px 1fr 320px;
  }

  @media (max-width: 1200px) {
    grid-template-columns: 1fr;
  }
}

// 模块卡片通用样式
.module-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-weight: 500;

    span {
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }

  .view-all-btn {
    width: 100%;
    margin-top: 12px;
  }
}

// 待办任务
.todo-card {
  .todo-stats {
    display: flex;
    gap: 24px;
    margin-bottom: 12px;

    .stat-item {
      display: flex;
      flex-direction: column;
      align-items: center;

      .stat-value {
        font-size: 24px;
        font-weight: bold;
        color: #409EFF;

        &.text-danger { color: #F56C6C; }
        &.text-warning { color: #E6A23C; }
      }

      .stat-label {
        font-size: 12px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }

  .todo-list {
    max-height: 400px;
    overflow-y: auto;
  }

  .todo-item {
    padding: 12px;
    border-radius: 8px;
    margin-bottom: 12px;
    background: #f8f9fa;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      background: #e8f4ff;
      transform: translateX(4px);
    }

    &.is-overdue {
      border-left: 3px solid #F56C6C;
      background: #fef0f0;
    }

    .todo-header {
      display: flex;
      gap: 8px;
      margin-bottom: 8px;

      .overdue-badge {
        margin-left: auto;
        color: #F56C6C;
        font-size: 12px;
        font-weight: bold;
      }
    }

    .todo-title {
      font-size: 14px;
      font-weight: 500;
      color: #303133;
      margin-bottom: 8px;
    }

    .todo-meta {
      display: flex;
      gap: 16px;
      font-size: 12px;
      color: #909399;

      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
}

// 工作统计
.statistics-card {
  .stat-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
    margin-bottom: 12px;
  }

  .stat-box {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    background: #f8f9fa;
    border-radius: 8px;

    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24px;

      &.today { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }
      &.week { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); color: white; }
      &.task { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); color: white; }
      &.approval { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); color: white; }
    }

    .stat-content {
      flex: 1;

      .stat-num {
        font-size: 20px;
        font-weight: bold;
        color: #303133;
      }

      .stat-text {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}

// 快捷操作
.quick-actions-card {
  .quick-actions-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 12px;

    @media (max-width: 1400px) {
      grid-template-columns: repeat(3, 1fr);
    }
  }

  .quick-action-item {
    padding: 16px;
    text-align: center;
    border-radius: 8px;
    background: #f8f9fa;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      background: var(--action-color);
      transform: translateY(-4px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);

      .action-icon {
        transform: scale(1.1);
      }

      .action-name {
        color: white;
      }
    }

    .action-icon {
      font-size: 32px;
      margin-bottom: 8px;
      transition: transform 0.3s;
    }

    .action-name {
      font-size: 13px;
      color: #606266;
      font-weight: 500;
    }
  }
}

// 近期文档
.documents-card {
  .doc-name-cell {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

// 我的项目
.projects-card {
  .project-list {
    max-height: 600px;
    overflow-y: auto;
  }

  .project-item {
    padding: 16px;
    border-radius: 8px;
    background: #f8f9fa;
    margin-bottom: 12px;
    transition: all 0.3s;

    &:hover {
      background: #e8f4ff;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    }

    &.is-delayed {
      border-left: 3px solid #F56C6C;
    }

    .project-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;

      .project-name {
        font-size: 15px;
        font-weight: 500;
        color: #303133;
      }
    }

    .project-progress {
      margin-bottom: 12px;
    }

    .project-meta {
      display: flex;
      gap: 16px;
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;

      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }

    .project-milestone {
      display: flex;
      align-items: center;
      gap: 4px;
      padding: 8px;
      background: #fff3e0;
      border-radius: 4px;
      font-size: 12px;
      color: #E6A23C;
    }
  }
}

// 系统通知
.notifications-card {
  .notification-item {
    cursor: pointer;
    padding: 8px;
    border-radius: 4px;
    transition: background 0.3s;

    &:hover {
      background: #f5f7fa;
    }

    &.is-unread {
      background: #ecf5ff;
    }

    .notification-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;

      .notification-title {
        font-weight: 500;
        color: #303133;
        font-size: 14px;
      }
    }

    .notification-content {
      font-size: 13px;
      color: #606266;
      margin-bottom: 8px;
      line-height: 1.5;
    }

    .notification-meta {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 12px;
      color: #909399;
    }
  }
}

// 收藏模板
.templates-card {
  .template-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .template-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    border-radius: 8px;
    background: #f8f9fa;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      background: #e8f4ff;
      transform: translateX(4px);
    }

    .template-icon {
      width: 40px;
      height: 40px;
      border-radius: 8px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-size: 20px;
    }

    .template-info {
      flex: 1;

      .template-name {
        font-size: 13px;
        font-weight: 500;
        color: #303133;
        margin-bottom: 4px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .template-meta {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 12px;
        color: #909399;
      }
    }
  }
}
</style>
