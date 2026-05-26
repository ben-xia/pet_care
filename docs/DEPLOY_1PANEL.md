# 1Panel + OpenResty 上线操作文档

本文按你的服务器现状编写：VPS 已安装 1Panel，1Panel 内已有 OpenResty `1.27.1.2-5-1-focal`、MySQL `5.7.44`、Redis `6.2.22`，域名为 `shuibutougroup.top`。

图片中的二级域名当前在本地无法读取，且你说明已被占用，所以本项目统一使用下面这组新域名：

| 用途 | 域名 |
| --- | --- |
| 官网 | `pc-home.shuibutougroup.top` |
| 管理后台 | `pc-admin.shuibutougroup.top` |
| 管理后台 API | `pc-admin-api.shuibutougroup.top` |
| 小程序 API | `pc-mp-api.shuibutougroup.top` |

后端端口统一为 `49283`。这个端口只监听服务器本机，由 OpenResty 代理，不需要也不应该在云厂商安全组中放行。

## 0. 最终部署结构

| 模块 | 部署方式 | 地址 |
| --- | --- | --- |
| 后端 Java 服务 | systemd 常驻进程 | `127.0.0.1:49283` |
| 官网静态文件 | 1Panel/OpenResty 静态站点 | `https://pc-home.shuibutougroup.top` |
| 管理后台静态文件 | 1Panel/OpenResty 静态站点 | `https://pc-admin.shuibutougroup.top` |
| 管理 API | OpenResty 反向代理 | `https://pc-admin-api.shuibutougroup.top` -> `127.0.0.1:49283` |
| 小程序 API | OpenResty 反向代理 | `https://pc-mp-api.shuibutougroup.top` -> `127.0.0.1:49283` |
| MySQL | 1Panel 已安装 MySQL 5.7 | `127.0.0.1:3306` |
| Redis | 当前代码暂未使用 | 保留即可 |

公网只需要放行 `80` 和 `443`。SSH 的 `22` 建议只允许你的固定 IP 访问。

## 1. DNS 解析

在域名服务商控制台添加以下 A 记录，记录值全部填写 VPS 公网 IP：

| 主机记录 | 类型 | 值 |
| --- | --- | --- |
| `pc-home` | A | VPS 公网 IP |
| `pc-admin` | A | VPS 公网 IP |
| `pc-admin-api` | A | VPS 公网 IP |
| `pc-mp-api` | A | VPS 公网 IP |

解析生效后，在本地检查：

```powershell
nslookup pc-home.shuibutougroup.top
nslookup pc-admin.shuibutougroup.top
nslookup pc-admin-api.shuibutougroup.top
nslookup pc-mp-api.shuibutougroup.top
```

返回的 IP 应该是你的 VPS 公网 IP。DNS 可能需要几分钟到数小时生效。

## 2. 服务器基础准备

SSH 登录服务器：

```bash
ssh root@你的服务器IP
```

确认 Java：

```bash
java -version
```

后端是 Java 8 项目，推荐 Java 8。如果服务器没有 Java，可安装：

```bash
apt update
apt install -y openjdk-8-jre unzip curl
```

如果系统源没有 OpenJDK 8，可以用 1Panel 应用商店或手动安装 Temurin 8。Java 11 通常也可运行 Spring Boot 2.7 项目，但优先使用 Java 8。

创建目录：

```bash
mkdir -p /opt/pet-care/backend
mkdir -p /opt/pet-care/certs
mkdir -p /www/wwwroot/pet-care/admin-web
mkdir -p /www/wwwroot/pet-care/front
```

## 3. 1Panel MySQL 建库

在 1Panel 页面进入：`数据库` -> `MySQL` -> `数据库` -> `创建数据库`。

推荐配置：

| 项 | 值 |
| --- | --- |
| 数据库名 | `pet_care` |
| 字符集 | `utf8mb4` |
| 排序规则 | `utf8mb4_unicode_ci` |
| 用户名 | `petcare` |
| 密码 | 使用强密码，不要使用示例密码 |
| 访问权限 | 本地服务器/`127.0.0.1` |

如果用命令行创建：

```sql
CREATE DATABASE pet_care DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'petcare'@'127.0.0.1' IDENTIFIED BY '替换成强密码';
GRANT ALL PRIVILEGES ON pet_care.* TO 'petcare'@'127.0.0.1';
FLUSH PRIVILEGES;
```

首次启动后，Flyway 会自动执行 `backend/src/main/resources/db/migration/V1__init.sql` 初始化表结构和基础数据。

## 4. 本地配置检查

生产域名和端口已经写入这些文件：

| 文件 | 作用 |
| --- | --- |
| `.env.example` | Docker/本地环境变量模板 |
| `deploy/env.production.example` | 服务器后端环境变量模板 |
| `admin-web/.env.production` | 管理后台生产 API 地址 |
| `miniprogram/app.js` | 小程序 API 地址 |
| `deploy/openresty-*.conf` | OpenResty 站点配置样例 |

关键值如下：

```env
SERVER_PORT=49283
CORS_ALLOWED_ORIGINS=https://pc-admin.shuibutougroup.top,https://pc-home.shuibutougroup.top
WECHAT_PAY_NOTIFY_URL=https://pc-mp-api.shuibutougroup.top/api/pay/wechat/notify
WECHAT_PAY_REFUND_NOTIFY_URL=https://pc-mp-api.shuibutougroup.top/api/pay/wechat/refund-notify
```

管理后台生产接口：

```env
VITE_API_BASE_URL=https://pc-admin-api.shuibutougroup.top
```

小程序接口：

```js
apiBaseUrl: "https://pc-mp-api.shuibutougroup.top"
```

## 5. 本地打包

在 Windows 本地项目目录执行：

```powershell
cd D:\project\Codex\pet_care
```

后端打包：

```powershell
cd backend
mvn -DskipTests package
cd ..
```

生成文件：

```text
backend\target\pet-care-backend-1.0.0.jar
```

管理后台打包：

```powershell
cd admin-web
npm install
npm run build
cd ..
```

生成目录：

```text
admin-web\dist
```

整理发布包：

```powershell
New-Item -ItemType Directory -Force release\pet-care\backend | Out-Null
New-Item -ItemType Directory -Force release\pet-care\admin-web | Out-Null
New-Item -ItemType Directory -Force release\pet-care\front | Out-Null
Copy-Item backend\target\pet-care-backend-1.0.0.jar release\pet-care\backend\pet-care-backend.jar -Force
Copy-Item deploy\env.production.example release\pet-care\backend\.env -Force
Copy-Item admin-web\dist\* release\pet-care\admin-web -Recurse -Force
Copy-Item index.html release\pet-care\front\index.html -Force
Compress-Archive -Path release\pet-care\* -DestinationPath release\pet-care.zip -Force
```

上传到服务器：

```powershell
scp release\pet-care.zip root@你的服务器IP:/opt/pet-care.zip
```

## 6. 服务器解压与文件放置

服务器执行：

```bash
cd /opt
rm -rf /opt/pet-care-upload
unzip -o /opt/pet-care.zip -d /opt/pet-care-upload
cp /opt/pet-care-upload/backend/pet-care-backend.jar /opt/pet-care/backend/pet-care-backend.jar
cp /opt/pet-care-upload/backend/.env /opt/pet-care/backend/.env
cp -r /opt/pet-care-upload/admin-web/* /www/wwwroot/pet-care/admin-web/
cp -r /opt/pet-care-upload/front/* /www/wwwroot/pet-care/front/
```

编辑后端环境变量：

```bash
nano /opt/pet-care/backend/.env
```

至少修改这些值：

```env
SERVER_PORT=49283
DB_HOST=127.0.0.1
DB_PORT=3306
DB_NAME=pet_care
DB_USERNAME=petcare
DB_PASSWORD=你的1Panel数据库密码
JWT_SECRET=至少32位随机字符串
INITIAL_ADMIN_USERNAME=admin
INITIAL_ADMIN_PASSWORD=上线前改成强密码
CORS_ALLOWED_ORIGINS=https://pc-admin.shuibutougroup.top,https://pc-home.shuibutougroup.top
WECHAT_APP_ID=你的微信小程序AppID
WECHAT_APP_SECRET=你的微信小程序AppSecret
WECHAT_PAY_ENABLED=false
WECHAT_PAY_NOTIFY_URL=https://pc-mp-api.shuibutougroup.top/api/pay/wechat/notify
WECHAT_PAY_REFUND_NOTIFY_URL=https://pc-mp-api.shuibutougroup.top/api/pay/wechat/refund-notify
```

生成 JWT 密钥：

```bash
openssl rand -hex 32
```

如果暂时不接微信支付，保持：

```env
WECHAT_PAY_ENABLED=false
```

如果后续接微信支付，再补齐：

```env
WECHAT_PAY_MCH_ID=
WECHAT_PAY_API_V3_KEY=
WECHAT_PAY_PRIVATE_KEY_PATH=/opt/pet-care/certs/apiclient_key.pem
WECHAT_PAY_MERCHANT_SERIAL_NO=
WECHAT_PAY_PUBLIC_KEY_PATH=
```

## 7. systemd 后端服务

项目已提供 `deploy/pet-care-backend.service`，内容如下：

```ini
[Unit]
Description=Pet Care Backend
After=network.target mysql.service

[Service]
Type=simple
WorkingDirectory=/opt/pet-care/backend
EnvironmentFile=/opt/pet-care/backend/.env
ExecStart=/usr/bin/java -jar /opt/pet-care/backend/pet-care-backend.jar
Restart=always
RestartSec=5
User=root

[Install]
WantedBy=multi-user.target
```

服务器创建服务文件：

```bash
nano /etc/systemd/system/pet-care-backend.service
```

粘贴上面的内容后启动：

```bash
systemctl daemon-reload
systemctl enable pet-care-backend
systemctl restart pet-care-backend
systemctl status pet-care-backend --no-pager
```

查看日志：

```bash
journalctl -u pet-care-backend -n 100 --no-pager
journalctl -u pet-care-backend -f
```

本机健康检查：

```bash
curl http://127.0.0.1:49283/actuator/health
```

正常返回：

```json
{"status":"UP"}
```

## 8. 1Panel OpenResty 站点

进入 1Panel：`网站` -> `创建网站`。

### 8.1 官网静态站点

配置：

| 项 | 值 |
| --- | --- |
| 主域名 | `pc-home.shuibutougroup.top` |
| 类型 | 静态网站 |
| 运行目录 | `/www/wwwroot/pet-care/front` |

OpenResty 配置参考 `deploy/openresty-front.conf`：

```nginx
server {
    listen 80;
    server_name pc-home.shuibutougroup.top;
    root /www/wwwroot/pet-care/front;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

### 8.2 管理后台静态站点

配置：

| 项 | 值 |
| --- | --- |
| 主域名 | `pc-admin.shuibutougroup.top` |
| 类型 | 静态网站 |
| 运行目录 | `/www/wwwroot/pet-care/admin-web` |

OpenResty 配置参考 `deploy/openresty-admin.conf`：

```nginx
server {
    listen 80;
    server_name pc-admin.shuibutougroup.top;
    root /www/wwwroot/pet-care/admin-web;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

Vue history 路由必须保留：

```nginx
try_files $uri $uri/ /index.html;
```

否则刷新页面会 404。

### 8.3 管理 API 反向代理

配置：

| 项 | 值 |
| --- | --- |
| 主域名 | `pc-admin-api.shuibutougroup.top` |
| 类型 | 反向代理 |
| 代理地址 | `http://127.0.0.1:49283` |

高级配置：

```nginx
server {
    listen 80;
    server_name pc-admin-api.shuibutougroup.top;

    location / {
        proxy_pass http://127.0.0.1:49283;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### 8.4 小程序 API 反向代理

配置：

| 项 | 值 |
| --- | --- |
| 主域名 | `pc-mp-api.shuibutougroup.top` |
| 类型 | 反向代理 |
| 代理地址 | `http://127.0.0.1:49283` |

高级配置：

```nginx
server {
    listen 80;
    server_name pc-mp-api.shuibutougroup.top;

    location / {
        proxy_pass http://127.0.0.1:49283;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

## 9. HTTPS 证书

在 1Panel 每个网站详情中为以下域名申请证书：

- `pc-home.shuibutougroup.top`
- `pc-admin.shuibutougroup.top`
- `pc-admin-api.shuibutougroup.top`
- `pc-mp-api.shuibutougroup.top`

推荐设置：

- 开启 HTTPS。
- 开启 HTTP 自动跳转 HTTPS。
- HSTS 等所有功能稳定后再开。

证书申请失败时，优先检查：

- DNS 是否已生效。
- 云厂商安全组是否放行 `80`。
- 服务器防火墙是否放行 `80`。
- 该域名是否已经被其他站点绑定。

## 10. 防火墙和安全组

云厂商安全组只放行：

| 端口 | 用途 |
| --- | --- |
| `22` | SSH，建议限制来源 IP |
| `80` | HTTP/证书申请/跳转 |
| `443` | HTTPS |

不要放行：

| 端口 | 原因 |
| --- | --- |
| `49283` | 后端只给本机 OpenResty 代理 |
| `3306` | MySQL 不应公网开放 |
| `6379` | Redis 不应公网开放 |

如果服务器启用 UFW：

```bash
ufw allow 80/tcp
ufw allow 443/tcp
ufw deny 49283/tcp
ufw deny 3306/tcp
ufw deny 6379/tcp
ufw reload
```

## 11. 微信小程序配置

代码里的小程序接口已改为：

```js
apiBaseUrl: "https://pc-mp-api.shuibutougroup.top"
```

微信公众平台进入：`开发管理` -> `开发设置` -> `服务器域名`。

添加 request 合法域名：

```text
https://pc-mp-api.shuibutougroup.top
```

如果接入微信支付，还需要在商户平台配置通知地址：

```text
https://pc-mp-api.shuibutougroup.top/api/pay/wechat/notify
https://pc-mp-api.shuibutougroup.top/api/pay/wechat/refund-notify
```

然后用微信开发者工具打开 `miniprogram/`，重新上传体验版或正式版。

## 12. 上线检查

服务器本机检查：

```bash
curl http://127.0.0.1:49283/actuator/health
```

公网 API 检查：

```bash
curl https://pc-admin-api.shuibutougroup.top/actuator/health
curl https://pc-mp-api.shuibutougroup.top/actuator/health
```

前端页面检查：

```text
https://pc-home.shuibutougroup.top
https://pc-admin.shuibutougroup.top
```

管理后台首次登录：

| 项 | 值 |
| --- | --- |
| 用户名 | `.env` 中的 `INITIAL_ADMIN_USERNAME` |
| 密码 | `.env` 中的 `INITIAL_ADMIN_PASSWORD` |

登录成功后，建议立刻创建新的管理员账号，并修改或停用初始账号密码。

## 13. 日常更新发布

本地重新打包：

```powershell
cd D:\project\Codex\pet_care
cd backend
mvn -DskipTests package
cd ..\admin-web
npm run build
cd ..
```

上传后端 jar：

```powershell
scp backend\target\pet-care-backend-1.0.0.jar root@你的服务器IP:/opt/pet-care/backend/pet-care-backend.jar
```

服务器重启后端：

```bash
systemctl restart pet-care-backend
journalctl -u pet-care-backend -n 100 --no-pager
curl http://127.0.0.1:49283/actuator/health
```

上传管理端静态文件：

```powershell
scp -r admin-web\dist\* root@你的服务器IP:/www/wwwroot/pet-care/admin-web/
```

上传官网：

```powershell
scp index.html root@你的服务器IP:/www/wwwroot/pet-care/front/index.html
```

## 14. 回滚

每次覆盖前先备份：

```bash
cp /opt/pet-care/backend/pet-care-backend.jar /opt/pet-care/backend/pet-care-backend.jar.bak.$(date +%Y%m%d%H%M%S)
tar -czf /opt/admin-web.bak.$(date +%Y%m%d%H%M%S).tar.gz -C /www/wwwroot/pet-care admin-web
tar -czf /opt/front.bak.$(date +%Y%m%d%H%M%S).tar.gz -C /www/wwwroot/pet-care front
```

后端回滚：

```bash
cp /opt/pet-care/backend/pet-care-backend.jar.bak.时间戳 /opt/pet-care/backend/pet-care-backend.jar
systemctl restart pet-care-backend
```

管理端回滚：

```bash
rm -rf /www/wwwroot/pet-care/admin-web/*
tar -xzf /opt/admin-web.bak.时间戳.tar.gz -C /www/wwwroot/pet-care
```

官网回滚：

```bash
rm -rf /www/wwwroot/pet-care/front/*
tar -xzf /opt/front.bak.时间戳.tar.gz -C /www/wwwroot/pet-care
```

## 15. 常见问题

### 管理后台刷新 404

OpenResty 没有配置 Vue history 回退。确认管理后台站点配置中有：

```nginx
try_files $uri $uri/ /index.html;
```

### 管理后台登录提示跨域

确认服务器 `/opt/pet-care/backend/.env`：

```env
CORS_ALLOWED_ORIGINS=https://pc-admin.shuibutougroup.top,https://pc-home.shuibutougroup.top
```

修改后重启：

```bash
systemctl restart pet-care-backend
```

### 后端启动失败，数据库连接失败

检查：

```bash
systemctl status pet-care-backend --no-pager
journalctl -u pet-care-backend -n 100 --no-pager
mysql -h127.0.0.1 -P3306 -upetcare -p pet_care
```

常见原因：

- 1Panel 数据库用户没有允许 `127.0.0.1` 登录。
- `/opt/pet-care/backend/.env` 的数据库密码不是实际密码。
- MySQL 服务没有启动。

### HTTPS 证书申请失败

检查：

```bash
nslookup pc-admin.shuibutougroup.top
curl -I http://pc-admin.shuibutougroup.top
```

常见原因：

- DNS 没生效。
- 云厂商安全组没放行 `80`。
- 1Panel 站点里域名绑定错了。
- 同一个域名已经被其他站点占用。

### 小程序真机请求失败

检查三点：

- `pc-mp-api.shuibutougroup.top` 已开启 HTTPS，证书有效。
- 微信公众平台 request 合法域名已添加 `https://pc-mp-api.shuibutougroup.top`。
- 小程序重新上传并使用了最新代码。

### Redis 怎么处理

当前代码没有使用 Redis。你已安装 Redis 可以保留，但不需要在本项目 `.env` 中配置。后续如果要做短信验证码、登录限流、缓存或队列，再接入 Redis。
