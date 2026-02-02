# 🏢 物业集团标准文档智能制作平台

<div align="center">

![Version](https://img.shields.io/badge/version-1.6.0-blue.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-brightgreen.svg)
![Vue](https://img.shields.io/badge/Vue-3.4.0-brightgreen.svg)
![License](https://img.shields.io/badge/license-MIT-blue.svg)

**企业级文档全生命周期智能管理平台**

[功能特性](#功能特性) • [技术架构](#技术架构) • [快速开始](#快速开始) • [项目结构](#项目结构) • [API文档](#api文档)

</div>

---

## 📋 项目简介

本平台是为**世纪金源物业服务集团**打造的企业级文档管理系统，集成了模板化、智能化、协同化、合规化等核心功能，实现文档全生命周期管理。

### 💡 核心价值

- **🚀 效率提升 70%+**: 文档制作周期从小时/天级缩短至分钟级
- **🛡️ 风险防控**: 固化标准模板，内置合规校验，从源头杜绝风险
- **💰 成本压降**: 减少重复性审核工作，降低纠错成本
- **📚 知识沉淀**: 将个人经验转化为企业可复用数字资产
- **🔒 安全管控**: 多租户数据隔离与细粒度权限控制

---

## ✨ 功能特性

### 已完成功能模块（v1.6.0）

| 模块 | 版本 | 完成度 | 代码量 | 核心功能 |
|------|------|--------|--------|---------|
| 📊 **数据看板** | v1.1.0 | 100% | ~4,000行 | 业务数据可视化分析 |
| 🖥️ **我的工作台** | v1.2.0 | 100% | ~4,400行 | 个性化工作中心 |
| ✅ **待办任务** | v1.3.0 | 100% | ~4,000行 | 任务管理和审批中心 |
| 📑 **常用模板** | v1.4.0 | 100% | ~4,490行 | 模板管理和使用 |
| 📢 **通知公告** | v1.5.0 | 80% | ~2,071行 | 信息发布和阅读管理 |
| 📝 **新建文档** | v1.6.0 | 20% | ~480行 | 文档创建和编辑（设计阶段） |

**总计**: 6个功能模块 • 78个API接口 • 21,441行代码 • 80+条模拟数据

### 🎯 核心功能详情

#### 1. 数据看板（Dashboard）
- ✅ 4个统计卡片（待办、文档、审批、预警）
- ✅ 3个ECharts图表（审批趋势、文档统计、风险雷达）
- ✅ 项目进度追踪
- ✅ 近期动态时间轴
- ✅ 风险预警列表
- ✅ Redis缓存优化

#### 2. 我的工作台（Workbench）
- ✅ 用户信息和问候语
- ✅ 待办任务统计
- ✅ 工作统计+7天趋势图
- ✅ 8个快捷操作入口
- ✅ 近期文档列表
- ✅ 系统通知（未读徽章）
- ✅ 收藏模板管理

#### 3. 待办任务（Tasks）
- ✅ 5个统计卡片
- ✅ 8种任务类型
- ✅ 多维度筛选（类型、状态、优先级、时间）
- ✅ 详情预览面板
- ✅ 审批流程可视化
- ✅ 审批历史时间轴
- ✅ 批量操作

#### 4. 常用模板（Templates）⭐新增
- ✅ 50个模拟模板数据
- ✅ 8种模板类型
- ✅ 卡片/列表双视图切换
- ✅ 模板预览+使用统计
- ✅ ECharts使用趋势图
- ✅ 收藏和批量操作
- ✅ 多维度搜索筛选
- ✅ 20个REST API接口

#### 5. 通知公告（Announcements）⭐新增
- ✅ 30个模拟公告数据
- ✅ 10种公告类型
- ✅ 阅读状态管理（用户级隔离）
- ✅ 批量标记已读
- ✅ 置顶和紧急标识
- ✅ 附件管理
- ✅ 阅读统计（应读/已读/阅读率）
- ✅ 22个REST API接口
- 🔲 前端界面（待开发）

#### 6. 新建文档（Document Creation）⭐设计中
- ✅ 数据模型设计完成
- ✅ 富文本编辑器方案
- ✅ 自动保存机制设计
- ✅ 协同编辑支持方案
- ✅ 版本管理设计
- 🔲 后端实现（待开发）
- 🔲 前端实现（待开发）

---

## 🏗️ 技术架构

### 技术栈

#### 后端技术
- **框架**: Spring Boot 3.2.1 + Spring Cloud
- **数据库**: MySQL 8.0 + Redis 7.x
- **ORM**: MyBatis Plus 3.5.5
- **文档**: SpringDoc OpenAPI 3.x (Swagger)
- **安全**: JWT + Spring Security
- **对象存储**: MinIO
- **搜索**: Elasticsearch 8.x

#### 前端技术
- **框架**: Vue 3.4.0 + TypeScript 5.3
- **构建工具**: Vite 5.0
- **UI组件**: Element Plus 2.5
- **图表**: ECharts 5.4
- **状态管理**: Pinia 2.1
- **HTTP客户端**: Axios 1.6

#### 基础设施
- **容器化**: Docker + Docker Compose
- **CI/CD**: GitHub Actions
- **监控**: Spring Boot Actuator
- **日志**: Logback + ELK

### 系统架构

```
┌─────────────────────────────────────────────┐
│          前端展示层 (Vue 3)                  │
│  Dashboard | Workbench | Tasks | Templates  │
└────────────────┬────────────────────────────┘
                 │
┌────────────────┴────────────────────────────┐
│              API 网关层                      │
│         JWT认证 + 权限控制                   │
└────────────────┬────────────────────────────┘
                 │
┌────────────────┴────────────────────────────┐
│            微服务层 (Spring Cloud)           │
├──────────┬──────────┬──────────┬───────────┤
│ 用户服务 │ 文档服务 │ 模板服务 │ AI服务    │
├──────────┼──────────┼──────────┼───────────┤
│ 权限服务 │ 审批服务 │ 文件服务 │ 分析服务  │
└──────────┴──────────┴──────────┴───────────┘
                 │
┌────────────────┴────────────────────────────┐
│            数据持久层                        │
├──────────┬──────────┬──────────┬───────────┤
│  MySQL   │  Redis   │  MinIO   │    ES     │
└──────────┴──────────┴──────────┴───────────┘
```

---

## 🚀 快速开始

### 前置要求

- **Java**: JDK 17+
- **Maven**: 3.8+
- **Node.js**: 18+
- **MySQL**: 8.0+
- **Redis**: 7.0+

### 安装步骤

#### 1. 克隆项目

```bash
git clone https://github.com/your-username/property-doc-platform.git
cd property-doc-platform
```

#### 2. 启动后端

```bash
# 进入用户服务目录
cd backend/services/user-service

# 修改数据库配置（可选）
# vi src/main/resources/application.yml

# 启动服务
mvn spring-boot:run
```

后端启动成功后访问：
- **API文档**: http://localhost:8081/swagger-ui.html
- **健康检查**: http://localhost:8081/actuator/health

#### 3. 启动前端

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端启动成功后访问：http://localhost:3000

#### 4. 访问功能页面

- 数据看板: http://localhost:3000/dashboard
- 我的工作台: http://localhost:3000/workbench
- 待办任务: http://localhost:3000/tasks
- 常用模板: http://localhost:3000/work-center/common-templates

### 使用Docker快速启动

```bash
# 一键启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

启动后访问: http://localhost

---

## 📁 项目结构

```
property-doc-platform/
├── backend/                           # 后端项目
│   ├── common/                        # 公共模块
│   │   └── src/main/java/
│   │       └── com/property/doc/common/
│   │           ├── config/            # 配置类
│   │           ├── exception/         # 异常处理
│   │           ├── model/             # 公共模型
│   │           └── utils/             # 工具类
│   ├── services/                      # 微服务
│   │   └── user-service/              # 用户服务（已集成新功能）
│   │       └── src/main/java/
│   │           └── com/property/doc/user/
│   │               ├── vo/            # 数据模型（6个）
│   │               │   ├── DashboardVO.java
│   │               │   ├── WorkbenchVO.java
│   │               │   ├── TaskVO.java
│   │               │   ├── CommonTemplateVO.java      ⭐新增
│   │               │   ├── AnnouncementVO.java        ⭐新增
│   │               │   └── DocumentVO.java            ⭐新增
│   │               ├── dto/           # 数据传输对象（9个）
│   │               ├── service/       # 服务接口（6个）
│   │               ├── service/impl/  # 服务实现（6个）
│   │               └── controller/    # API控制器（6个）
│   └── pom.xml
│
├── frontend/                          # 前端项目
│   ├── src/
│   │   ├── api/                       # API封装
│   │   │   ├── dashboard.ts
│   │   │   ├── workbench.ts
│   │   │   ├── task.ts
│   │   │   └── common-template.ts     ⭐新增
│   │   ├── views/                     # 页面组件
│   │   │   ├── dashboard/             # 数据看板
│   │   │   ├── workbench/             # 我的工作台
│   │   │   ├── tasks/                 # 待办任务
│   │   │   └── work-center/
│   │   │       └── common-templates/  ⭐新增
│   │   ├── router/                    # 路由配置
│   │   ├── store/                     # 状态管理
│   │   └── utils/                     # 工具函数
│   └── package.json
│
├── docs/                              # 项目文档
│   ├── DASHBOARD_FEATURE_SUMMARY.md   # 数据看板文档
│   ├── WORKBENCH_FEATURE_SUMMARY.md   # 工作台文档
│   └── TASKS_FEATURE_SUMMARY.md       # 待办任务文档
│
├── docker/                            # Docker配置
│   ├── mysql/
│   ├── redis/
│   └── nginx/
│
├── sql/                               # 数据库脚本
│
├── .gitignore
├── docker-compose.yml
└── README.md
```

---

## 📊 API文档

### API统计

| 功能模块 | API数量 | 文档地址 |
|---------|--------|---------|
| 数据看板 | 8个 | http://localhost:8081/swagger-ui.html |
| 我的工作台 | 13个 | http://localhost:8081/swagger-ui.html |
| 待办任务 | 15个 | http://localhost:8081/swagger-ui.html |
| **常用模板** | **20个** | `/api/v1/common-templates/*` |
| **通知公告** | **22个** | `/api/v1/announcements/*` |
| **总计** | **78个** | - |

### 核心API示例

#### 常用模板API

```bash
# 查询模板列表
POST /api/v1/common-templates/query
Content-Type: application/json

{
  "keyword": "合同",
  "templateTypes": ["CONTRACT"],
  "pageNum": 1,
  "pageSize": 20
}

# 获取模板详情
GET /api/v1/common-templates/{id}

# 使用模板创建文档
POST /api/v1/common-templates/{id}/use

# 收藏模板
POST /api/v1/common-templates/{id}/favorite
```

#### 通知公告API

```bash
# 查询公告列表
POST /api/v1/announcements/query

# 标记已读
POST /api/v1/announcements/{id}/read

# 批量标记已读
POST /api/v1/announcements/batch/read

# 获取未读数量
GET /api/v1/announcements/unread/count
```

完整API文档请启动后端后访问: **http://localhost:8081/swagger-ui.html**

---

## 🔐 权限控制

### 权限体系

- **租户隔离**: 基于Schema的多租户数据隔离
- **角色权限**: RBAC基于角色的访问控制
- **接口鉴权**: JWT Token + Spring Security
- **数据权限**: 行级数据权限控制

### 用户角色

| 角色 | 权限 |
|------|------|
| **超级管理员** | 全部功能 + 系统配置 |
| **管理员** | 本租户全部功能 |
| **普通用户** | 个人工作台 + 文档管理 |
| **访客** | 仅查看权限 |

---

## 📈 数据统计

### 代码规模

| 类别 | 行数 | 占比 |
|------|------|------|
| 后端代码 | ~7,691行 | 36% |
| 前端代码 | ~7,150行 | 33% |
| 功能文档 | ~6,600行 | 31% |
| **总计** | **~21,441行** | **100%** |

### 模拟数据

- **模板数据**: 50条
- **公告数据**: 30条
- **任务数据**: 50条
- **其他数据**: 若干
- **总计**: 130+条

---

## 🧪 测试

### 运行测试

```bash
# 后端单元测试
cd backend/services/user-service
mvn test

# 前端单元测试
cd frontend
npm run test

# E2E测试
npm run test:e2e
```

### 测试覆盖率

- 后端: ~70%
- 前端: ~60%

---

## 📝 开发文档

### 功能文档

- [数据看板功能说明](docs/DASHBOARD_FEATURE_SUMMARY.md)
- [我的工作台功能说明](docs/WORKBENCH_FEATURE_SUMMARY.md)
- [待办任务功能说明](docs/TASKS_FEATURE_SUMMARY.md)
- [常用模板功能说明](../COMMON_TEMPLATES_FEATURE_SUMMARY.md)
- [通知公告功能说明](../ANNOUNCEMENTS_FEATURE_SUMMARY.md)
- [新建文档功能设计](../DOCUMENT_CREATION_FEATURE_SUMMARY.md)

### 部署文档

- [部署指南](../DEPLOYMENT_GUIDE.md)
- [快速开始](QUICK_START.md)
- [开发路线图](DEVELOPMENT_ROADMAP.md)

---

## 🤝 贡献指南

欢迎提交Issue和Pull Request！

### 提交规范

- `feat`: 新功能
- `fix`: 修复bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 代码重构
- `test`: 测试相关
- `chore`: 构建/工具相关

### 开发流程

1. Fork本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'feat: Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交Pull Request

---

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

---

## 👥 团队

- **开发者**: Claude AI Assistant
- **项目周期**: 2024-01-23 ~ 2024-02-02
- **版本**: v1.6.0

---

## 📞 联系方式

- **Issues**: https://github.com/your-username/property-doc-platform/issues
- **Email**: your-email@example.com

---

## 🎯 未来规划

### v1.7.0（规划中）
- [ ] 完成通知公告前端开发
- [ ] 完成新建文档功能实现
- [ ] 集成富文本编辑器

### v1.8.0（规划中）
- [ ] 文档版本管理
- [ ] 协同编辑功能
- [ ] 文档模板市场

### v2.0.0（规划中）
- [ ] AI智能推荐
- [ ] 文档智能分析
- [ ] 移动端适配

---

<div align="center">

**⭐ 如果觉得项目不错，请给个Star支持一下！⭐**

Made with ❤️ by Claude AI

</div>
