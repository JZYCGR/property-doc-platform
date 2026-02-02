<template>
  <div class="tasks-container">
    <!-- 顶部统计卡片 -->
    <div class="statistics-cards">
      <el-card class="stat-card" shadow="hover" @click="applyQuickFilter('all')">
        <div class="stat-content">
          <div class="stat-icon all"><el-icon><List /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalCount }}</div>
            <div class="stat-label">全部任务</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card" shadow="hover" @click="applyQuickFilter('pending')">
        <div class="stat-content">
          <div class="stat-icon pending"><el-icon><Clock /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.pendingCount }}</div>
            <div class="stat-label">待处理</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card" shadow="hover" @click="applyQuickFilter('overdue')">
        <div class="stat-content">
          <div class="stat-icon overdue"><el-icon><Warning /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.overdueCount }}</div>
            <div class="stat-label">已超时</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card" shadow="hover" @click="applyQuickFilter('urgent')">
        <div class="stat-content">
          <div class="stat-icon urgent"><el-icon><Bell /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.urgentCount }}</div>
            <div class="stat-label">紧急任务</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card" shadow="hover" @click="applyQuickFilter('today')">
        <div class="stat-content">
          <div class="stat-icon today"><el-icon><Calendar /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.todayCount }}</div>
            <div class="stat-label">今日新增</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 主内容区 -->
    <el-card class="main-card" shadow="never">
      <!-- 筛选和搜索栏 -->
      <div class="filter-bar">
        <div class="filter-left">
          <!-- 关键词搜索 -->
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索任务标题、描述..."
            :prefix-icon="Search"
            clearable
            style="width: 300px"
            @clear="loadTasks"
            @keyup.enter="loadTasks"
          />

          <!-- 任务类型 -->
          <el-select
            v-model="queryParams.types"
            placeholder="任务类型"
            multiple
            collapse-tags
            clearable
            style="width: 200px"
            @change="loadTasks"
          >
            <el-option label="流程审批" value="APPROVAL" />
            <el-option label="文档编辑" value="DOCUMENT_EDIT" />
            <el-option label="文档复核" value="DOCUMENT_REVIEW" />
            <el-option label="项目任务" value="PROJECT_TASK" />
            <el-option label="风险处置" value="RISK_HANDLING" />
            <el-option label="合同审核" value="CONTRACT_REVIEW" />
            <el-option label="采购审批" value="PROCUREMENT_APPROVAL" />
            <el-option label="其他" value="OTHER" />
          </el-select>

          <!-- 任务状态 -->
          <el-select
            v-model="queryParams.statuses"
            placeholder="任务状态"
            multiple
            collapse-tags
            clearable
            style="width: 180px"
            @change="loadTasks"
          >
            <el-option label="待处理" value="PENDING" />
            <el-option label="处理中" value="IN_PROGRESS" />
            <el-option label="已超时" value="OVERDUE" />
          </el-select>

          <!-- 优先级 -->
          <el-select
            v-model="queryParams.priorities"
            placeholder="优先级"
            multiple
            collapse-tags
            clearable
            style="width: 150px"
            @change="loadTasks"
          >
            <el-option label="高" value="HIGH" />
            <el-option label="中" value="MEDIUM" />
            <el-option label="低" value="LOW" />
          </el-select>

          <!-- 更多筛选 -->
          <el-popover placement="bottom" :width="400" trigger="click">
            <template #reference>
              <el-button :icon="Filter">更多筛选</el-button>
            </template>
            <div class="advanced-filters">
              <el-form label-width="80px" size="small">
                <el-form-item label="创建时间">
                  <el-date-picker
                    v-model="dateRange.create"
                    type="daterange"
                    range-separator="-"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
                <el-form-item label="截止时间">
                  <el-date-picker
                    v-model="dateRange.due"
                    type="daterange"
                    range-separator="-"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
                <el-form-item label="其他条件">
                  <el-checkbox v-model="queryParams.isOverdue">仅显示超时</el-checkbox>
                  <el-checkbox v-model="queryParams.isUrgent">仅显示紧急</el-checkbox>
                  <el-checkbox v-model="queryParams.isFavorite">仅显示收藏</el-checkbox>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="applyAdvancedFilters">应用</el-button>
                  <el-button @click="resetFilters">重置</el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-popover>
        </div>

        <div class="filter-right">
          <!-- 批量操作 -->
          <el-dropdown v-if="selectedTasks.length > 0" @command="handleBatchAction">
            <el-button type="primary">
              批量操作({{ selectedTasks.length }}) <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="approve">批量同意</el-dropdown-item>
                <el-dropdown-item command="reject">批量驳回</el-dropdown-item>
                <el-dropdown-item command="read">批量标记已读</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-button :icon="Refresh" @click="loadTasks">刷新</el-button>
          <el-button :icon="Download" @click="handleExport">导出</el-button>
        </div>
      </div>

      <!-- 任务列表 -->
      <div class="task-list-container">
        <!-- 左侧任务列表 -->
        <div class="task-list">
          <el-table
            v-loading="loading"
            :data="taskList"
            height="calc(100vh - 400px)"
            highlight-current-row
            @selection-change="handleSelectionChange"
            @row-click="handleTaskClick"
          >
            <el-table-column type="selection" width="45" />

            <el-table-column label="收藏" width="60">
              <template #default="{ row }">
                <el-icon
                  :class="['favorite-icon', { active: row.isFavorite }]"
                  @click.stop="toggleFavorite(row)"
                >
                  <Star v-if="row.isFavorite" />
                  <StarFilled v-else />
                </el-icon>
              </template>
            </el-table-column>

            <el-table-column label="任务信息" min-width="400">
              <template #default="{ row }">
                <div class="task-info">
                  <div class="task-header">
                    <span class="task-title" :class="{ overdue: row.isOverdue }">
                      {{ row.title }}
                    </span>
                    <div class="task-badges">
                      <el-tag
                        v-if="row.isOverdue"
                        type="danger"
                        size="small"
                        effect="dark"
                      >
                        超时
                      </el-tag>
                      <el-tag
                        v-if="row.isUrgent && !row.isOverdue"
                        type="warning"
                        size="small"
                        effect="dark"
                      >
                        紧急
                      </el-tag>
                    </div>
                  </div>
                  <div class="task-description">{{ row.description }}</div>
                  <div class="task-meta">
                    <span class="meta-item">
                      <el-icon><User /></el-icon>
                      {{ row.applicantName }}
                    </span>
                    <span class="meta-item">
                      <el-icon><FolderOpened /></el-icon>
                      {{ row.projectName || '无关联项目' }}
                    </span>
                    <span class="meta-item">
                      <el-icon><Clock /></el-icon>
                      {{ formatDate(row.createTime) }}
                    </span>
                  </div>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeColor(row.type)" size="small">
                  {{ getTypeText(row.type) }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column label="优先级" width="100">
              <template #default="{ row }">
                <el-tag :type="getPriorityType(row.priority)" size="small">
                  {{ getPriorityText(row.priority) }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column label="剩余天数" width="100">
              <template #default="{ row }">
                <span :class="getRemainingDaysClass(row.remainingDays)">
                  {{ formatRemainingDays(row.remainingDays) }}
                </span>
              </template>
            </el-table-column>

            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button
                  type="primary"
                  size="small"
                  text
                  @click.stop="handleProcess(row)"
                >
                  处理
                </el-button>
                <el-dropdown @command="(cmd) => handleAction(cmd, row)">
                  <el-button type="primary" size="small" text>
                    更多<el-icon class="el-icon--right"><arrow-down /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="transfer">转交</el-dropdown-item>
                      <el-dropdown-item command="read">标记已读</el-dropdown-item>
                      <el-dropdown-item command="detail">查看详情</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="queryParams.page"
              v-model:page-size="queryParams.pageSize"
              :total="total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadTasks"
              @current-change="loadTasks"
            />
          </div>
        </div>

        <!-- 右侧详情预览 -->
        <div v-if="selectedTask" class="task-detail-preview">
          <TaskDetailPanel
            :task-id="selectedTask.taskId"
            @close="selectedTask = null"
            @refresh="loadTasks"
          />
        </div>
      </div>
    </el-card>

    <!-- 审批对话框 -->
    <ApprovalDialog
      v-model="approvalDialogVisible"
      :task="currentTask"
      @success="handleApprovalSuccess"
    />

    <!-- 转交对话框 -->
    <TransferDialog
      v-model="transferDialogVisible"
      :task="currentTask"
      @success="handleTransferSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Filter, Refresh, Download, List, Clock, Warning,
  Bell, Calendar, User, FolderOpened, Star, StarFilled, ArrowDown
} from '@element-plus/icons-vue'
import * as taskApi from '@/api/task'
import type {
  TaskVO,
  TaskQueryDTO,
  TaskStatistics,
  TaskType,
  TaskStatus,
  Priority
} from '@/api/task'
import TaskDetailPanel from './components/TaskDetailPanel.vue'
import ApprovalDialog from './components/ApprovalDialog.vue'
import TransferDialog from './components/TransferDialog.vue'

// 数据
const loading = ref(false)
const taskList = ref<TaskVO[]>([])
const total = ref(0)
const selectedTasks = ref<TaskVO[]>([])
const selectedTask = ref<TaskVO | null>(null)
const currentTask = ref<TaskVO | null>(null)
const approvalDialogVisible = ref(false)
const transferDialogVisible = ref(false)

const statistics = ref<TaskStatistics>({
  totalCount: 0,
  pendingCount: 0,
  inProgressCount: 0,
  overdueCount: 0,
  urgentCount: 0,
  todayCount: 0,
  weekCount: 0,
  typeStatistics: {
    approvalCount: 0,
    documentEditCount: 0,
    documentReviewCount: 0,
    projectTaskCount: 0,
    riskHandlingCount: 0,
    otherCount: 0
  },
  priorityStatistics: {
    highCount: 0,
    mediumCount: 0,
    lowCount: 0
  }
})

const queryParams = reactive<TaskQueryDTO>({
  keyword: '',
  types: [],
  statuses: [],
  priorities: [],
  page: 1,
  pageSize: 20
})

const dateRange = reactive({
  create: [] as string[],
  due: [] as string[]
})

// 加载统计信息
const loadStatistics = async () => {
  try {
    const data = await taskApi.getTaskStatistics()
    statistics.value = data
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 加载任务列表
const loadTasks = async () => {
  try {
    loading.value = true
    const data = await taskApi.queryTasks(queryParams)
    taskList.value = data.data
    total.value = data.total
  } catch (error) {
    console.error('加载任务失败:', error)
    ElMessage.error('加载任务失败')
  } finally {
    loading.value = false
  }
}

// 快速筛选
const applyQuickFilter = (filter: string) => {
  resetFilters()
  switch (filter) {
    case 'pending':
      queryParams.statuses = ['PENDING']
      break
    case 'overdue':
      queryParams.isOverdue = true
      break
    case 'urgent':
      queryParams.isUrgent = true
      break
    case 'today':
      // 今日任务筛选逻辑
      break
  }
  loadTasks()
}

// 应用高级筛选
const applyAdvancedFilters = () => {
  if (dateRange.create.length === 2) {
    queryParams.createTimeStart = dateRange.create[0]
    queryParams.createTimeEnd = dateRange.create[1]
  }
  if (dateRange.due.length === 2) {
    queryParams.dueTimeStart = dateRange.due[0]
    queryParams.dueTimeEnd = dateRange.due[1]
  }
  loadTasks()
}

// 重置筛选
const resetFilters = () => {
  queryParams.keyword = ''
  queryParams.types = []
  queryParams.statuses = []
  queryParams.priorities = []
  queryParams.isOverdue = undefined
  queryParams.isUrgent = undefined
  queryParams.isFavorite = undefined
  dateRange.create = []
  dateRange.due = []
  loadTasks()
}

// 选择变化
const handleSelectionChange = (selection: TaskVO[]) => {
  selectedTasks.value = selection
}

// 点击任务行
const handleTaskClick = (row: TaskVO) => {
  selectedTask.value = row
}

// 收藏/取消收藏
const toggleFavorite = async (task: TaskVO) => {
  try {
    await taskApi.toggleFavorite(task.taskId, !task.isFavorite)
    task.isFavorite = !task.isFavorite
    ElMessage.success(task.isFavorite ? '收藏成功' : '取消收藏成功')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 处理任务
const handleProcess = (task: TaskVO) => {
  currentTask.value = task
  approvalDialogVisible.value = true
}

// 任务操作
const handleAction = async (command: string, task: TaskVO) => {
  currentTask.value = task
  switch (command) {
    case 'transfer':
      transferDialogVisible.value = true
      break
    case 'read':
      await taskApi.markAsRead(task.taskId)
      ElMessage.success('已标记为已读')
      break
    case 'detail':
      selectedTask.value = task
      break
  }
}

// 批量操作
const handleBatchAction = async (command: string) => {
  const taskIds = selectedTasks.value.map(t => t.taskId)

  try {
    switch (command) {
      case 'approve':
        await taskApi.batchApproval(taskIds, 'approve', '批量同意')
        ElMessage.success('批量同意成功')
        break
      case 'reject':
        await taskApi.batchApproval(taskIds, 'reject', '批量驳回')
        ElMessage.success('批量驳回成功')
        break
      case 'read':
        await taskApi.batchMarkAsRead(taskIds)
        ElMessage.success('批量标记成功')
        break
    }
    loadTasks()
    loadStatistics()
  } catch (error) {
    ElMessage.error('批量操作失败')
  }
}

// 审批成功回调
const handleApprovalSuccess = () => {
  loadTasks()
  loadStatistics()
  selectedTask.value = null
}

// 转交成功回调
const handleTransferSuccess = () => {
  loadTasks()
  loadStatistics()
}

// 导出
const handleExport = async () => {
  try {
    const fileUrl = await taskApi.exportTasks(queryParams)
    window.open(fileUrl, '_blank')
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

// 辅助函数
const getTypeText = (type: TaskType) => {
  const map: Record<TaskType, string> = {
    APPROVAL: '审批',
    DOCUMENT_EDIT: '编辑',
    DOCUMENT_REVIEW: '复核',
    PROJECT_TASK: '任务',
    RISK_HANDLING: '风险',
    CONTRACT_REVIEW: '合同',
    PROCUREMENT_APPROVAL: '采购',
    OTHER: '其他'
  }
  return map[type] || type
}

const getTypeColor = (type: TaskType) => {
  const map: Record<TaskType, string> = {
    APPROVAL: '',
    DOCUMENT_EDIT: 'success',
    DOCUMENT_REVIEW: 'warning',
    PROJECT_TASK: 'info',
    RISK_HANDLING: 'danger',
    CONTRACT_REVIEW: 'warning',
    PROCUREMENT_APPROVAL: 'primary',
    OTHER: ''
  }
  return map[type] || ''
}

const getPriorityText = (priority: Priority) => {
  const map: Record<Priority, string> = { HIGH: '高', MEDIUM: '中', LOW: '低' }
  return map[priority] || priority
}

const getPriorityType = (priority: Priority) => {
  const map: Record<Priority, any> = { HIGH: 'danger', MEDIUM: 'warning', LOW: '' }
  return map[priority] || ''
}

const getStatusText = (status: TaskStatus) => {
  const map: Record<TaskStatus, string> = {
    PENDING: '待处理',
    IN_PROGRESS: '处理中',
    OVERDUE: '已超时',
    COMPLETED: '已完成',
    REJECTED: '已驳回',
    TRANSFERRED: '已转交',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const getStatusType = (status: TaskStatus) => {
  const map: Record<TaskStatus, any> = {
    PENDING: 'warning',
    IN_PROGRESS: 'primary',
    OVERDUE: 'danger',
    COMPLETED: 'success',
    REJECTED: 'info',
    TRANSFERRED: 'info',
    CANCELLED: 'info'
  }
  return map[status] || ''
}

const getRemainingDaysClass = (days: number) => {
  if (days < 0) return 'overdue-days'
  if (days <= 1) return 'urgent-days'
  return 'normal-days'
}

const formatRemainingDays = (days: number) => {
  if (days < 0) return `超时${Math.abs(days)}天`
  if (days === 0) return '今日到期'
  if (days === 1) return '明日到期'
  return `${days}天`
}

const formatDate = (date: string) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 生命周期
onMounted(() => {
  loadStatistics()
  loadTasks()
})
</script>

<style scoped lang="scss">
.tasks-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

// 统计卡片
.statistics-cards {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 20px;

  .stat-card {
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .stat-content {
      display: flex;
      align-items: center;
      gap: 16px;

      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 28px;
        color: white;

        &.all { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
        &.pending { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
        &.overdue { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }
        &.urgent { background: linear-gradient(135deg, #30cfd0 0%, #330867 100%); }
        &.today { background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%); }
      }

      .stat-info {
        flex: 1;

        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #303133;
          line-height: 1;
          margin-bottom: 8px;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }
}

// 筛选栏
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;

  .filter-left {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
  }

  .filter-right {
    display: flex;
    gap: 12px;
  }
}

// 任务列表容器
.task-list-container {
  display: flex;
  gap: 20px;

  .task-list {
    flex: 1;
  }

  .task-detail-preview {
    width: 500px;
    flex-shrink: 0;
  }
}

// 任务信息
.task-info {
  .task-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 8px;

    .task-title {
      font-size: 15px;
      font-weight: 500;
      color: #303133;

      &.overdue {
        color: #F56C6C;
      }
    }

    .task-badges {
      display: flex;
      gap: 4px;
    }
  }

  .task-description {
    font-size: 13px;
    color: #606266;
    margin-bottom: 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .task-meta {
    display: flex;
    gap: 16px;
    font-size: 12px;
    color: #909399;

    .meta-item {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}

// 收藏图标
.favorite-icon {
  font-size: 18px;
  color: #c0c4cc;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    color: #f59e0b;
    transform: scale(1.2);
  }

  &.active {
    color: #f59e0b;
  }
}

// 剩余天数
.overdue-days {
  color: #F56C6C;
  font-weight: bold;
}

.urgent-days {
  color: #E6A23C;
  font-weight: bold;
}

.normal-days {
  color: #67C23A;
}

// 分页
.pagination-container {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}

// 高级筛选
.advanced-filters {
  padding: 12px;
}
</style>
