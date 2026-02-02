<template>
  <div class="recent-documents-container">
    <!-- 顶部统计卡片 -->
    <div class="statistics-cards">
      <el-card v-for="stat in statsCards" :key="stat.key" class="stat-card" shadow="hover" @click="applyQuickFilter(stat.key)">
        <div class="stat-content">
          <div class="stat-icon" :style="{ background: stat.color }">
            <el-icon><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 主内容区 -->
    <el-card class="main-card" shadow="never">
      <!-- 筛选和搜索栏 -->
      <div class="filter-bar">
        <div class="filter-left">
          <el-input v-model="queryParams.keyword" placeholder="搜索文档名称、编号..." :prefix-icon="Search" clearable style="width: 300px" @clear="loadDocuments" @keyup.enter="loadDocuments" />
          <el-select v-model="queryParams.documentTypes" placeholder="文档类型" multiple collapse-tags clearable style="width: 180px" @change="loadDocuments">
            <el-option label="合同" value="合同" />
            <el-option label="报告" value="报告" />
            <el-option label="计划" value="计划" />
            <el-option label="通知" value="通知" />
            <el-option label="其他" value="其他" />
          </el-select>
          <el-select v-model="queryParams.statuses" placeholder="文档状态" multiple collapse-tags clearable style="width: 180px" @change="loadDocuments">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="编辑中" value="EDITING" />
            <el-option label="审核中" value="REVIEWING" />
            <el-option label="已批准" value="APPROVED" />
            <el-option label="已归档" value="ARCHIVED" />
          </el-select>
          <el-select v-model="queryParams.categories" placeholder="文档分类" multiple collapse-tags clearable style="width: 150px" @change="loadDocuments">
            <el-option label="法务" value="法务" />
            <el-option label="采购" value="采购" />
            <el-option label="人事" value="人事" />
            <el-option label="财务" value="财务" />
            <el-option label="运营" value="运营" />
          </el-select>
          <el-select v-model="queryParams.timeRange" placeholder="时间范围" clearable style="width: 150px" @change="handleTimeRangeChange">
            <el-option label="今天" value="TODAY" />
            <el-option label="昨天" value="YESTERDAY" />
            <el-option label="最近7天" value="LAST_7_DAYS" />
            <el-option label="最近30天" value="LAST_30_DAYS" />
            <el-option label="本月" value="THIS_MONTH" />
          </el-select>
        </div>
        <div class="filter-right">
          <el-dropdown v-if="selectedDocuments.length > 0" @command="handleBatchAction">
            <el-button type="primary">批量操作({{ selectedDocuments.length }}) <el-icon class="el-icon--right"><arrow-down /></el-icon></el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="archive">批量归档</el-dropdown-item>
                <el-dropdown-item command="favorite">批量收藏</el-dropdown-item>
                <el-dropdown-item command="download">批量下载</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button :icon="Refresh" @click="loadDocuments">刷新</el-button>
          <el-button :icon="Download" @click="handleExport">导出</el-button>
        </div>
      </div>

      <!-- 视图切换 -->
      <div class="view-toggle">
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button label="grid">
            <el-icon><Grid /></el-icon> 卡片视图
          </el-radio-button>
          <el-radio-button label="list">
            <el-icon><List /></el-icon> 列表视图
          </el-radio-button>
        </el-radio-group>
        <div class="sort-control">
          <span class="sort-label">排序:</span>
          <el-select v-model="queryParams.sortField" size="small" style="width: 120px" @change="loadDocuments">
            <el-option label="最后访问" value="lastAccessTime" />
            <el-option label="最后编辑" value="lastEditTime" />
            <el-option label="创建时间" value="createTime" />
            <el-option label="文档名称" value="name" />
          </el-select>
          <el-button :icon="queryParams.sortOrder === 'ASC' ? SortUp : SortDown" size="small" @click="toggleSortOrder" />
        </div>
      </div>

      <!-- 卡片视图 -->
      <div v-if="viewMode === 'grid'" v-loading="loading" class="documents-grid">
        <div v-for="doc in documentList" :key="doc.documentId" class="document-card" @click="handleDocumentClick(doc)">
          <div class="card-header">
            <div class="card-thumbnail">
              <img v-if="doc.thumbnailUrl" :src="doc.thumbnailUrl" alt="缩略图" />
              <el-icon v-else class="default-icon"><Document /></el-icon>
            </div>
            <el-checkbox v-model="doc.selected" class="card-checkbox" @click.stop />
          </div>
          <div class="card-body">
            <div class="card-title">
              <el-tooltip :content="doc.documentName" placement="top">
                <span>{{ doc.documentName }}</span>
              </el-tooltip>
              <el-icon v-if="doc.isFavorite" class="favorite-icon"><Star /></el-icon>
            </div>
            <div class="card-meta">
              <el-tag :type="getStatusType(doc.status)" size="small">{{ getStatusText(doc.status) }}</el-tag>
              <el-tag v-if="doc.isCollaborative" type="warning" size="small" effect="plain"><el-icon><UserFilled /></el-icon> 协作</el-tag>
              <el-tag v-if="doc.hasNewVersion" type="danger" size="small" effect="plain">新版本</el-tag>
            </div>
            <div class="card-info">
              <span><el-icon><User /></el-icon> {{ doc.creatorName }}</span>
              <span><el-icon><Clock /></el-icon> {{ formatTime(doc.lastAccessTime) }}</span>
            </div>
          </div>
          <div class="card-footer">
            <el-button size="small" text @click.stop="handlePreview(doc)">预览</el-button>
            <el-button size="small" text @click.stop="handleEdit(doc)">编辑</el-button>
            <el-dropdown @command="(cmd) => handleAction(cmd, doc)">
              <el-button size="small" text><el-icon><More /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="download">下载</el-dropdown-item>
                  <el-dropdown-item command="share">分享</el-dropdown-item>
                  <el-dropdown-item command="archive">归档</el-dropdown-item>
                  <el-dropdown-item command="versions">版本历史</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>

      <!-- 列表视图 -->
      <div v-else v-loading="loading">
        <el-table :data="documentList" highlight-current-row @selection-change="handleSelectionChange" @row-click="handleDocumentClick">
          <el-table-column type="selection" width="45" />
          <el-table-column label="文档信息" min-width="350">
            <template #default="{ row }">
              <div class="doc-info">
                <el-icon class="doc-icon"><Document /></el-icon>
                <div class="doc-details">
                  <div class="doc-name">
                    {{ row.documentName }}
                    <el-icon v-if="row.isFavorite" class="favorite-small"><Star /></el-icon>
                    <el-tag v-if="row.isCollaborative" type="warning" size="small" effect="plain">协作</el-tag>
                    <el-tag v-if="row.hasNewVersion" type="danger" size="small" effect="plain">新</el-tag>
                  </div>
                  <div class="doc-number">{{ row.documentNo }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="100">
            <template #default="{ row }"><el-tag size="small">{{ row.documentType }}</el-tag></template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }"><el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag></template>
          </el-table-column>
          <el-table-column label="创建人" width="120">
            <template #default="{ row }">{{ row.creatorName }}</template>
          </el-table-column>
          <el-table-column label="最后访问" width="160">
            <template #default="{ row }">{{ formatDateTime(row.lastAccessTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" text @click.stop="handlePreview(row)">预览</el-button>
              <el-button type="primary" size="small" text @click.stop="handleEdit(row)">编辑</el-button>
              <el-dropdown @command="(cmd) => handleAction(cmd, row)">
                <el-button type="primary" size="small" text>更多<el-icon class="el-icon--right"><arrow-down /></el-icon></el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="download">下载</el-dropdown-item>
                    <el-dropdown-item command="share">分享</el-dropdown-item>
                    <el-dropdown-item command="archive">归档</el-dropdown-item>
                    <el-dropdown-item command="versions">版本历史</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[12, 24, 48, 96]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadDocuments"
          @current-change="loadDocuments"
        />
      </div>
    </el-card>

    <!-- 文档详情对话框 -->
    <DocumentDetailDialog v-model="detailDialogVisible" :document-id="currentDocumentId" @refresh="loadDocuments" />

    <!-- 分享对话框 -->
    <ShareDialog v-model="shareDialogVisible" :document="currentDocument" @success="handleShareSuccess" />

    <!-- 版本历史对话框 -->
    <VersionDialog v-model="versionDialogVisible" :document-id="currentDocumentId" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, Grid, List, Document, User, Clock, Star, UserFilled, More, ArrowDown, SortUp, SortDown } from '@element-plus/icons-vue'
import * as recentDocApi from '@/api/recent-document'
import type { RecentDocumentVO, RecentDocumentQueryDTO, DocumentStatistics, DocumentStatus } from '@/api/recent-document'

// 组件（简化版，实际应创建独立组件文件）
const DocumentDetailDialog = { template: '<div></div>' }
const ShareDialog = { template: '<div></div>' }
const VersionDialog = { template: '<div></div>' }

// 数据
const loading = ref(false)
const viewMode = ref<'grid' | 'list'>('grid')
const documentList = ref<RecentDocumentVO[]>([])
const total = ref(0)
const selectedDocuments = ref<RecentDocumentVO[]>([])
const currentDocument = ref<RecentDocumentVO | null>(null)
const currentDocumentId = ref(0)
const detailDialogVisible = ref(false)
const shareDialogVisible = ref(false)
const versionDialogVisible = ref(false)

const statistics = ref<DocumentStatistics>({
  totalCount: 0,
  draftCount: 0,
  editingCount: 0,
  reviewingCount: 0,
  archivedCount: 0,
  todayCount: 0,
  weekCount: 0,
  monthCount: 0,
  typeStatistics: { contractCount: 0, reportCount: 0, planCount: 0, noticeCount: 0, otherCount: 0 },
  categoryStatistics: { legalCount: 0, procurementCount: 0, hrCount: 0, financeCount: 0, operationCount: 0, otherCount: 0 }
})

const queryParams = reactive<RecentDocumentQueryDTO>({
  keyword: '',
  documentTypes: [],
  statuses: [],
  categories: [],
  timeRange: undefined,
  sortField: 'lastAccessTime',
  sortOrder: 'DESC',
  page: 1,
  pageSize: 12
})

// 统计卡片
const statsCards = computed(() => [
  { key: 'all', label: '全部文档', value: statistics.value.totalCount, icon: Document, color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { key: 'editing', label: '编辑中', value: statistics.value.editingCount, icon: Document, color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { key: 'today', label: '今日访问', value: statistics.value.todayCount, icon: Clock, color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { key: 'week', label: '本周新增', value: statistics.value.weekCount, icon: Document, color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
])

// 加载统计
const loadStatistics = async () => {
  try {
    statistics.value = await recentDocApi.getDocumentStatistics()
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 加载文档列表
const loadDocuments = async () => {
  try {
    loading.value = true
    const data = await recentDocApi.queryRecentDocuments(queryParams)
    documentList.value = data.data
    total.value = data.total
  } catch (error) {
    console.error('加载文档失败:', error)
    ElMessage.error('加载文档失败')
  } finally {
    loading.value = false
  }
}

// 快速筛选
const applyQuickFilter = (filter: string) => {
  queryParams.keyword = ''
  queryParams.documentTypes = []
  queryParams.statuses = []
  switch (filter) {
    case 'editing':
      queryParams.statuses = ['EDITING']
      break
    case 'today':
      queryParams.timeRange = 'TODAY'
      break
    case 'week':
      queryParams.timeRange = 'LAST_7_DAYS'
      break
  }
  loadDocuments()
}

// 时间范围变化
const handleTimeRangeChange = () => {
  loadDocuments()
}

// 切换排序
const toggleSortOrder = () => {
  queryParams.sortOrder = queryParams.sortOrder === 'ASC' ? 'DESC' : 'ASC'
  loadDocuments()
}

// 选择变化
const handleSelectionChange = (selection: RecentDocumentVO[]) => {
  selectedDocuments.value = selection
}

// 点击文档
const handleDocumentClick = (doc: RecentDocumentVO) => {
  currentDocumentId.value = doc.documentId
  detailDialogVisible.value = true
  recentDocApi.recordAccess(doc.documentId)
}

// 预览
const handlePreview = async (doc: RecentDocumentVO) => {
  try {
    const previewUrl = await recentDocApi.previewDocument(doc.documentId)
    window.open(previewUrl, '_blank')
  } catch (error) {
    ElMessage.error('预览失败')
  }
}

// 编辑
const handleEdit = (doc: RecentDocumentVO) => {
  ElMessage.info(`编辑文档: ${doc.documentName}`)
}

// 操作
const handleAction = async (command: string, doc: RecentDocumentVO) => {
  currentDocument.value = doc
  currentDocumentId.value = doc.documentId

  switch (command) {
    case 'download':
      try {
        const url = await recentDocApi.downloadDocument(doc.documentId)
        window.open(url, '_blank')
        ElMessage.success('下载成功')
      } catch (error) {
        ElMessage.error('下载失败')
      }
      break
    case 'share':
      shareDialogVisible.value = true
      break
    case 'archive':
      await recentDocApi.archiveDocument(doc.documentId)
      ElMessage.success('归档成功')
      loadDocuments()
      break
    case 'versions':
      versionDialogVisible.value = true
      break
  }
}

// 批量操作
const handleBatchAction = async (command: string) => {
  const ids = selectedDocuments.value.map(d => d.documentId)
  try {
    await recentDocApi.batchDocumentAction(ids, command)
    ElMessage.success('批量操作成功')
    loadDocuments()
  } catch (error) {
    ElMessage.error('批量操作失败')
  }
}

// 分享成功
const handleShareSuccess = () => {
  loadDocuments()
}

// 导出
const handleExport = async () => {
  try {
    const url = await recentDocApi.exportDocuments(queryParams)
    window.open(url, '_blank')
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

// 辅助函数
const getStatusText = (status: DocumentStatus) => {
  const map: Record<DocumentStatus, string> = {
    DRAFT: '草稿',
    EDITING: '编辑中',
    REVIEWING: '审核中',
    APPROVED: '已批准',
    ARCHIVED: '已归档',
    DELETED: '已删除'
  }
  return map[status] || status
}

const getStatusType = (status: DocumentStatus) => {
  const map: Record<DocumentStatus, any> = {
    DRAFT: 'info',
    EDITING: 'warning',
    REVIEWING: 'primary',
    APPROVED: 'success',
    ARCHIVED: '',
    DELETED: 'danger'
  }
  return map[status] || ''
}

const formatTime = (time: string) => {
  if (!time) return ''
  const diff = Date.now() - new Date(time).getTime()
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}小时前`
  const days = Math.floor(hours / 24)
  if (days < 7) return `${days}天前`
  return new Date(time).toLocaleDateString('zh-CN')
}

const formatDateTime = (time: string) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

// 生命周期
onMounted(() => {
  loadStatistics()
  loadDocuments()
})
</script>

<style scoped lang="scss">
.recent-documents-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

// 统计卡片
.statistics-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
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

// 视图切换
.view-toggle {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  .sort-control {
    display: flex;
    align-items: center;
    gap: 8px;

    .sort-label {
      font-size: 14px;
      color: #606266;
    }
  }
}

// 卡片视图
.documents-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  min-height: 400px;

  .document-card {
    border: 1px solid #EBEEF5;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s;
    background: white;

    &:hover {
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
      transform: translateY(-4px);
    }

    .card-header {
      position: relative;
      height: 160px;
      background: #f5f7fa;

      .card-thumbnail {
        width: 100%;
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }

        .default-icon {
          font-size: 64px;
          color: #C0C4CC;
        }
      }

      .card-checkbox {
        position: absolute;
        top: 8px;
        left: 8px;
      }
    }

    .card-body {
      padding: 12px;

      .card-title {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 8px;
        font-size: 14px;
        font-weight: 500;
        color: #303133;

        span {
          flex: 1;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .favorite-icon {
          color: #f59e0b;
        }
      }

      .card-meta {
        display: flex;
        gap: 8px;
        margin-bottom: 8px;
        flex-wrap: wrap;
      }

      .card-info {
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

    .card-footer {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 8px 12px;
      border-top: 1px solid #EBEEF5;
    }
  }
}

// 列表视图
.doc-info {
  display: flex;
  align-items: center;
  gap: 12px;

  .doc-icon {
    font-size: 32px;
    color: #409EFF;
  }

  .doc-details {
    flex: 1;

    .doc-name {
      font-size: 14px;
      font-weight: 500;
      color: #303133;
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 4px;

      .favorite-small {
        color: #f59e0b;
        font-size: 14px;
      }
    }

    .doc-number {
      font-size: 12px;
      color: #909399;
    }
  }
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
