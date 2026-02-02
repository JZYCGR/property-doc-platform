<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="layout-aside">
      <div class="logo-container">
        <img v-if="!isCollapse" src="/logo.png" alt="Logo" class="logo">
        <span v-if="!isCollapse" class="logo-text">物业文档平台</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        router
        class="layout-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><House /></el-icon>
          <span>工作台</span>
        </el-menu-item>

        <el-sub-menu index="document">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>文档编制</span>
          </template>
          <el-menu-item index="/document/create">新建文档</el-menu-item>
          <el-menu-item index="/document/list">我的文档</el-menu-item>
          <el-menu-item index="/document/draft">我的草稿</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="template">
          <template #title>
            <el-icon><Files /></el-icon>
            <span>模板管理</span>
          </template>
          <el-menu-item index="/template/center">模板中心</el-menu-item>
          <el-menu-item index="/template/clause">标准条款库</el-menu-item>
          <el-menu-item index="/template/parameter">业务参数库</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/project/list">
          <el-icon><Briefcase /></el-icon>
          <span>项目管理</span>
        </el-menu-item>

        <el-sub-menu index="workflow">
          <template #title>
            <el-icon><Connection /></el-icon>
            <span>流程中心</span>
          </template>
          <el-menu-item index="/workflow/start">发起流程</el-menu-item>
          <el-menu-item index="/workflow/todo">
            <span>待我审批</span>
            <el-badge v-if="todoCount > 0" :value="todoCount" class="badge-item" />
          </el-menu-item>
          <el-menu-item index="/workflow/done">已处理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="ai">
          <template #title>
            <el-icon><ChatDotSquare /></el-icon>
            <span>AI智能体</span>
          </template>
          <el-menu-item index="/ai/assistant">文档智囊</el-menu-item>
          <el-menu-item index="/ai/qa">智能问答</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/tenant">租户管理</el-menu-item>
          <el-menu-item index="/system/user">用户管理</el-menu-item>
          <el-menu-item index="/system/role">角色管理</el-menu-item>
          <el-menu-item index="/system/menu">菜单管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <!-- 主体区域 -->
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>

          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRouteMeta.title">
              {{ currentRouteMeta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-space :size="20">
            <el-tooltip content="通知" placement="bottom">
              <el-badge :value="noticeCount" :hidden="noticeCount === 0">
                <el-icon :size="20"><Bell /></el-icon>
              </el-badge>
            </el-tooltip>

            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
                <span class="username">{{ userInfo.username }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="settings">设置</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </el-space>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const isCollapse = ref(false)
const todoCount = ref(5)
const noticeCount = ref(3)

const userInfo = reactive({
  username: 'admin',
  realName: '管理员',
  tenantName: '世纪金源物业服务集团'
})

const activeMenu = computed(() => route.path)
const currentRouteMeta = computed(() => route.meta)

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command: string) => {
  switch (command) {
    case 'profile':
      ElMessage.info('个人中心功能开发中...')
      break
    case 'settings':
      ElMessage.info('设置功能开发中...')
      break
    case 'logout':
      localStorage.removeItem('token')
      router.push('/login')
      ElMessage.success('退出成功')
      break
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
}

.layout-aside {
  background-color: #001529;
  transition: width 0.3s;
  overflow: hidden;

  .logo-container {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 16px;
    background-color: #002140;

    .logo {
      width: 32px;
      height: 32px;
    }

    .logo-text {
      margin-left: 12px;
      font-size: 16px;
      font-weight: 600;
      color: #fff;
    }
  }

  .layout-menu {
    border-right: none;
    background-color: #001529;

    :deep(.el-menu-item),
    :deep(.el-sub-menu__title) {
      color: rgba(255, 255, 255, 0.65);

      &:hover {
        background-color: rgba(255, 255, 255, 0.08) !important;
        color: #fff;
      }
    }

    :deep(.el-menu-item.is-active) {
      background-color: #1890ff !important;
      color: #fff;
    }
  }
}

.layout-header {
  background-color: #fff;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;

  .header-left {
    display: flex;
    align-items: center;

    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      margin-right: 20px;
      transition: all 0.3s;

      &:hover {
        color: #1890ff;
      }
    }
  }

  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;

      .username {
        margin-left: 8px;
        font-size: 14px;
      }
    }
  }
}

.layout-main {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}

.badge-item {
  margin-left: 8px;
}

// 路由动画
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
