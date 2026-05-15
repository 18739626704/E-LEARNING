# 网络学习平台（第一版）

## 当前已完成

- 后端：Spring Boot 2.7 + MyBatis-Plus + Sa-Token 基础骨架。
- 账号：注册、登录、退出、当前用户接口。
- 管理：用户列表、重置密码、封禁/解封。
- 课程：课程列表/详情、管理员课程保存。
- 章节：按课程查询章节、管理员章节保存。
- 在线编程：`/api/code/run-demo`，支持 `Solution#add(int,int)` 演示判题（内存编译 + 超时 + 基础危险调用限制）。
- 算法实验室：前端冒泡排序可视化，支持随机数据、开始、暂停、单步、重置、速度调节。
- 前端：Vue3 + Vite 页面，已打通登录、注册、课程列表、课程详情、管理页。

## 目录结构

- `backend`：后端工程
- `frontend`：前端工程
- `backend/sql/schema.sql`：建表脚本
- `backend/sql/data.sql`：演示数据

## 本地启动

### 1) 准备数据库

1. 创建数据库：`e_learning`
2. 执行：
   - `backend/sql/schema.sql`
   - `backend/sql/data.sql`

### 2) 启动后端

1. 修改 `backend/src/main/resources/application.yml` 中数据库账号密码。
2. 在 `backend` 目录运行：
   - `mvn spring-boot:run`
3. 默认端口：`8080`

管理员初始化说明：
- 管理员账号写在 `backend/sql/data.sql` 中。
- 默认用户名：`admin`
- 默认密码：`admin123`

### 3) 启动前端

在 `frontend` 目录运行：

1. `npm install`
2. `npm run dev`

默认端口：`5173`
