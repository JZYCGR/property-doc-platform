# 我的工作台功能部署指南

## 🎯 部署目标

将"我的工作台"功能部署到生产环境，与现有的"数据看板"功能集成。

## 📋 部署前准备

### 1. 环境要求

**服务器配置（最低要求）**:
- CPU: 4核
- 内存: 8GB
- 硬盘: 100GB
- 操作系统: Ubuntu 20.04 / CentOS 8

**软件版本**:
- JDK: 17+
- Node.js: 18+
- MySQL: 8.0
- Redis: 7.x
- Nginx: 1.20+

### 2. 依赖检查

```bash
# 检查Java版本
java -version

# 检查Node.js版本
node -v
npm -v

# 检查MySQL
mysql --version

# 检查Redis
redis-cli --version
```

## 🔧 部署步骤

### 步骤1: 更新后端代码

```bash
# 进入后端项目目录
cd /path/to/property-doc-platform/backend

# 拉取最新代码
git pull origin main

# 编译公共模块
cd common
mvn clean install -DskipTests

# 编译用户服务
cd ../services/user-service
mvn clean package -DskipTests

# 查看生成的jar包
ls -lh target/*.jar
```

### 步骤2: 验证新增文件

确保以下文件已添加:

**后端文件**:
```
backend/services/user-service/src/main/java/com/property/doc/user/
├── vo/
│   └── WorkbenchVO.java
├── dto/
│   └── WorkbenchConfigDTO.java
├── service/
│   └── WorkbenchService.java
├── service/impl/
│   └── WorkbenchServiceImpl.java
└── controller/
    └── WorkbenchController.java
```

**前端文件**:
```
frontend/src/
├── api/
│   └── workbench.ts
└── views/
    └── workbench/
        └── index.vue
```

### 步骤3: 配置路由（前端）

编辑前端路由配置文件 `frontend/src/router/index.ts`:

```typescript
{
  path: '/workbench',
  name: 'Workbench',
  component: () => import('@/views/workbench/index.vue'),
  meta: {
    title: '我的工作台',
    requiresAuth: true,
    icon: 'House'
  }
}
```

### 步骤4: 更新默认首页

如果要将工作台设置为登录后的默认首页，修改 `frontend/src/router/index.ts`:

```typescript
// 登录成功后跳转到工作台
router.push('/workbench')
```

### 步骤5: 重启后端服务

**方式1: systemd服务**

```bash
# 停止服务
sudo systemctl stop property-doc-user

# 替换jar包
sudo cp /path/to/user-service/target/user-service.jar /opt/property-doc/

# 启动服务
sudo systemctl start property-doc-user

# 查看状态
sudo systemctl status property-doc-user

# 查看日志
sudo journalctl -u property-doc-user -f
```

**方式2: 手动重启**

```bash
# 查找并停止旧进程
ps aux | grep user-service
kill -9 <PID>

# 启动新进程
cd /opt/property-doc
nohup java -jar \
  -Xms512m \
  -Xmx2g \
  -XX:+UseG1GC \
  -Dspring.profiles.active=prod \
  user-service.jar \
  > logs/user-service.log 2>&1 &

# 查看日志
tail -f logs/user-service.log
```

### 步骤6: 构建并部署前端

```bash
# 进入前端目录
cd /path/to/property-doc-platform/frontend

# 安装依赖（如有新增）
npm install

# 构建生产版本
npm run build

# 备份旧版本
sudo mv /opt/property-doc/frontend/dist /opt/property-doc/frontend/dist.backup_$(date +%Y%m%d)

# 部署新版本
sudo cp -r dist/* /opt/property-doc/frontend/dist/

# 设置权限
sudo chown -R www-data:www-data /opt/property-doc/frontend
sudo chmod -R 755 /opt/property-doc/frontend

# 重新加载Nginx
sudo nginx -t
sudo systemctl reload nginx
```

### 步骤7: 验证部署

#### 1. 健康检查

```bash
# 检查后端服务
curl -f http://localhost:8081/actuator/health || echo "Backend health check failed"

# 检查工作台API
curl -f http://localhost:8081/api/v1/workbench \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "X-Tenant-Id: GROUP_HQ" || echo "Workbench API check failed"

# 检查前端访问
curl -f https://yourdomain.com/workbench || echo "Frontend check failed"
```

#### 2. Swagger API文档

访问: http://localhost:8081/swagger-ui.html

验证是否包含以下新增接口:
- GET `/api/v1/workbench` - 获取我的工作台
- GET `/api/v1/workbench/todo-tasks` - 获取待办任务
- GET `/api/v1/workbench/recent-documents` - 获取近期文档
- GET `/api/v1/workbench/my-projects` - 获取我的项目
- GET `/api/v1/workbench/favorite-templates` - 获取收藏模板
- GET `/api/v1/workbench/system-notifications` - 获取系统通知
- GET `/api/v1/workbench/quick-actions` - 获取快捷操作
- GET `/api/v1/workbench/work-statistics` - 获取工作统计
- POST `/api/v1/workbench/config` - 保存工作台配置
- GET `/api/v1/workbench/config` - 获取工作台配置
- PUT `/api/v1/workbench/notifications/{id}/read` - 标记通知已读
- POST `/api/v1/workbench/templates/{id}/favorite` - 添加模板收藏
- DELETE `/api/v1/workbench/templates/{id}/favorite` - 移除模板收藏

#### 3. 日志检查

```bash
# 查看后端日志
tail -f /var/log/property-doc/user-service.log | grep -i "workbench"

# 查看Nginx访问日志
tail -f /var/log/nginx/property-doc-access.log | grep -i "workbench"

# 查看Nginx错误日志
tail -f /var/log/nginx/property-doc-error.log
```

#### 4. Redis缓存验证

```bash
# 连接Redis
redis-cli

# 查看工作台缓存
KEYS workbench:*

# 查看某个缓存内容
GET workbench:GROUP_HQ:USER001

# 查看缓存TTL
TTL workbench:GROUP_HQ:USER001
```

### 步骤8: 功能测试

1. **登录测试**
   - 访问 https://yourdomain.com
   - 使用测试账号登录
   - 验证自动跳转到工作台

2. **工作台加载测试**
   - 验证页面正常加载（< 2秒）
   - 检查用户信息显示正确
   - 验证问候语（早上好/下午好/晚上好）
   - 确认所有模块正常显示

3. **待办任务测试**
   - 查看待办任务列表
   - 验证优先级标识
   - 点击任务跳转到详情页
   - 检查逾期任务标记

4. **近期文档测试**
   - 查看文档表格
   - 验证状态标签颜色
   - 检查协作标识
   - 点击"查看全部"跳转

5. **我的项目测试**
   - 查看项目列表
   - 验证进度条显示
   - 检查延期项目标记
   - 查看里程碑信息

6. **系统通知测试**
   - 查看未读通知数量
   - 点击通知标记为已读
   - 验证未读数量减少
   - 测试通知跳转链接

7. **快捷操作测试**
   - 点击各个快捷按钮
   - 验证跳转功能
   - 检查Hover效果

8. **工作统计测试**
   - 查看统计数据
   - 验证图表渲染
   - 测试Tooltip显示

9. **刷新功能测试**
   - 点击刷新按钮
   - 验证数据重新加载
   - 检查加载状态显示

10. **响应式测试**
    - 缩小浏览器窗口
    - 验证布局自适应
    - 测试移动端访问

## 📊 性能监控

### 1. 应用监控脚本

```bash
# 创建工作台监控脚本
cat > /opt/property-doc/monitor-workbench.sh << 'EOF'
#!/bin/bash

LOG_FILE=/var/log/property-doc/workbench-monitor.log

# 检查工作台API响应
RESPONSE_TIME=$(curl -o /dev/null -s -w '%{time_total}' \
  -H "Authorization: Bearer MONITOR_TOKEN" \
  -H "X-Tenant-Id: GROUP_HQ" \
  http://localhost:8081/api/v1/workbench)

# 响应时间超过1秒告警
if (( $(echo "$RESPONSE_TIME > 1.0" | bc -l) )); then
    echo "[$(date)] WARNING: Workbench API response time: ${RESPONSE_TIME}s" | tee -a $LOG_FILE
fi

# 检查Redis缓存命中率
CACHE_HITS=$(redis-cli --raw INFO stats | grep keyspace_hits | cut -d: -f2)
CACHE_MISSES=$(redis-cli --raw INFO stats | grep keyspace_misses | cut -d: -f2)

if [ "$CACHE_HITS" -gt 0 ]; then
    HIT_RATE=$(echo "scale=2; $CACHE_HITS / ($CACHE_HITS + $CACHE_MISSES) * 100" | bc)
    if (( $(echo "$HIT_RATE < 80" | bc -l) )); then
        echo "[$(date)] WARNING: Cache hit rate low: ${HIT_RATE}%" | tee -a $LOG_FILE
    fi
fi
EOF

chmod +x /opt/property-doc/monitor-workbench.sh

# 添加到crontab (每10分钟检查一次)
(crontab -l 2>/dev/null; echo "*/10 * * * * /opt/property-doc/monitor-workbench.sh") | crontab -
```

### 2. 日志分析

```bash
# 创建日志分析脚本
cat > /opt/property-doc/analyze-workbench-logs.sh << 'EOF'
#!/bin/bash

LOG_FILE=/var/log/property-doc/user-service.log
REPORT_FILE=/var/log/property-doc/workbench-report_$(date +%Y%m%d).txt

echo "===== 工作台API调用统计 =====" > $REPORT_FILE
echo "日期: $(date)" >> $REPORT_FILE
echo "" >> $REPORT_FILE

# 统计API调用次数
echo "API调用次数:" >> $REPORT_FILE
grep "获取工作台数据" $LOG_FILE | wc -l | xargs echo "- 完整工作台:" >> $REPORT_FILE
grep "获取待办任务" $LOG_FILE | wc -l | xargs echo "- 待办任务:" >> $REPORT_FILE
grep "获取近期文档" $LOG_FILE | wc -l | xargs echo "- 近期文档:" >> $REPORT_FILE

# 统计错误
echo "" >> $REPORT_FILE
echo "错误统计:" >> $REPORT_FILE
grep -i "workbench" $LOG_FILE | grep -i "error" | wc -l | xargs echo "- 错误次数:" >> $REPORT_FILE

# 统计平均响应时间（需要在日志中记录）
echo "" >> $REPORT_FILE
echo "===== 报告完成 =====" >> $REPORT_FILE

cat $REPORT_FILE
EOF

chmod +x /opt/property-doc/analyze-workbench-logs.sh

# 每天晚上23:00生成报告
(crontab -l 2>/dev/null; echo "0 23 * * * /opt/property-doc/analyze-workbench-logs.sh") | crontab -
```

## 🔒 安全加固

### 1. API访问控制

确保Nginx配置正确限制API访问:

```nginx
# 只允许登录用户访问工作台API
location /api/v1/workbench {
    # 验证JWT Token
    if ($http_authorization = "") {
        return 401;
    }

    proxy_pass http://property-doc-api;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
}
```

### 2. 缓存数据保护

```bash
# 配置Redis密码保护
sudo vim /etc/redis/redis.conf

# 添加或修改
requirepass YOUR_STRONG_PASSWORD

# 重启Redis
sudo systemctl restart redis

# 更新应用配置
# 在application-prod.yml中添加Redis密码
```

### 3. 数据备份

```bash
# 创建工作台配置备份脚本
cat > /opt/property-doc/backup-workbench.sh << 'EOF'
#!/bin/bash

BACKUP_DIR=/backup/property-doc/workbench
DATE=$(date +%Y%m%d_%H%M%S)

mkdir -p $BACKUP_DIR

# 备份工作台相关配置（如果有数据库表）
# mysqldump -u root -p'password' property_doc_platform \
#   workbench_config workbench_user_settings \
#   | gzip > $BACKUP_DIR/workbench_db_$DATE.sql.gz

# 备份Redis工作台缓存
redis-cli --rdb $BACKUP_DIR/workbench_cache_$DATE.rdb

# 删除7天前的备份
find $BACKUP_DIR -name "*.gz" -mtime +7 -delete
find $BACKUP_DIR -name "*.rdb" -mtime +7 -delete

echo "[$(date)] Workbench backup completed" >> /var/log/property-doc/backup.log
EOF

chmod +x /opt/property-doc/backup-workbench.sh

# 每天凌晨3点执行备份
(crontab -l 2>/dev/null; echo "0 3 * * * /opt/property-doc/backup-workbench.sh") | crontab -
```

## 🚨 故障排查

### 常见问题

#### 1. 工作台页面白屏

**症状**: 访问 `/workbench` 显示白屏

**排查步骤**:
```bash
# 检查前端构建产物
ls -lh /opt/property-doc/frontend/dist/

# 检查Nginx配置
sudo nginx -t

# 查看浏览器控制台错误
# F12 -> Console

# 检查路由配置
cat frontend/src/router/index.ts | grep workbench
```

#### 2. API返回401未授权

**症状**: 工作台API请求返回401

**排查步骤**:
```bash
# 检查Token是否有效
echo $TOKEN

# 测试API
curl -v http://localhost:8081/api/v1/workbench \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-Tenant-Id: GROUP_HQ"

# 检查后端日志
tail -f /var/log/property-doc/user-service.log | grep "401"
```

#### 3. 数据显示为空

**症状**: 工作台加载成功但所有模块显示空数据

**排查步骤**:
```bash
# 检查服务是否正常
curl http://localhost:8081/api/v1/workbench \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-Tenant-Id: GROUP_HQ"

# 检查租户ID是否正确
# 前端localStorage中的tenantId应与请求头一致

# 查看后端日志
tail -f /var/log/property-doc/user-service.log | grep "workbench"
```

#### 4. 缓存未生效

**症状**: 每次请求都查询数据库，响应慢

**排查步骤**:
```bash
# 检查Redis连接
redis-cli ping

# 查看缓存Key
redis-cli KEYS "workbench:*"

# 检查缓存配置
grep -A 5 "spring.data.redis" backend/services/user-service/src/main/resources/application.yml

# 查看缓存注解
grep "@Cacheable" backend/services/user-service/src/main/java/com/property/doc/user/service/impl/WorkbenchServiceImpl.java
```

#### 5. 图表不显示

**症状**: 工作统计图表区域空白

**排查步骤**:
```bash
# 检查ECharts是否正确安装
npm list echarts

# 查看浏览器控制台错误
# F12 -> Console -> 查找echarts相关错误

# 检查图表渲染代码
# frontend/src/views/workbench/index.vue -> renderStatisticsChart方法

# 验证数据是否正确
console.log(workStatistics.value.weeklyTrend)
```

## 📈 性能优化建议

### 1. 缓存优化

```java
// 可以根据访问频率调整缓存时间
@Cacheable(value = "workbench", key = "#root.target.getCacheKey()",
           cacheManager = "cacheManager",
           unless = "#result == null")
public WorkbenchVO getWorkbench() {
    // ...
}
```

### 2. 数据库查询优化

如果未来接入真实数据库，建议:
- 为常用查询字段添加索引
- 使用分页查询限制返回数据量
- 使用批量查询减少数据库连接

### 3. 前端性能优化

```javascript
// 使用懒加载
const WorkbenchPage = () => import('@/views/workbench/index.vue')

// 图表按需加载
import * as echarts from 'echarts/core'
import { BarChart, LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([BarChart, LineChart, GridComponent, TooltipComponent, CanvasRenderer])
```

## 🎯 验收标准

### 功能验收
- ✅ 所有13个API接口正常响应
- ✅ 工作台页面正常加载
- ✅ 所有模块数据正确显示
- ✅ 用户交互功能正常（点击、跳转）
- ✅ 刷新功能正常工作
- ✅ 响应式布局适配各种屏幕

### 性能验收
- ✅ 首次加载时间 < 2秒
- ✅ API响应时间 < 300ms
- ✅ 图表渲染时间 < 500ms
- ✅ 缓存命中率 > 90%
- ✅ 内存占用 < 150MB

### 稳定性验收
- ✅ 连续运行24小时无异常
- ✅ 100次刷新无错误
- ✅ 并发10用户无性能问题
- ✅ 日志无ERROR级别错误

## 📞 技术支持

遇到问题请联系:
- 技术支持邮箱: tech-support@example.com
- 文档: https://docs.yourdomain.com
- Issue: https://github.com/your-repo/issues

---

部署完成时间: 2024-01-28
部署负责人: DevOps团队
版本: v1.1.0
