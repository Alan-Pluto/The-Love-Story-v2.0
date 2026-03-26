# The Love Story v2.0

一个基于 Spring Boot + Vue 3 的全栈项目，包含：

- 用户前台（frontend-site）
- 管理后台（frontend-admin）
- Java 后端服务（backend-server）
- Windows 版 Nginx（nginx-1.22.0-web）

## 1. 项目结构

```text
The-Love-Story-v2.0/
├─ backend-server/         # Spring Boot 后端
├─ frontend-site/          # 用户前台（Vite + Vue3）
├─ frontend-admin/         # 管理后台（Vite + Vue3 + Element Plus）
├─ nginx-1.22.0-web/       # Nginx（静态资源与反向代理）
├─ Love Story v2.0 AllData.sql
├─ Love Story v2.0 Purity.sql
└─ scripts/
   └─ deploy-frontends.ps1 # 一键构建并发布双前端脚本
```

## 2. 技术栈

- 后端：Java 17、Spring Boot 3.3.8、MyBatis-Plus、MySQL、Redis、JWT、SpringDoc、Spring AI
- 前端：Vue 3、Vue Router、Pinia、Axios、Vite
- 管理端组件：Element Plus、wangEditor
- 网关与静态资源：Nginx

## 3. 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+（建议 LTS）
- npm 9+
- MySQL 8+
- Redis 6+
- Windows PowerShell 5.1+

## 4. 本地开发

### 4.1 初始化数据库

1. 创建数据库（示例：`lovestory`）。
2. 导入 SQL 文件：
   - `Love Story v2.0 AllData.sql`（完整数据）
   - `Love Story v2.0 Purity.sql`（纯净基础数据）

### 4.2 启动后端

进入 `backend-server` 后执行：

```bash
mvn spring-boot:run
```

默认端口：`8080`

Swagger UI：`http://127.0.0.1:8080/swagger-ui.html`

### 4.3 启动前端开发环境

用户前台：

```bash
cd frontend-site
npm install
npm run dev
```

默认端口：`5173`

管理后台：

```bash
cd frontend-admin
npm install
npm run dev
```

默认端口：`5174`

说明：两个前端都将 `/api` 代理到 `http://127.0.0.1:8080`。

## 5. 生产部署说明（Nginx）

当前 Nginx 配置已包含：

- `/` -> 前台静态资源（`html/`）
- `/admin/` -> 管理端静态资源（`html/admin/`）
- `/api/` -> 反向代理至后端 `http://127.0.0.1:8080`

对应配置文件：`nginx-1.22.0-web/conf/nginx.conf`

## 6. 一键构建并发布双前端

已提供脚本：`scripts/deploy-frontends.ps1`

双击入口（Windows）：`deploy-frontends.bat`

功能：

1. 自动安装依赖（可跳过）
2. 构建 `frontend-site` 与 `frontend-admin`
3. 覆盖发布到 Nginx：
   - `frontend-site/dist/*` -> `nginx-1.22.0-web/html/`
   - `frontend-admin/dist/*` -> `nginx-1.22.0-web/html/admin/`
4. 清理旧版本静态资源并发布新版本

在项目根目录执行：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\deploy-frontends.ps1
```

或直接双击项目根目录下的 `deploy-frontends.bat`。

可选参数：

```powershell
# 跳过 npm install
powershell -ExecutionPolicy Bypass -File .\scripts\deploy-frontends.ps1 -SkipNpmInstall

# 跳过构建（仅做覆盖发布）
powershell -ExecutionPolicy Bypass -File .\scripts\deploy-frontends.ps1 -SkipBuild
```

通过 bat 传参示例：

```bat
deploy-frontends.bat -SkipNpmInstall
deploy-frontends.bat -SkipBuild
```

## 附录：技术解读方案书

已提供完整技术解读文档：`项目技术完整解读方案书.md`

## 7. 常见运维命令

进入 Nginx 目录：

```powershell
cd .\nginx-1.22.0-web
```

启动 Nginx：

```powershell
.\nginx.exe
```

重载配置：

```powershell
.\nginx.exe -s reload
```

停止 Nginx：

```powershell
.\nginx.exe -s quit
```
