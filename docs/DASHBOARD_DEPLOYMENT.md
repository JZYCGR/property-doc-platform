# 数据看板功能部署指南

## 🎯 部署目标

将完整的数据看板功能部署到生产环境，确保系统稳定运行。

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

### 步骤1: 准备数据库

```bash
# 连接MySQL
mysql -uroot -p

# 执行数据库脚本
source /path/to/backend/sql/01_init_database.sql
source /path/to/backend/sql/02_template_document.sql
source /path/to/backend/sql/03_workflow_ai.sql

# 验证表是否创建成功
USE property_doc_platform;
SHOW TABLES;
```

### 步骤2: 配置Redis

```bash
# 启动Redis
systemctl start redis
systemctl enable redis

# 测试Redis连接
redis-cli ping
# 应返回: PONG
```

### 步骤3: 编译后端项目

```bash
# 进入项目目录
cd /path/to/property-doc-platform/backend

# 编译公共模块
cd common
mvn clean install -DskipTests

# 编译用户服务
cd ../services/user-service
mvn clean package -DskipTests

# 查看生成的jar包
ls -lh target/*.jar
```

### 步骤4: 配置后端环境变量

创建生产环境配置文件:

```bash
# 创建application-prod.yml
cat > /path/to/user-service/src/main/resources/application-prod.yml << 'EOF'
server:
  port: 8081

spring:
  application:
    name: user-service

  datasource:
    url: jdbc:mysql://localhost:3306/property_doc_platform?useUnicode=true&characterEncoding=utf8&useSSL=true
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:your_password}

  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:}

# 日志配置
logging:
  level:
    root: INFO
    com.property.doc: INFO
  file:
    path: /var/log/property-doc
    name: user-service.log
EOF
```

### 步骤5: 启动后端服务

**方式1: 直接运行jar包**

```bash
# 创建启动脚本
cat > /opt/property-doc/start-user-service.sh << 'EOF'
#!/bin/bash

APP_NAME=user-service
JAR_FILE=/opt/property-doc/user-service.jar
LOG_FILE=/var/log/property-doc/user-service.log
PID_FILE=/var/run/property-doc/user-service.pid

# 设置环境变量
export SPRING_PROFILES_ACTIVE=prod
export DB_PASSWORD=your_secure_password
export REDIS_PASSWORD=your_redis_password

# 启动服务
nohup java -jar \
  -Xms512m \
  -Xmx2g \
  -XX:+UseG1GC \
  -Dfile.encoding=UTF-8 \
  $JAR_FILE \
  > $LOG_FILE 2>&1 &

echo $! > $PID_FILE
echo "$APP_NAME started, PID: $(cat $PID_FILE)"
EOF

chmod +x /opt/property-doc/start-user-service.sh

# 启动服务
/opt/property-doc/start-user-service.sh
```

**方式2: 使用systemd服务**

```bash
# 创建systemd服务文件
sudo tee /etc/systemd/system/property-doc-user.service << 'EOF'
[Unit]
Description=Property Doc User Service
After=network.target mysql.service redis.service

[Service]
Type=simple
User=property-doc
WorkingDirectory=/opt/property-doc
ExecStart=/usr/bin/java -jar \
  -Xms512m \
  -Xmx2g \
  -XX:+UseG1GC \
  -Dspring.profiles.active=prod \
  /opt/property-doc/user-service.jar

Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal

Environment="DB_PASSWORD=your_secure_password"
Environment="REDIS_PASSWORD=your_redis_password"

[Install]
WantedBy=multi-user.target
EOF

# 重新加载systemd
sudo systemctl daemon-reload

# 启动服务
sudo systemctl start property-doc-user

# 设置开机自启
sudo systemctl enable property-doc-user

# 查看状态
sudo systemctl status property-doc-user
```

### 步骤6: 编译前端项目

```bash
# 进入前端目录
cd /path/to/property-doc-platform/frontend

# 安装依赖
npm install

# 配置生产环境变量
cat > .env.production << 'EOF'
# API基础URL
VITE_API_BASE_URL=https://api.yourdomain.com

# 应用标题
VITE_APP_TITLE=物业文档平台
EOF

# 构建生产版本
npm run build

# 查看构建产物
ls -lh dist/
```

### 步骤7: 配置Nginx

```bash
# 创建Nginx配置
sudo tee /etc/nginx/sites-available/property-doc << 'EOF'
# 后端API
upstream property-doc-api {
    server localhost:8081 weight=1 max_fails=3 fail_timeout=30s;
    keepalive 32;
}

server {
    listen 80;
    server_name yourdomain.com www.yourdomain.com;

    # 强制HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name yourdomain.com www.yourdomain.com;

    # SSL证书配置
    ssl_certificate /etc/nginx/ssl/yourdomain.com.crt;
    ssl_certificate_key /etc/nginx/ssl/yourdomain.com.key;
    ssl_session_timeout 5m;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES128-GCM-SHA256:HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;

    # 安全响应头
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Strict-Transport-Security "max-age=31536000" always;

    # 前端静态文件
    location / {
        root /opt/property-doc/frontend/dist;
        try_files $uri $uri/ /index.html;
        expires 7d;
        add_header Cache-Control "public, max-age=604800";
    }

    # 后端API代理
    location /api/ {
        proxy_pass http://property-doc-api;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # 超时设置
        proxy_connect_timeout 10s;
        proxy_send_timeout 30s;
        proxy_read_timeout 30s;

        # 缓冲设置
        proxy_buffering on;
        proxy_buffer_size 4k;
        proxy_buffers 8 4k;
    }

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        root /opt/property-doc/frontend/dist;
        expires 30d;
        add_header Cache-Control "public, immutable";
    }

    # 日志配置
    access_log /var/log/nginx/property-doc-access.log;
    error_log /var/log/nginx/property-doc-error.log;
}
EOF

# 启用配置
sudo ln -s /etc/nginx/sites-available/property-doc /etc/nginx/sites-enabled/

# 测试配置
sudo nginx -t

# 重新加载Nginx
sudo systemctl reload nginx
```

### 步骤8: 部署前端文件

```bash
# 复制构建产物到Nginx目录
sudo mkdir -p /opt/property-doc/frontend
sudo cp -r /path/to/frontend/dist/* /opt/property-doc/frontend/dist/

# 设置权限
sudo chown -R www-data:www-data /opt/property-doc/frontend
sudo chmod -R 755 /opt/property-doc/frontend
```

## ✅ 部署验证

### 1. 健康检查

```bash
# 检查后端服务
curl -f http://localhost:8081/actuator/health || echo "Backend health check failed"

# 检查API响应
curl -f http://localhost:8081/api/v1/dashboard || echo "API check failed"

# 检查前端访问
curl -f https://yourdomain.com || echo "Frontend check failed"
```

### 2. 日志检查

```bash
# 查看后端日志
tail -f /var/log/property-doc/user-service.log

# 查看Nginx访问日志
tail -f /var/log/nginx/property-doc-access.log

# 查看Nginx错误日志
tail -f /var/log/nginx/property-doc-error.log
```

### 3. 功能测试

1. 访问 https://yourdomain.com
2. 登录系统
3. 查看数据看板
4. 验证所有图表正常显示
5. 测试数据刷新功能

## 📊 监控配置

### 1. 系统监控

使用 `htop` 或 `glances` 监控系统资源:

```bash
# 安装htop
sudo apt install htop

# 实时监控
htop
```

### 2. 应用监控

```bash
# 创建监控脚本
cat > /opt/property-doc/monitor.sh << 'EOF'
#!/bin/bash

# 检查Java进程
if ! pgrep -f "user-service.jar" > /dev/null; then
    echo "[$(date)] User service is down! Restarting..." | tee -a /var/log/property-doc/monitor.log
    systemctl restart property-doc-user
fi

# 检查内存使用
MEMORY_USAGE=$(free | grep Mem | awk '{print ($3/$2) * 100.0}')
if (( $(echo "$MEMORY_USAGE > 90" | bc -l) )); then
    echo "[$(date)] High memory usage: ${MEMORY_USAGE}%" | tee -a /var/log/property-doc/monitor.log
fi

# 检查磁盘使用
DISK_USAGE=$(df -h / | tail -1 | awk '{print $5}' | sed 's/%//')
if [ $DISK_USAGE -gt 85 ]; then
    echo "[$(date)] High disk usage: ${DISK_USAGE}%" | tee -a /var/log/property-doc/monitor.log
fi
EOF

chmod +x /opt/property-doc/monitor.sh

# 添加到crontab (每5分钟检查一次)
(crontab -l 2>/dev/null; echo "*/5 * * * * /opt/property-doc/monitor.sh") | crontab -
```

### 3. 日志轮转

```bash
# 配置logrotate
sudo tee /etc/logrotate.d/property-doc << 'EOF'
/var/log/property-doc/*.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
    create 644 property-doc property-doc
    postrotate
        systemctl reload property-doc-user > /dev/null 2>&1 || true
    endscript
}
EOF
```

## 🔒 安全加固

### 1. 防火墙配置

```bash
# 启用ufw
sudo ufw enable

# 允许SSH
sudo ufw allow 22/tcp

# 允许HTTP和HTTPS
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# 拒绝直接访问后端端口
sudo ufw deny 8081/tcp

# 查看状态
sudo ufw status
```

### 2. 定期备份

```bash
# 创建备份脚本
cat > /opt/property-doc/backup.sh << 'EOF'
#!/bin/bash

BACKUP_DIR=/backup/property-doc
DATE=$(date +%Y%m%d_%H%M%S)

# 创建备份目录
mkdir -p $BACKUP_DIR

# 备份数据库
mysqldump -u root -p'your_password' property_doc_platform \
  | gzip > $BACKUP_DIR/db_backup_$DATE.sql.gz

# 备份应用配置
tar -czf $BACKUP_DIR/config_backup_$DATE.tar.gz \
  /opt/property-doc/*.yml \
  /etc/nginx/sites-available/property-doc

# 删除30天前的备份
find $BACKUP_DIR -name "*.gz" -mtime +30 -delete

echo "[$(date)] Backup completed: $DATE" >> /var/log/property-doc/backup.log
EOF

chmod +x /opt/property-doc/backup.sh

# 每天凌晨2点执行备份
(crontab -l 2>/dev/null; echo "0 2 * * * /opt/property-doc/backup.sh") | crontab -
```

## 🚨 故障排查

### 常见问题

1. **后端无法启动**
```bash
# 检查端口占用
sudo lsof -i :8081

# 查看详细日志
journalctl -u property-doc-user -n 100 --no-pager
```

2. **前端白屏**
```bash
# 检查构建产物
ls -lh /opt/property-doc/frontend/dist/

# 检查Nginx配置
sudo nginx -t

# 查看浏览器控制台错误
```

3. **API请求失败**
```bash
# 测试API连接
curl -v http://localhost:8081/api/v1/dashboard

# 检查跨域配置
# 检查防火墙规则
```

## 📞 技术支持

遇到问题请联系:
- 技术支持邮箱: tech-support@example.com
- 文档: https://docs.yourdomain.com
- Issue: https://github.com/your-repo/issues

---

部署完成时间: 2024-01-28
部署负责人: DevOps团队
