# MySelf 个人作品集

用于求职展示的个人网站，已包含入场动画首页、管理后台、Spring Boot API 与 MySQL 数据持久化。

## 技术栈

- 前端：Vue 3 + Vite + TypeScript + Tailwind CSS
- 后端：Spring Boot 3.3 + Spring Security + JWT + Spring Data JPA
- 数据库：MySQL 8

## 文件位置

前端源码就在仓库根目录 `D:\MySelf`，不是单独的 `frontend` 文件夹：

- `D:\MySelf\src`：Vue 页面、组件、路由、接口层和资料状态
- `D:\MySelf\public`：`favicon.svg`、占位简历 `resume.pdf`
- `D:\MySelf\vite.config.ts`：Vite 配置，已代理 `/api` 和 `/uploads` 到本地后端
- `D:\MySelf\backend`：Spring Boot 后端项目
- `D:\MySelf\backend\src\main\java\com\myself\portfolio`：后端 Java 源码
- `D:\MySelf\backend\src\main\resources\application.yml`：后端与数据库配置
- `D:\MySelf\backend\src\main\resources\seed\profile.json`：首次启动的默认资料
- `D:\MySelf\backend\uploads`：上传的头像与 PDF 简历
- `D:\MySelf\scripts\package-site.ps1`：前端构建并打入后端 JAR 的一键脚本
- MySQL 数据库：`myself`

## 本地启动

### 1. 数据库

当前本机已经创建数据库和账号：

- 数据库：`myself`
- 用户名：`myself`
- 密码：`myself123`

如需在新电脑重新初始化，可执行：

```powershell
& 'D:\mysql-8.0.23-winx64\bin\mysql.exe' -u root < D:\MySelf\backend\sql\init.sql
```

### 2. 启动后端

在 `D:\MySelf\backend` 目录启动，确保上传目录为 `backend\uploads`：

```powershell
cd D:\MySelf\backend
& 'D:\apache-maven-3.9.11\bin\mvn.cmd' -q -DskipTests package
& 'C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot\bin\java.exe' -jar target\myself-backend-0.1.0.jar
```

后端地址：`http://127.0.0.1:8080`

### 3. 启动前端开发服务器

```powershell
cd D:\MySelf
& 'C:\nodejs\npm.cmd' run dev
```

打开：

- 个人主页：`http://localhost:5173/`
- 管理后台：`http://localhost:5173/admin`

Vite 会把 `/api` 和 `/uploads` 代理到 `http://127.0.0.1:8080`。

### 4. 管理后台

- 本地默认账号：`admin`
- 本地默认密码：`admin123`

登录后可以在右上角管理入口修改基础资料、关于我、技能、项目、经历，上传头像和 PDF 简历，并修改登录密码。保存后的资料会写入 MySQL，刷新首页后立即生效。

## 一体化打包

执行下面命令会把前端构建产物复制到后端静态目录，再打成单个 JAR。打包前请先停止正在运行的后端进程，否则 JAR 文件会被占用：

```powershell
cd D:\MySelf
powershell -ExecutionPolicy Bypass -File .\scripts\package-site.ps1
```

然后启动 JAR：

```powershell
cd D:\MySelf\backend
& 'C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot\bin\java.exe' -jar target\myself-backend-0.1.0.jar
```

访问 `http://127.0.0.1:8080/` 即可同时使用首页、管理后台和接口。生成的前端静态文件已加入 `.gitignore`，不需要提交到 Git。

## 接口概览

- `GET /api/public/profile`：公开资料，首页加载使用
- `POST /api/auth/login`：管理员登录
- `GET /api/auth/me`：校验当前登录状态
- `POST /api/auth/change-password`：修改管理员密码
- `PUT /api/admin/profile`：保存完整个人资料（需 Bearer Token）
- `POST /api/admin/upload?type=avatar|resume|image`：上传文件（需 Bearer Token）
- `GET /uploads/{storedName}`：访问上传文件

## 上线部署与备案说明

- 是否需要后端，不影响中国大陆服务器 + 域名所需的 ICP 备案流程。只要使用中国大陆服务器和已解析域名对外提供网站，通常都要按云服务商要求完成网站备案；网站正式开放后还需要按当地要求办理公安联网备案。
- 推荐部署结构：Nginx 托管前端静态文件，并把 `/api`、`/uploads` 反向代理到 Spring Boot；MySQL 只监听内网，不直接暴露公网。
- 上线前必须修改：
  - 管理后台默认密码（当前数据库中已创建管理员后，`ADMIN_PASSWORD` 环境变量不会再覆盖旧密码，请登录后台修改）
  - `JWT_SECRET`
  - `DB_PASSWORD`
- 可通过环境变量覆盖默认配置：`SERVER_PORT`、`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`UPLOAD_DIR`、`JWT_SECRET`、`JWT_EXPIRATION_HOURS`、`ADMIN_USERNAME`、`ADMIN_PASSWORD`、`CORS_ORIGINS`。
- 上传目录 `backend/uploads` 需要挂载到持久化磁盘，并纳入备份。
- 配置 HTTPS 与域名后，建议把 `CORS_ORIGINS` 改成实际域名。

## Git

仓库远程地址：`https://github.com/Treper666/MySelf.git`

`.gitignore` 已忽略依赖、构建产物、后端上传文件、生成的前端静态目录和 `.env` 环境文件，避免提交本地数据和敏感配置。