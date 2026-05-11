# 前端启动说明

本目录是医院在线挂号系统的前端项目，基于 Vue 3、Vite、Vue Router、Pinia 和 Axios 实现。

## 1. 环境要求

| 技术 | 版本要求 |
| --- | --- |
| Node.js | 18+ 或 20 LTS |
| npm | 9+ |

可通过以下命令检查本机环境：

```bash
node -v
npm -v
```

## 2. 安装依赖

进入前端目录：

```bash
cd frontend
```

首次运行前安装依赖：

```bash
npm install
```

## 3. 启动前端开发服务

执行：

```bash
npm run dev
```

启动成功后，浏览器访问：

```text
http://localhost:5173
```

## 4. 后端接口代理

前端接口统一以 `/api` 开头，请求配置位于：

```text
frontend/src/api/http.js
```

Vite 开发代理配置位于：

```text
frontend/vite.config.js
```

当前代理配置会把前端的 `/api` 请求转发到后端：

```text
http://localhost:8080
```

因此本地开发时需要先启动后端：

```text
http://localhost:8080/api
```

再启动前端：

```text
http://localhost:5173
```

## 5. 构建前端

执行：

```bash
npm run build
```

构建产物会生成在：

```text
frontend/dist/
```

## 6. 预览构建结果

构建完成后可执行：

```bash
npm run preview
```

## 7. 默认测试账号

患者账号：

```text
手机号：13800000001
邮箱：demo@example.com
密码：123456
```

管理员账号：

```text
手机号：13800000003
邮箱：admin@example.com
密码：123456
```

登录后系统会根据账号角色进入患者端或管理端。

## 8. 常见问题

### 8.1 页面接口请求失败

请检查：

1. 后端服务是否已经启动。
2. 后端是否运行在 `http://localhost:8080`。
3. 前端代理配置是否仍指向 `http://localhost:8080`。
4. 数据库是否已经初始化。

### 8.2 npm install 失败

请检查：

1. Node.js 版本是否满足要求。
2. npm 网络源是否可用。
3. 是否在 `frontend` 目录下执行命令。

### 8.3 端口 5173 被占用

可以关闭占用端口的程序，或修改：

```text
frontend/vite.config.js
```

中的端口配置：

```javascript
server: {
  port: 5173
}
```
