# 网络学习平台

## 当前功能

- 账号体系：注册、登录、退出、当前用户、登录失效自动跳转。
- 用户端：课程列表、课程详情、章节学习、文章/视频学习、普通练习、在线 Java 编程、算法可视化实验室、个人学习进度。
- 管理端：用户管理、课程管理、章节管理、普通题管理、编程题管理、学习进度统计。
- 文件能力：课程封面上传、章节视频上传、上传目录静态访问、视频兼容性提示，支持本机 `ffmpeg` 时自动转码为 mp4。
- 在线编程：基于 `Solution` 模板运行 Java 代码，支持题库、测试用例、友好编译错误、提交记录。
- 算法实验室：冒泡排序、选择排序、插入排序、二分查找、线性查找可视化。
- 视觉风格：米白背景、墨黑文字、朱砂红强调色，Bento Grid 与编辑杂志风布局。

## 目录结构

- `backend`：后端工程
- `frontend`：前端工程
- `backend/sql/schema.sql`：建表脚本
- `backend/sql/data.sql`：初始化演示数据（建议空库执行一次）
- `uploads`：本地上传文件目录，已在 `.gitignore` 中忽略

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
4. 如需视频自动转码，请先安装 `ffmpeg` 并加入系统 PATH；未安装时仍可上传原视频。

管理员初始化说明：
- 管理员账号写在 `backend/sql/data.sql` 中。
- 默认用户名：`admin`
- 默认密码：`admin123`

### 3) 启动前端

在 `frontend` 目录运行：

1. `npm install`
2. `npm run dev`

默认端口：`5173`
