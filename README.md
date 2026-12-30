# 融销通（AgriFund）—— 农业产业基金服务平台

面向农业产业链的一体化服务平台，连接**农户/合作社、专家、金融机构与平台管理员**，提供货源发布与求购、在线交易、融资申请与审核放款、专家知识服务、站内通知与后台治理等能力。

- 课程/项目小组：黄奕楚、农惠东
- 技术栈：Spring Boot 3.5.6 + MyBatis + MySQL 8.0 + Redis + JWT；Vue 3 + Vite + Vue Router + Axios
- 规模：后端 31 个控制器、166 个接口、28 张数据表；前端 48 个页面视图、12 个公共组件

---

## 一、功能概览

| 角色 | 主要功能 |
| --- | --- |
| 游客 | 浏览首页与统计、查看货源/求购/专家/知识内容、注册与登录、图形验证码 |
| 农户 / 合作社 | 发布与管理货源、发布求购、求购评论、购物车与下单、融资申请、专家预约、知识问答、消息通知、个人中心 |
| 专家 | 审核/管理预约、设置服务时段与领域、发布知识文章、参与问答 |
| 金融机构 | 融资项目匹配与审核、放款管理、机构工作台与统计 |
| 平台管理员 | 用户/货源/订单/融资/专家/字典/日志管理、公告与轮播、数据统计 |

核心业务闭环：**货源发布 → 平台审核 → 求购/购物车下单 → 订单流转 → 融资申请 → 机构审核放款 → 专家服务与知识沉淀 → 后台治理与统计**。

---

## 二、技术架构

### 后端（`backend/`）
- Spring Boot 3.5.6（Java 21）、Spring Security + JWT（访问令牌 2h / 刷新令牌 7d）
- MyBatis 3.0.3 + PageHelper 6.1.0，`map-underscore-to-camel-case`
- MySQL 8.0（数据库 `rxt_prod`）、Spring Data Redis（验证码/会话缓存）
- 文件上传：图片最大 10MB、文档最大 20MB，单请求最大 25MB，静态映射 `/uploads/**`
- 默认端口：`8080`

### 前端（`frontend/AgriFund/`）
- Vue 3.5 + Vite 8 + Vue Router 4 + Axios
- 开发端口：`5173`，`/api` 代理至 `http://localhost:8080`
- 按角色划分视图目录：`public/`、`me/`、`expert/`、`bank/`、`admin/`

---

## 三、目录结构

```
AgriFund/
├── backend/                     # 后端 Spring Boot 工程
│   ├── pom.xml
│   ├── uploads/                 # 上传文件存储目录
│   └── src/main/
│       ├── java/com/gdlr/       # controller / service / mapper / model / config / security ...
│       └── resources/
│           ├── application.yml
│           └── com/gdlr/mapper/ # MyBatis XML（如 UserMapper.xml）
├── frontend/
│   ├── AgriFund/                # 正式前端工程（Vue 3 + Vite）
│   │   ├── src/api/             # auth.js / request.js / resources.js
│   │   ├── src/components/      # 12 个公共组件（导航、分页、弹窗、验证码等）
│   │   ├── src/views/           # 48 个页面视图
│   │   └── vite.config.js
│   ├── Prototype/               # 静态原型
│   └── Prototype2/
├── 融销通项目答辩/               # 答辩 PPT、PDF 与页面源码
├── 交付文档/                     # Word 交付文档（.doc / .docx）
│   ├── 可行性研究报告.doc
│   ├── 接口文档.docx
│   ├── 数据库设计报告.docx
│   ├── 概要设计说明书.doc
│   ├── 融销通平台运行说明与操作手册.docx
│   ├── 融销通项目日程表.docx
│   └── 详细设计报告.docx
├── 融销通项目答辩.pptx
├── 答辩视频.mp4                  # Git LFS
├── 源代码.zip
└── README.md
```

---

## 四、运行环境

| 组件 | 版本要求 |
| --- | --- |
| JDK | 21 |
| Maven | 3.8+ |
| Node.js | ^22.18.0 或 >=24.12.0 |
| MySQL | 8.0 |
| Redis | 6.x+ |

---

## 五、快速开始

### 1. 初始化数据库
导入建库脚本 `console4.sql`（位于课程资料 `D:/develop2/融销通/05_数据库脚本/`），默认库名 `rxt_prod`，共 28 张表。

### 2. 启动 Redis
确保本机 `localhost:6379` 可用（Redis 用于验证码与令牌辅助缓存）。

### 3. 启动后端
```bash
cd backend
# Windows PowerShell 下需先设置环境变量
# $env:DB_PASSWORD="你的MySQL密码"
# $env:JWT_SECRET="至少32字节的随机密钥"

mvn spring-boot:run
# 或打包后运行
mvn clean package -DskipTests
java -jar target/ArgriFund-1.0-SNAPSHOT.jar
```
健康检查：
- `GET http://localhost:8080/hello`
- `GET http://localhost:8080/db-test`
- `GET http://localhost:8080/redis-test`

环境变量说明：
- `DB_PASSWORD`：MySQL root 密码（必需，`application.yml` 中以 `${DB_PASSWORD}` 引用）
- `JWT_SECRET`：JWT 签名密钥，生产环境必须覆盖默认开发密钥

### 4. 启动前端
```bash
cd frontend/AgriFund
npm install
npm run dev          # http://localhost:5173
# 生产构建
npm run build        # 产物输出到 dist/
```

### 5. 演示账号（初始密码 `Rxt@2026`）
| 账号 | 角色 |
| --- | --- |
| `admin` | 平台管理员 |
| `farmer001` | 农户 |
| `expert001` | 专家 |
| `bank001` | 金融机构 |

> 短信验证码未接入第三方服务商，测试环境验证码输出在后端日志中；专家服务时段以数据导入当日为基准生成。

---

## 六、说明与约定

- 后端接口统一前缀可按控制器映射访问，前端统一通过 `/api` 代理转发。
- 上传文件保存至 `app.upload-dir`（默认 `./uploads`），通过 `/uploads/**` 静态访问。
- 详细部署步骤、故障排查与功能操作流程见《融销通平台运行说明与操作手册》。
- 项目资料汇总地址：https://github.com/odericuskadin301-glitch/rxt-

---

## 七、配套文档

| 文档 | 位置 |
| --- | --- |
| 测试报告 | `6.测试报告-AgriFund.docx` |
| 运行说明与操作手册 | `交付文档/融销通平台运行说明与操作手册.docx` |
| 答辩演示文稿 | `融销通项目答辩.pptx` |
| 接口文档 | `交付文档/接口文档.docx` |
| Word 文档目录 | `交付文档/`（可行性研究报告、数据库设计报告、概要设计说明书、详细设计报告等） |
