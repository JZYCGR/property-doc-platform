import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

NProgress.configure({ showSpinner: false })

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'House' }
      },
      // 文档编制
      {
        path: '/document/create',
        name: 'DocumentCreate',
        component: () => import('@/views/document/create.vue'),
        meta: { title: '新建文档', icon: 'Document' }
      },
      {
        path: '/document/list',
        name: 'DocumentList',
        component: () => import('@/views/document/list.vue'),
        meta: { title: '我的文档', icon: 'Folder' }
      },
      {
        path: '/document/draft',
        name: 'DocumentDraft',
        component: () => import('@/views/document/draft.vue'),
        meta: { title: '我的草稿', icon: 'Edit' }
      },
      // 模板管理
      {
        path: '/template/center',
        name: 'TemplateCenter',
        component: () => import('@/views/template/center.vue'),
        meta: { title: '模板中心', icon: 'Files' }
      },
      {
        path: '/template/clause',
        name: 'TemplateClause',
        component: () => import('@/views/template/clause.vue'),
        meta: { title: '标准条款库', icon: 'List' }
      },
      {
        path: '/template/parameter',
        name: 'TemplateParameter',
        component: () => import('@/views/template/parameter.vue'),
        meta: { title: '业务参数库', icon: 'SetUp' }
      },
      // 项目管理
      {
        path: '/project/list',
        name: 'ProjectList',
        component: () => import('@/views/project/list.vue'),
        meta: { title: '项目列表', icon: 'Briefcase' }
      },
      // 流程中心
      {
        path: '/workflow/start',
        name: 'WorkflowStart',
        component: () => import('@/views/workflow/start.vue'),
        meta: { title: '发起流程', icon: 'CirclePlus' }
      },
      {
        path: '/workflow/todo',
        name: 'WorkflowTodo',
        component: () => import('@/views/workflow/todo.vue'),
        meta: { title: '待我审批', icon: 'Bell' }
      },
      {
        path: '/workflow/done',
        name: 'WorkflowDone',
        component: () => import('@/views/workflow/done.vue'),
        meta: { title: '已处理', icon: 'CircleCheck' }
      },
      // AI智能体
      {
        path: '/ai/assistant',
        name: 'AiAssistant',
        component: () => import('@/views/ai/assistant.vue'),
        meta: { title: '文档智囊', icon: 'ChatDotSquare' }
      },
      {
        path: '/ai/qa',
        name: 'AiQA',
        component: () => import('@/views/ai/qa.vue'),
        meta: { title: '智能问答', icon: 'QuestionFilled' }
      },
      // 系统管理
      {
        path: '/system/tenant',
        name: 'SystemTenant',
        component: () => import('@/views/system/tenant.vue'),
        meta: { title: '租户管理', icon: 'OfficeBuilding' }
      },
      {
        path: '/system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/user.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: '/system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/role.vue'),
        meta: { title: '角色管理', icon: 'Avatar' }
      },
      {
        path: '/system/menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  NProgress.start()

  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 物业文档平台`
  }

  // 简单的登录判断
  const token = localStorage.getItem('token')
  if (!token && to.path !== '/login') {
    next('/login')
  } else {
    next()
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
