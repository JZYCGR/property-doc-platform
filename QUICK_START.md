# 快速启动指南

## 项目位置
```
/Users/zhiyou/Downloads/chrome/property-doc-platform
```

## 🚀 一分钟快速体验（推荐）

如果你的电脑已经安装了 Docker，使用以下命令一键启动整个系统：

```bash
cd /Users/zhiyou/Downloads/chrome/property-doc-platform
docker-compose up -d
```

等待3-5分钟后访问：
- **前端**: http://localhost
- **登录账号**: admin / admin123
- **租户ID**: GROUP_HQ

## 📋 本地开发模式

### 步骤1: 启动数据库

```bash
# 启动MySQL（确保MySQL服务正在运行）
mysql.server start  # macOS
# 或
sudo systemctl start mysql  # Linux

# 创建数据库并导入数据
cd /Users/zhiyou/Downloads/chrome/property-doc-platform
mysql -uroot -p < backend/sql/01_init_database.sql
mysql -uroot -p < backend/sql/02_template_document.sql
mysql -uroot -p < backend/sql/03_workflow_ai.sql
```

**默认数据**:
- 超级管理员: admin / admin123
- 租户: GROUP_HQ (世纪金源物业服务集团)

### 步骤2: 启动Redis

```bash
# macOS
redis-server

# Linux
sudo systemctl start redis

# 或使用Docker
docker run -d --name redis -p 6379:6379 redis:7-alpine
```

### 步骤3: 启动后端服务

```bash
cd /Users/zhiyou/Downloads/chrome/property-doc-platform/backend

# 1. 先编译公共模块
cd common
mvn clean install

# 2. 启动用户服务
cd ../services/user-service
mvn spring-boot:run
```

后端启动成功标志:
```
====================================
用户服务启动成功！
====================================
```

访问: http://localhost:8081/actuator/health 应返回 `{"status":"UP"}`

### 步骤4: 启动前端

```bash
cd /Users/zhiyou/Downloads/chrome/property-doc-platform/frontend

# 安装依赖（首次运行）
npm install

# 启动开发服务器
npm run dev
```

浏览器会自动打开: http://localhost:3000

## 🔐 登录系统

打开浏览器访问前端地址，输入以下信息登录：

```
租户ID: GROUP_HQ
用户名: admin
密码: admin123
```

## 📱 系统功能预览

登录后你可以看到：

### 1. 工作台
- 数据统计（文档数、模板数、待审批、项目数）
- 最近文档列表
- 常用模板
- 待办任务
- 系统通知

### 2. 菜单导航
- **工作中心**: 工作台、待办任务、最近文档
- **文档编制**: 新建文档、我的文档、我的草稿
- **模板管理**: 模板中心、标准条款库、业务参数库
- **项目管理**: 项目列表
- **流程中心**: 发起流程、待我审批、已处理
- **AI智能体**: 文档智囊、智能问答
- **系统管理**: 租户管理、用户管理、角色管理、菜单管理

## ⚠️ 常见问题

### 问题1: 数据库连接失败

**现象**: 后端启动报错 `Communications link failure`

**解决**:
```bash
# 检查MySQL是否启动
mysql.server status  # macOS
sudo systemctl status mysql  # Linux

# 检查端口占用
lsof -i :3306

# 测试连接
mysql -h127.0.0.1 -uroot -p
```

### 问题2: Redis连接失败

**现象**: 后端启动报错 `Unable to connect to Redis`

**解决**:
```bash
# 检查Redis是否启动
redis-cli ping  # 应返回PONG

# 如果没有启动
redis-server
```

### 问题3: 前端依赖安装失败

**现象**: `npm install` 报错

**解决**:
```bash
# 使用国内镜像
npm config set registry https://registry.npmmirror.com

# 清除缓存重试
npm cache clean --force
npm install
```

### 问题4: Maven依赖下载慢

**解决**: 使用阿里云镜像

在 `~/.m2/settings.xml` 添加：
```xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>
```

## 🔧 开发工具推荐

### 后端开发
- **IDE**: IntelliJ IDEA 2023+
- **数据库**: Navicat / DBeaver
- **API测试**: Postman / Apifox

### 前端开发
- **IDE**: VS Code
- **插件**:
  - Vue Language Features (Volar)
  - TypeScript Vue Plugin (Volar)
  - ESLint
  - Prettier

## 📚 进阶阅读

- [完整开发文档](docs/GETTING_STARTED.md)
- [项目总结](PROJECT_SUMMARY.md)
- [架构设计](README.md)

## 🎯 下一步开发

当前已完成一期基础架构（约40%），后续开发优先级：

**高优先级（核心业务）**:
1. 文档服务 - 文档CRUD
2. 模板服务 - 模板管理
3. 文档生成引擎 - Word模板替换
4. 文件上传下载 - MinIO集成

**中优先级（智能化）**:
5. AI服务 - 智能生成与优化
6. OCR识别 - 信息提取
7. 审批流程 - 工作流引擎

**低优先级（高级功能）**:
8. 协同编辑 - WebSocket
9. 数据分析 - ECharts看板
10. 移动端适配

## 💡 提示

- 首次启动建议使用Docker Compose，最简单
- 本地开发模式适合前后端联调
- 查看日志了解启动过程
- 遇到问题先查看控制台错误信息

---

祝开发愉快！如有问题请查看 `docs/GETTING_STARTED.md` 获取更多帮助。
