<template>
  <el-card class="task-detail-panel" shadow="never">
    <template #header>
      <div class="panel-header">
        <span>任务详情</span>
        <el-icon class="close-icon" @click="emit('close')"><Close /></el-icon>
      </div>
    </template>

    <el-scrollbar v-loading="loading" height="calc(100vh - 450px)">
      <div v-if="taskDetail" class="detail-content">
        <!-- 任务基本信息 -->
        <div class="section">
          <div class="section-title">基本信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">任务标题:</span>
              <span class="value">{{ taskDetail.title }}</span>
            </div>
            <div class="info-item">
              <span class="label">任务类型:</span>
              <el-tag :type="getTypeColor(taskDetail.type)" size="small">
                {{ getTypeText(taskDetail.type) }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="label">优先级:</span>
              <el-tag :type="getPriorityType(taskDetail.priority)" size="small">
                {{ getPriorityText(taskDetail.priority) }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="label">当前状态:</span>
              <el-tag :type="getStatusType(taskDetail.status)" size="small">
                {{ getStatusText(taskDetail.status) }}
              </el-tag>
            </div>
            <div class="info-item full-width">
              <span class="label">任务描述:</span>
              <span class="value">{{ taskDetail.description }}</span>
            </div>
          </div>
        </div>

        <!-- 任务内容 -->
        <div class="section">
          <div class="section-title">任务内容</div>
          <div class="task-content">{{ taskDetail.content }}</div>
        </div>

        <!-- 关联信息 -->
        <div class="section">
          <div class="section-title">关联信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">关联项目:</span>
              <span class="value">{{ taskDetail.projectName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">关联文档:</span>
              <span class="value">{{ taskDetail.documentName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">文档编号:</span>
              <span class="value">{{ taskDetail.documentNo || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">申请部门:</span>
              <span class="value">{{ taskDetail.applicantDepartment || '-' }}</span>
            </div>
          </div>
        </div>

        <!-- 时间信息 -->
        <div class="section">
          <div class="section-title">时间信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">创建时间:</span>
              <span class="value">{{ formatDateTime(taskDetail.createTime) }}</span>
            </div>
            <div class="info-item">
              <span class="label">截止时间:</span>
              <span class="value" :class="{ overdue: taskDetail.isOverdue }">
                {{ formatDateTime(taskDetail.dueTime) }}
              </span>
            </div>
            <div class="info-item">
              <span class="label">最后更新:</span>
              <span class="value">{{ formatDateTime(taskDetail.updateTime) }}</span>
            </div>
            <div class="info-item">
              <span class="label">剩余时间:</span>
              <span class="value" :class="getRemainingClass(taskDetail.remainingDays)">
                {{ formatRemainingDays(taskDetail.remainingDays) }}
              </span>
            </div>
          </div>
        </div>

        <!-- 附件列表 -->
        <div v-if="taskDetail.attachments.length > 0" class="section">
          <div class="section-title">相关附件 ({{ taskDetail.attachments.length }})</div>
          <div class="attachments-list">
            <div
              v-for="file in taskDetail.attachments"
              :key="file.fileId"
              class="attachment-item"
            >
              <el-icon class="file-icon"><Document /></el-icon>
              <div class="file-info">
                <div class="file-name">{{ file.fileName }}</div>
                <div class="file-meta">
                  {{ formatFileSize(file.fileSize) }} · {{ file.uploadBy }} · {{ formatDate(file.uploadTime) }}
                </div>
              </div>
              <div class="file-actions">
                <el-button type="primary" size="small" text @click="previewFile(file)">预览</el-button>
                <el-button type="primary" size="small" text @click="downloadFile(file)">下载</el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 审批流程 -->
        <div v-if="taskDetail.workflow" class="section">
          <div class="section-title">审批流程</div>
          <div class="workflow-info">
            <div class="workflow-header">
              <span>{{ taskDetail.workflow.workflowName }}</span>
              <span class="workflow-progress">
                {{ taskDetail.workflow.completedNodes }}/{{ taskDetail.workflow.totalNodes }}
              </span>
            </div>
            <el-steps :active="taskDetail.workflow.completedNodes" finish-status="success">
              <el-step
                v-for="node in taskDetail.workflow.nodes"
                :key="node.nodeId"
                :title="node.nodeName"
                :description="node.approvers.join(', ')"
                :status="getNodeStatus(node.status)"
              />
            </el-steps>
          </div>
        </div>

        <!-- 审批历史 -->
        <div v-if="taskDetail.history.length > 0" class="section">
          <div class="section-title">审批历史</div>
          <el-timeline>
            <el-timeline-item
              v-for="item in taskDetail.history"
              :key="item.nodeId"
              :timestamp="formatDateTime(item.approvalTime)"
              :type="getHistoryType(item.result)"
              placement="top"
            >
              <div class="history-item">
                <div class="history-header">
                  <el-avatar :size="32" :src="item.approverAvatar" />
                  <div class="history-info">
                    <div class="history-name">{{ item.approverName }}</div>
                    <div class="history-node">{{ item.nodeName }}</div>
                  </div>
                  <el-tag :type="getResultType(item.result)" size="small">
                    {{ getResultText(item.result) }}
                  </el-tag>
                </div>
                <div v-if="item.opinion" class="history-opinion">{{ item.opinion }}</div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 快捷操作 -->
        <div class="action-buttons">
          <el-button type="primary" @click="handleApprove">审批</el-button>
          <el-button @click="handleTransfer">转交</el-button>
          <el-button @click="handleDefer">暂缓</el-button>
        </div>
      </div>
    </el-scrollbar>
  </el-card>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Close, Document } from '@element-plus/icons-vue'
import * as taskApi from '@/api/task'
import type { TaskDetail, Attachment } from '@/api/task'

const props = defineProps<{
  taskId: number
}>()

const emit = defineEmits<{
  close: []
  refresh: []
}>()

const loading = ref(false)
const taskDetail = ref<TaskDetail | null>(null)

const loadTaskDetail = async () => {
  if (!props.taskId) return

  try {
    loading.value = true
    const data = await taskApi.getTaskDetail(props.taskId)
    taskDetail.value = data
  } catch (error) {
    console.error('加载任务详情失败:', error)
    ElMessage.error('加载任务详情失败')
  } finally {
    loading.value = false
  }
}

watch(() => props.taskId, loadTaskDetail, { immediate: true })

// 辅助函数
const getTypeText = (type: string) => {
  const map: Record<string, string> = {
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

const getTypeColor = (type: string) => {
  const map: Record<string, string> = {
    CONTRACT_REVIEW: 'warning',
    PROCUREMENT_APPROVAL: 'primary'
  }
  return map[type] || ''
}

const getPriorityText = (priority: string) => {
  return { HIGH: '高', MEDIUM: '中', LOW: '低' }[priority] || priority
}

const getPriorityType = (priority: string) => {
  return { HIGH: 'danger', MEDIUM: 'warning', LOW: '' }[priority]
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '待处理',
    IN_PROGRESS: '处理中',
    OVERDUE: '已超时',
    COMPLETED: '已完成'
  }
  return map[status] || status
}

const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    PENDING: 'warning',
    IN_PROGRESS: 'primary',
    OVERDUE: 'danger',
    COMPLETED: 'success'
  }
  return map[status]
}

const getRemainingClass = (days: number) => {
  if (days < 0) return 'overdue'
  if (days <= 1) return 'urgent'
  return ''
}

const formatRemainingDays = (days: number) => {
  if (days < 0) return `超时${Math.abs(days)}天`
  if (days === 0) return '今日到期'
  return `${days}天`
}

const formatDateTime = (date: string) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const formatDate = (date: string) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

const formatFileSize = (size: number) => {
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
  return (size / 1024 / 1024).toFixed(1) + ' MB'
}

const getNodeStatus = (status: string) => {
  const map: Record<string, any> = {
    completed: 'success',
    pending: 'process',
    waiting: 'wait'
  }
  return map[status] || 'wait'
}

const getHistoryType = (result: string) => {
  const map: Record<string, any> = {
    APPROVED: 'success',
    REJECTED: 'danger',
    TRANSFERRED: 'warning',
    PENDING: 'info'
  }
  return map[result] || 'info'
}

const getResultText = (result: string) => {
  const map: Record<string, string> = {
    APPROVED: '同意',
    REJECTED: '驳回',
    TRANSFERRED: '转交',
    PENDING: '待处理'
  }
  return map[result] || result
}

const getResultType = (result: string) => {
  const map: Record<string, any> = {
    APPROVED: 'success',
    REJECTED: 'danger',
    TRANSFERRED: 'warning',
    PENDING: 'info'
  }
  return map[result]
}

// 文件操作
const previewFile = (file: Attachment) => {
  window.open(file.url, '_blank')
}

const downloadFile = (file: Attachment) => {
  const link = document.createElement('a')
  link.href = file.url
  link.download = file.fileName
  link.click()
}

// 操作按钮
const handleApprove = () => {
  emit('close')
  // 触发审批对话框
}

const handleTransfer = () => {
  emit('close')
  // 触发转交对话框
}

const handleDefer = () => {
  ElMessage.info('暂缓功能开发中')
}
</script>

<style scoped lang="scss">
.task-detail-panel {
  height: 100%;

  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .close-icon {
      font-size: 18px;
      cursor: pointer;
      transition: color 0.3s;

      &:hover {
        color: #409EFF;
      }
    }
  }
}

.detail-content {
  .section {
    margin-bottom: 24px;

    .section-title {
      font-size: 15px;
      font-weight: 500;
      color: #303133;
      margin-bottom: 12px;
      padding-bottom: 8px;
      border-bottom: 1px solid #EBEEF5;
    }

    .info-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 12px;

      .info-item {
        display: flex;
        gap: 8px;
        font-size: 14px;

        &.full-width {
          grid-column: 1 / -1;
          flex-direction: column;
        }

        .label {
          color: #909399;
          white-space: nowrap;
        }

        .value {
          color: #606266;
          flex: 1;

          &.overdue {
            color: #F56C6C;
            font-weight: bold;
          }

          &.urgent {
            color: #E6A23C;
            font-weight: bold;
          }
        }
      }
    }

    .task-content {
      padding: 12px;
      background: #F5F7FA;
      border-radius: 4px;
      font-size: 14px;
      line-height: 1.6;
      color: #606266;
      white-space: pre-wrap;
    }
  }
}

// 附件列表
.attachments-list {
  .attachment-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    border: 1px solid #EBEEF5;
    border-radius: 4px;
    margin-bottom: 8px;
    transition: all 0.3s;

    &:hover {
      background: #F5F7FA;
      border-color: #409EFF;
    }

    .file-icon {
      font-size: 32px;
      color: #409EFF;
    }

    .file-info {
      flex: 1;

      .file-name {
        font-size: 14px;
        color: #303133;
        margin-bottom: 4px;
      }

      .file-meta {
        font-size: 12px;
        color: #909399;
      }
    }

    .file-actions {
      display: flex;
      gap: 8px;
    }
  }
}

// 工作流
.workflow-info {
  .workflow-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    font-size: 14px;

    .workflow-progress {
      color: #409EFF;
      font-weight: bold;
    }
  }
}

// 历史记录
.history-item {
  .history-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 8px;

    .history-info {
      flex: 1;

      .history-name {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
      }

      .history-node {
        font-size: 12px;
        color: #909399;
      }
    }
  }

  .history-opinion {
    padding: 8px 12px;
    background: #F5F7FA;
    border-radius: 4px;
    font-size: 13px;
    color: #606266;
    line-height: 1.5;
    margin-top: 8px;
  }
}

// 操作按钮
.action-buttons {
  display: flex;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #EBEEF5;
  margin-top: 24px;

  button {
    flex: 1;
  }
}
</style>
