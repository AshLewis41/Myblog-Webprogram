<div align="center">

# MyBlog

**一个能写文章、记录成长轨迹，还能让 AI 帮你读文章的个人博客。**

[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Vue](https://img.shields.io/badge/Vue-3-4FC08D?logo=vuedotjs&logoColor=white)](https://vuejs.org/)
[![Vite](https://img.shields.io/badge/Vite-8-646CFF?logo=vite&logoColor=white)](https://vite.dev/)

</div>

---

## 📖 项目简介

MyBlog 是一个前后端分离的个人博客系统。后端基于 **Spring Boot + MyBatis Plus + MySQL**，提供文章、成长经历（时间轴）、留言与 AI 摘要接口；前端基于 **Vue 3 + Vite**，实现文章管理、时间轴展示和 AI 摘要交互。

项目从早期的内存留言板逐步迭代而来，现在具备：

- 文章发布、编辑、删除、搜索与分页
- 按年份展示的「岁月足迹」时间轴
- 调用大模型生成文章摘要
- 基于 MySQL 的数据持久化
- 统一响应结构与全局异常处理

## ✨ 核心功能

| 模块 | 能力 |
| :--- | :--- |
| 📝 **文章管理** | 发布文章、查看详情、编辑、删除；支持按标题或正文关键词搜索，并按创建时间倒序分页 |
| 🕰️ **岁月足迹** | 用垂直时间轴展示个人经历，自动按年份分组；支持经历的增、删、改，配有分类标签、加载骨架屏、空状态与错误重试 |
| 🤖 **AI 摘要** | 在文章详情页一键生成摘要；前端只传文章 ID，由后端读取正文并调用 OpenAI 兼容的大模型接口，API Key 只保存在服务端 |
| 💬 **留言板** | 留言发布、关键词搜索、分页与单条查询（项目早期迭代保留的功能） |
| 🧩 **统一契约** | `Result<T>` 统一响应、`PageResult<T>` 分页结构、全局异常处理（400 / 404 / 502 / 500） |
| 🔐 **配置分离** | 数据库与 LLM 配置放在被 `.gitignore` 忽略的 properties 文件中，不进入版本库 |

## 🛠️ 技术栈

### 后端

| 技术 | 版本 / 说明 |
| :--- | :--- |
| Java | 17 |
| Spring Boot | 4.2.0-SNAPSHOT（`spring-boot-starter-webmvc`） |
| MyBatis Plus | 3.5.17（`mybatis-plus-spring-boot4-starter`、`mybatis-plus-jsqlparser`） |
| MySQL | 8.0+（`mysql-connector-j`） |
| Jackson | JSON 序列化 / 解析 |
| Maven | 项目自带 Maven Wrapper |

### 前端

| 技术 | 版本 |
| :--- | :--- |
| Vue | 3.5 |
| Vue Router | 4.6 |
| Axios | 1.21 |
| Vite | 8.3 |
| Node.js | `^20.19.0` 或 `>=22.12.0` |

## 🧭 系统结构

```mermaid
flowchart LR
    subgraph Client["浏览器"]
        A["Vue 3 页面<br/>Vue Router"]
    end

    subgraph Server["Spring Boot 后端"]
        B["Controller"] --> C["Service"]
        C --> D["Mapper<br/>MyBatis Plus"]
        C --> E["AiService"]
    end

    DB[("MySQL")]
    LLM["LLM Chat Completions API"]

    A -->|"HTTP / JSON · Axios"| B
    D --> DB
    E -->|"HTTPS"| LLM
```

- 前端页面只通过 `myblog-face/src/http.js` 中的 Axios 实例访问后端，后端地址集中在这一个文件。
- 后端遵循 `Controller → Service → Mapper` 分层，Controller 不写 SQL，Service 负责校验与业务规则。
- 数据表映射由 MyBatis Plus 实体注解维护，分页由 `PaginationInnerInterceptor` 完成。

## 📁 项目结构

```text
myblog/
├── pom.xml                              # Maven 配置
├── src/main/java/com/myblog/
│   ├── MyblogApplication.java           # 启动类
│   ├── config/                          # CORS、MyBatis Plus 分页、LLM 配置
│   ├── controller/                      # Article / Experience / Message / AI 等接口
│   ├── service/                         # 业务逻辑
│   ├── mapper/                          # MyBatis Plus BaseMapper
│   ├── model/                           # 实体类
│   ├── dto/                             # Result、PageResult
│   └── repository/                      # 早期内存实现（保留）
├── src/main/resources/
├── src/test/                            # 测试
└── myblog-face/                         # Vue 3 + Vite 前端
    ├── src/views/                       # 文章列表 / 详情 / 编辑、时间轴、经历表单
    ├── src/http.js                      # Axios 实例与 Result 拆包
    ├── src/router.js                    # 文章相关路由
    ├── src/journey-routes.js            # 时间轴路由
    └── package.json
```

## 🚀 快速开始

### 环境要求

- JDK 17 及以上
- MySQL 8.0 及以上
- Node.js `^20.19.0` 或 `>=22.12.0`，以及 npm
- Maven 3.9+（可使用项目自带的 Maven Wrapper）
- 能够访问 Spring Snapshot 仓库（`pom.xml` 的 Spring Boot parent 为 `4.2.0-SNAPSHOT`）

### 1. 克隆项目

```bash
git clone https://github.com/AshLewis41/Myblog-Webprogram.git
cd Myblog-Webprogram
```

### 2. 初始化数据库

在本地 MySQL 中执行：

```sql
CREATE DATABASE IF NOT EXISTS myblog
    DEFAULT CHARACTER SET utf8mb4;

USE myblog;

CREATE TABLE IF NOT EXISTS article (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS experience (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    year INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    content VARCHAR(1000) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

### 3. 配置后端

数据库配置与 LLM 配置位于 `src/main/resources/` 下，属于本地配置，不应提交到版本库。克隆后请按下文自行创建或修改，确保其中的密码与密钥只属于你本人。

`src/main/resources/application.properties`：

```properties
spring.application.name=myblog
spring.datasource.url=jdbc:mysql://localhost:3306/myblog?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=你的数据库密码
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.profiles.active=local

logging.level.com.myblog.mapper=debug
```

`src/main/resources/application-local.properties`：

```properties
# OpenAI 兼容的大模型接口配置
llm.base-url=https://api.deepseek.com
llm.api-key=${LLM_API_KEY:}
llm.model=deepseek-flash
```

然后设置环境变量 `LLM_API_KEY`（二选一）：

```bash
# macOS / Linux
export LLM_API_KEY="sk-你的密钥"
```

```powershell
# Windows PowerShell
$env:LLM_API_KEY = "sk-你的密钥"
```

> [!NOTE]
> AI 摘要是可选功能。`llm.api-key` 为空时后端仍可启动，其他功能不受影响，调用 AI 摘要接口会返回明确的配置缺失提示。密钥只会在后端使用，不会发送到浏览器。

### 4. 启动后端

```bash
# macOS / Linux
./mvnw spring-boot:run
```

```powershell
# Windows PowerShell
.\mvnw.cmd spring-boot:run
```

后端默认运行在 <http://localhost:8080>。可以用下面的接口确认服务已启动：

```bash
curl http://localhost:8080/hello
# Hello, I Exist.
```

### 5. 启动前端

```bash
cd myblog-face
npm install
npm run dev
```

浏览器打开 <http://localhost:5173>。

> 前端的后端地址写在 `myblog-face/src/http.js` 中，默认指向 `http://localhost:8080`；后端 CORS 也默认只允许 `http://localhost:5173`。部署到其他地址时需要同时修改这两处。

### 6. 打包构建

```bash
# 后端：生成 target/myblog-0.0.1-SNAPSHOT.jar
./mvnw clean package

# 前端：生成 myblog-face/dist
cd myblog-face
npm run build
```

## 📡 API 说明

接口基地址：`http://localhost:8080`

### 统一响应格式

`/articles`、`/experiences`、`/ai` 接口统一返回 `Result` 结构：

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

失败时同样返回该结构，`code` 表示业务错误码，`data` 为 `null`：

```json
{
  "code": 404,
  "message": "article not found",
  "data": null
}
```

| 业务码 | 含义 |
| :--- | :--- |
| `0` | 成功 |
| `400` | 参数不合法 |
| `404` | 资源不存在 |
| `502` | AI 上游调用失败或配置缺失 |
| `500` | 未预期的服务端异常 |

分页接口的 `data` 为 `PageResult`：

```json
{
  "items": [],
  "total": 0,
  "page": 1,
  "size": 5
}
```

> [!IMPORTANT]
> 被全局异常处理器接住的业务失败，HTTP 状态码仍是 200，需要根据响应体中的 `code` 判断结果。前端的 `getData` / `postData` / `putData` / `deleteData` 已经统一做了这层拆包处理；`/messages` 为早期模块，响应格式与此不同。

### 文章 `/articles`

| 方法 | 路径 | 说明 | 请求体示例 |
| :--- | :--- | :--- | :--- |
| GET | `/articles?keyword=&page=1&size=5` | 分页查询文章，`keyword` 同时匹配标题或正文，按创建时间倒序 | — |
| GET | `/articles/{id}` | 查询单篇文章 | — |
| POST | `/articles` | 发布文章 | `{"title":"标题","content":"正文"}` |
| PUT | `/articles/{id}` | 修改文章，仅更新传入的 `title` / `content` | `{"title":"新标题"}` |
| DELETE | `/articles/{id}` | 删除文章 | — |

示例：

```bash
curl "http://localhost:8080/articles?page=1&size=5"

curl -X POST http://localhost:8080/articles \
  -H "Content-Type: application/json" \
  -d '{"title":"Hello MyBlog","content":"我的第一篇文章"}'
```

### 岁月足迹 `/experiences`

| 方法 | 路径 | 说明 | 请求体示例 |
| :--- | :--- | :--- | :--- |
| GET | `/experiences` | 查询全部经历，按年份降序、同年内新记录在前 | — |
| GET | `/experiences/{id}` | 查询单条经历 | — |
| POST | `/experiences` | 新增经历 | `{"year":2026,"title":"MyBlog 上线","category":"项目","description":"..."}` |
| PUT | `/experiences/{id}` | 修改经历，仅更新传入字段 | `{"title":"新标题"}` |
| DELETE | `/experiences/{id}` | 删除经历 | — |

字段校验规则：

- `year`：1900 – 2100
- `title`：必填
- `category`：必填，前端预设为 `项目`、`学习`、`竞赛`、`活动`、`成就`
- `description`：可选

### AI 摘要 `/ai`

| 方法 | 路径 | 说明 | 请求体示例 |
| :--- | :--- | :--- | :--- |
| POST | `/ai/articles/summarize` | 为指定文章生成摘要 | `{"articleId":1}` |

成功响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "summary": "……"
  }
}
```

后端会根据 `articleId` 从数据库读取文章正文，再调用 `llm.base-url` 指向的 Chat Completions 接口。生成的摘要只在页面展示，不会写回数据库。

### 留言 `/messages`

留言接口是项目早期迭代的模块，响应格式尚未统一包裹 `Result`：

| 方法 | 路径 | 说明 |
| :--- | :--- | :--- |
| GET | `/messages?keyword=&page=1&size=5` | 搜索并分页查询留言，返回 `{items, total, page, size}` |
| GET | `/messages/{id}` | 查询单条留言 |
| POST | `/messages` | 创建留言，请求体 `{"content":"..."}`；成功返回 HTTP 201 及留言对象 |

### 其他演示接口

| 方法 | 路径 | 说明 |
| :--- | :--- | :--- |
| GET | `/hello` | 返回 `Hello, I Exist.` |
| GET | `/profile` | 返回示例个人资料 |
| GET / POST | `/request/messages` | 早期内存留言示例，重启后数据丢失 |

## 🖥️ 前端页面

| 路径 | 页面 | 说明 |
| :--- | :--- | :--- |
| `/` | 文章列表 | 分页展示文章，可进入文章详情或编辑页 |
| `/articles/:id` | 文章详情 | 展示正文，支持生成 AI 摘要、编辑和删除 |
| `/new` | 发表文章 | 填写标题与正文并发布 |
| `/articles/:id/edit` | 编辑文章 | 打开时回填当前文章内容 |
| `/journey` | 岁月足迹 | 按年份分组的时间轴，支持编辑和删除经历 |
| `/journey/new` | 添加经历 | 填写年份、标题、类别和描述 |
| `/journey/:id/edit` | 编辑经历 | 回填当前经历内容后修改 |

## 📝 说明与已知限制

- 项目未实现用户登录与权限控制，定位为个人博客 / 学习项目。
- 前端后端地址与 CORS 白名单目前按本地开发环境配置，部署前需要调整。
- `/messages` 与 `/request/messages` 属于早期迭代模块，接口响应格式与主要模块不同。
- 使用 LLM 功能需要自行准备 API Key；请不要将真实密钥提交到仓库。如果相关配置文件已经被 Git 跟踪，可以用 `git rm --cached` 取消跟踪，并及时更换已泄露的密钥。
- `pom.xml` 使用 `4.2.0-SNAPSHOT` 版本的 Spring Boot parent，依赖 Spring Snapshot 仓库，首次构建需要网络可访问 `repo.spring.io`。

---

<div align="center">

Made with ☕ by [AshLewis41](https://github.com/AshLewis41)

</div>
