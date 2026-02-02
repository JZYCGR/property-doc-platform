# 快速开始指南

## 一、环境准备

### 1.1 系统要求

- **操作系统**: Windows 10+, macOS 10.15+, Linux
- **JDK**: 17 或更高版本
- **Node.js**: 18 或更高版本
- **Maven**: 3.8+
- **MySQL**: 8.0+
- **Redis**: 7.x
- **Docker**: 20.10+ (可选，用于容器化部署)

### 1.2 开发工具推荐

- **后端IDE**: IntelliJ IDEA 2023+
- **前端IDE**: VS Code
- **数据库工具**: Navicat / DBeaver
- **API测试**: Postman / Apifox

## 二、本地开发环境搭建

### 2.1 克隆项目

```bash
cd /path/to/your/workspace
# 项目已在本地: /Users/zhiyou/Downloads/chrome/property-doc-platform
```

### 2.2 数据库初始化

1. 启动MySQL服务

```bash
# macOS (Homebrew安装)
brew services start mysql

# Linux (systemd)
sudo systemctl start mysql
```

2. 创建数据库并导入初始数据

```bash
# 方式1: 使用MySQL命令行
mysql -uroot -p < backend/sql/01_init_database.sql
mysql -uroot -p < backend/sql/02_template_document.sql
mysql -uroot -p < backend/sql/03_workflow_ai.sql

# 方式2: 使用Navicat等图形化工具导入SQL文件
```

3. 验证数据库

```sql
USE property_doc_platform;
SHOW TABLES;
SELECT * FROM sys_tenant;
SELECT * FROM sys_user;
```

### 2.3 启动Redis

```bash
# macOS (Homebrew安装)
brew services start redis

# Linux (systemd)
sudo systemctl start redis

# Docker方式
docker run -d --name redis -p 6379:6379 redis:7-alpine
```

### 2.4 后端服务启动

```bash
cd backend

# 1. 编译公共模块
cd common
mvn clean install
cd ..

# 2. 启动用户服务
cd services/user-service
mvn spring-boot:run

# 服务启动成功后访问: http://localhost:8081
```

**验证后端服务**:
- 访问 http://localhost:8081/actuator/health 应该返回 `{"status":"UP"}`

### 2.5 前端启动

```bash
cd frontend

# 1. 安装依赖
npm install

# 2. 启动开发服务器
npm run dev

# 前端将自动打开浏览器: http://localhost:3000
```

## 三、Docker Compose 一键部署

如果你想快速体验完整系统，推荐使用Docker Compose:

```bash
# 在项目根目录
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f user-service

# 停止所有服务
docker-compose down
```

服务访问地址:
- **前端**: http://localhost
- **用户服务**: http://localhost:8081
- **MySQL**: localhost:3306
- **Redis**: localhost:6379
- **MinIO**: http://localhost:9001 (admin / admin123456)

## 四、功能验证

### 4.1 登录系统

打开浏览器访问 http://localhost:3000

```
租户ID: GROUP_HQ
用户名: admin
密码: admin123
```

### 4.2 测试核心功能

1. **工作台**: 查看统计数据和最近文档
2. **新建文档**: 选择模板创建文档
3. **模板中心**: 浏览可用模板
4. **用户管理**: 管理系统用户
5. **租户管理**: 管理租户信息

## 五、开发指南

### 5.1 后端开发

#### 添加新的API接口

```java
@RestController
@RequestMapping("/api/v1/example")
public class ExampleController {

    @GetMapping("/list")
    public Result<List<ExampleVO>> list() {
        // 租户ID自动从TenantContext获取
        String tenantId = TenantContext.getTenantId();
        // 业务逻辑
        return Result.success(data);
    }
}
```

#### 数据库实体类

```java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("your_table")
public class YourEntity extends BaseEntity {
    // 字段定义
    // tenantId, createBy, createTime等已在BaseEntity中定义
}
```

### 5.2 前端开发

#### 添加新页面

1. 在 `src/views` 下创建页面组件
2. 在 `src/router/index.ts` 添加路由
3. 在布局菜单中添加导航

#### API调用示例

```typescript
import { request } from '@/utils/request'

export const getDocumentList = (params: any) => {
  return request({
    url: '/api/document/list',
    method: 'get',
    params
  })
}
```

## 六、常见问题

### Q1: 数据库连接失败

**检查项**:
1. MySQL服务是否启动
2. 用户名密码是否正确
3. 端口是否被占用
4. 防火墙是否允许连接

### Q2: 前端无法访问后端API

**解决方案**:
1. 检查后端服务是否启动
2. 检查跨域配置
3. 查看浏览器控制台错误信息
4. 验证 `vite.config.ts` 中的代理配置

### Q3: Maven依赖下载失败

**解决方案**:
```xml
<!-- 在 ~/.m2/settings.xml 添加阿里云镜像 -->
<mirror>
  <id>aliyun</id>
  <mirrorOf>central</mirrorOf>
  <url>https://maven.aliyun.com/repository/public</url>
</mirror>
```

### Q4: npm install 失败

**解决方案**:
```bash
# 使用淘宝镜像
npm config set registry https://registry.npmmirror.com

# 或使用yarn
yarn install
```

## 七、下一步

1. **阅读架构文档**: `docs/ARCHITECTURE.md`
2. **查看API文档**: `docs/API.md`
3. **了解数据库设计**: `docs/DATABASE.md`
4. **学习开发规范**: `docs/CODING_STANDARDS.md`

## 八、技术支持

- **文档**: 查看 `docs/` 目录下的详细文档
- **Issue**: 在项目仓库提交问题
- **邮件**: tech-support@example.com

---

祝您开发愉快！
