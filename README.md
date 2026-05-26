# 宠物洗护预约系统

本项目包含：

- `backend/`：Java 8 + Spring Boot 2.7 后端，使用 MySQL、Flyway、JWT、RBAC、微信登录和微信支付接口。
- `admin-web/`：Vue 3 + Element Plus 管理后台。
- `miniprogram/`：原生微信小程序。
- `index.html`：官网/展示页。
- `deploy/`：1Panel + OpenResty 上线需要的环境变量、systemd、反向代理配置样例。

## 域名与端口

图片中的二级域名当前不可读取，且你说明已被占用，所以本项目改用下面这组新的二级域名。若其中任意一个也已被占用，只需要全文替换为新的主机记录即可。

| 用途 | 域名/端口 |
| --- | --- |
| 官网 | `https://pc-home.shuibutougroup.top` |
| 管理后台 | `https://pc-admin.shuibutougroup.top` |
| 管理后台 API | `https://pc-admin-api.shuibutougroup.top` |
| 小程序 API | `https://pc-mp-api.shuibutougroup.top` |
| 后端本机监听 | `127.0.0.1:49283` |
| 管理端本地开发 | `http://localhost:49285` |
| Docker 本地入口 | `http://localhost:49286` |
| Docker 本地 MySQL | `localhost:13306` |

后端端口 `49283` 只给服务器本机 OpenResty 反向代理使用，不要对公网开放。

## 本地开发

1. 复制环境变量：

```bash
cp .env.example .env
```

2. Docker 启动整套服务：

```bash
docker compose up --build
```

3. 访问：

- 管理后台 Docker 入口：`http://localhost:49286/admin/`
- 后端健康检查：`http://localhost:49283/actuator/health`

4. 管理端独立开发：

```bash
cd admin-web
npm install
npm run dev
```

开发地址为 `http://localhost:49285`，接口代理到 `http://localhost:49283`。

## 生产上线

按 [docs/DEPLOY_1PANEL.md](docs/DEPLOY_1PANEL.md) 操作，文档覆盖：

- DNS 解析
- 1Panel MySQL 建库建用户
- 本地打包和上传
- 服务器目录规划
- 后端 systemd 启动
- OpenResty 静态站点和反向代理
- HTTPS 证书
- 微信小程序合法域名
- 上线检查、更新、回滚和常见问题
