# 寓见租赁系统（Lease）

寓见租赁系统包含移动端 H5、管理端前端和 Spring Boot 多模块后端。系统提供 **用户端 API**（`web-app`）和 **管理端 API**（`web-admin`），支持找房、预约看房、租约、缴费、报修、消息通知和社区互动。AI 助手通过 RAG（检索增强生成）和向量检索查找相关房源。

系统界面截图见 [images 目录](./images)。

---

## 技术栈

| 类别 | 技术及版本 |
| --- | --- |
| 基础框架 | Spring Boot 3.3.3、Java 17 |
| 数据访问 | MySQL 8.0、MyBatis-Plus 3.5.15、HikariCP |
| 缓存 | Redis、Spring Data Redis |
| 对象存储 | MinIO（Java SDK 8.2.0） |
| 向量库 | Qdrant |
| 认证 | JWT（JJWT 0.12.6） |
| 接口文档 | Knife4j 4.1.0（OpenAPI 3） |
| AI 与 RAG | LangChain4j 1.9.1-beta17、通义千问 OpenAI 兼容接口 |
| 用户端前端 | Vue 3、Vite、Vant |
| 管理端前端 | Vue 3、Vite、Element Plus |

---

## 模块结构

```text
lease/
├── common/                         # 统一响应、异常处理、JWT 和服务配置
├── model/                          # 实体、枚举和数据模型
├── ai/                             # 房源向量入库与检索
├── web/
│   ├── web-app/                     # 用户端 API，默认端口 8081
│   └── web-admin/                   # 管理端 API，默认端口 8080
├── rentHouseH5/                     # 移动端 H5，默认开发端口 5173
├── rentHouseAdmin/                  # 管理端前端，默认开发端口 5174
├── sql/                            # 建表和迁移脚本
├── scripts/                        # 获取演示图片和生成演示房源
├── images/                         # 系统界面截图
├── pom.xml                         # Maven 多模块项目配置
├── docker-compose.yml              # MySQL、Redis、MinIO 和 Qdrant 服务编排
├── env.example                     # Docker Compose 配置模板
├── lease-local.properties.example  # 后端配置模板
├── 部署文档.md                       # 初始化、启动和联调步骤
└── README.md
```

- **web-app** 提供登录、房源查询、预约、租约、缴费、报修、消息和 AI 对话接口。
- **web-admin** 提供公寓、房间、租约、预约、报修和房源向量管理接口。

---

## 环境要求

- **后端**使用 JDK 17 和 Maven 3.6+。
- **依赖服务**可用 Docker Compose V2 启动，也可连接已有的 MySQL 8.x、Redis、MinIO 和 Qdrant。
- **前端**需要 Node.js 和 npm。

---

## 快速开始

### 1. 部署项目

1. 将 `env.example` 复制为 `.env`，填写 MySQL、Redis 和 MinIO 的口令。在项目根目录执行 `docker compose up -d`。
2. 将 `lease-local.properties.example` 复制为 `lease-local.properties`，填写依赖服务连接信息、模型 API 密钥和 `JWT_SIGNING_KEY`。两个后端从项目根目录启动时共用这份配置。
3. 按部署文档初始化 MySQL、MinIO 和 Qdrant，然后构建并启动两个后端。[部署文档](./部署文档.md)

### 2. 访问 API 文档

- [用户端 API 文档（8081）](http://localhost:8081/doc.html)
- [管理端 API 文档（8080）](http://localhost:8080/doc.html)

### 3. 启动前端

在两个终端分别进入 `rentHouseH5/` 和 `rentHouseAdmin/`，各执行一次以下命令。

```bash
npm ci
npm run dev
```

| 前端 | 本地开发地址 | API 代理 |
| --- | --- | --- |
| `rentHouseH5/` | [localhost:5173](http://localhost:5173) | `/app` 转发到用户端后端 `8081` |
| `rentHouseAdmin/` | [localhost:5174](http://localhost:5174) | `/admin` 转发到管理端后端 `8080` |

---

## 配置说明

| 配置 | 用途 |
| --- | --- |
| `.env` | Docker Compose 使用的服务端口和口令 |
| `lease-local.properties` 或同名环境变量 | 两个后端使用的服务连接信息、模型 API 密钥和 JWT 签名密钥。使用邮件或短信验证码时，在这里配置 SMTP 或阿里云短信凭据 |
| 各前端的 `.env.development.local` | 通过 `VITE_APP_BASE_URL` 覆盖开发环境的 API 代理目标 |

真实凭据应保存在本机配置文件或部署环境中。仓库提供的模板使用占位符。

---

## 相关文档

| 文档 | 说明 |
| --- | --- |
| [部署文档](./部署文档.md) | 依赖服务、数据库初始化、前后端联调和地图配置 |
| [用户端 H5 README](./rentHouseH5/README.md) | H5 本地开发、构建和配置 |
| [管理端 README](./rentHouseAdmin/README.md) | 管理端本地开发、构建和模拟接口 |

---

## 许可证

本项目采用 MIT 许可证，欢迎用于课程学习、实践训练及毕业设计参考。使用、修改和分发时，请保留原始版权和许可声明。[MIT 许可证](./LICENSE)
