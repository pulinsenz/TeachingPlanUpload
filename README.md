# 教案文件上传 + AI 辅助解析

24 小时面试小项目：基于 Spring Boot 的教案文件上传与 AI 辅助解析后端服务。
## 项目使用
建表sql：/src/resources/db/schema。sql

自测工具：knife4j ：http://localhost:8080/doc.html#

api文档和knife4j自测文档见docs文件夹

AI 部分同时实现了mock和deepseek，在application.yml中的app:ai:provider:中切换，当前是deepseek，需要在yml文件中输入api
## 项目简介

实现教案文件的上传、列表/详情查询、AI 解析全流程，满足以下能力：

- 上传 PDF / DOC / DOCX 教案（单文件最大 50MB）
- 持久化文件名、类型、大小、上传人、上传时间、解析状态
- 对已上传教案触发 AI 解析，生成标题、年级/学科、教学目标、关键词、摘要
- 保存解析结果、耗时、模型标识（Mock / DeepSeek）、失败原因

## 技术栈

| 类别 | 技术 |
|------|------|
| 语言 | Java 8 |
| 框架 | Spring Boot 2.6.13 |
| ORM | MyBatis-Plus 3.5.5 |
| 数据库 | MySQL 8.x |
| 文档 | Knife4j 4.4.0 |
| 文件解析 | Apache PDFBox、Apache POI |
| AI | Mock（默认）/ DeepSeek API（可选） |

## 快速启动

### 环境要求

- JDK 8+
- Maven 3.6+
- MySQL 8.x

### 1. 建库建表

```bash
mysql -u root -p < src/main/resources/db/schema.sql
```

### 2. 配置本地环境

复制配置模板并填写私有信息：

```bash
cd src/main/resources
copy application-local.yml.example application-local.yml
```

编辑 `application-local.yml`（**不会提交 Git**）：

```yaml
spring:
  datasource:
    username: root
    password: 你的MySQL密码

app:
  ai:
    provider: mock          # mock | deepseek
    deepseek:
      api-key: sk-你的key   # 使用 deepseek 时填写
```

> `application.yml` 通过 `spring.config.import` 自动加载 `application-local.yml`，并覆盖同名配置。

### 3. 启动服务

```bash
cd TeachingPlanUpload-backend
mvn spring-boot:run
```

启动成功后：

- 服务地址：`http://localhost:8080`
- Knife4j 文档：`http://localhost:8080/doc.html`（推荐在线自测）

## 接口一览

| # | 方法 | 路径 | 说明 |
|---|------|------|------|
| 1 | POST | `/api/files/upload` | 上传教案（multipart：`file` + `uploader`） |
| 2 | GET | `/api/files` | 分页列表（可选 `page`/`size`/`status`/`uploader`） |
| 3 | GET | `/api/files/{id}` | 文件详情 + 解析状态/结果 |
| 4 | POST | `/api/files/{id}/parse` | 触发 AI 解析 |

统一响应格式：

```json
{
  "code": 0,
  "message": "success",
  "data": { }
}
```

详细字段说明见 [docs/api.md](docs/api.md)。

## 数据库设计

建表脚本：`src/main/resources/db/schema.sql`

| 表名 | 说明 |
|------|------|
| `teaching_plan_file` | 教案文件（文件名、类型、大小、上传人、时间、状态、存储路径） |
| `teaching_plan_parse_result` | AI 解析结果（标题、年级、学科、目标、关键词、摘要、耗时、模型标识、失败原因） |

文件状态流转：`PENDING` → `PARSING` → `SUCCESS` / `FAILED`

## 项目结构

```
TeachingPlanUpload-backend/
├── src/main/java/com/yupi/teachingplanuploadbackend/
│   ├── controller/       # REST 接口（4 个）
│   ├── service/        # 业务逻辑
│   ├── mapper/         # MyBatis-Plus Mapper
│   ├── entity/         # 数据库实体
│   ├── dto/            # 请求/响应 VO
│   ├── enums/          # 文件类型、状态枚举
│   ├── ai/             # AI 解析模块
│   │   ├── MockTeachingPlanParser.java
│   │   ├── DocumentTextExtractor.java
│   │   └── deepseek/   # DeepSeek 实现（可选）
│   ├── config/         # MyBatis、Knife4j、异常处理、路径配置
│   ├── converter/      # 实体与 VO 转换
│   └── common/         # 统一响应、错误码
├── src/main/resources/
│   ├── application.yml
│   ├── application-local.yml.example
│   └── db/schema.sql
├── docs/
│   ├── api.md                  # 接口说明
│   └── knife4j-self-test.md    # Knife4j 自测步骤
└── uploads/                    # 本地文件存储（Git 忽略）
```

## 业务规则

| 规则 | 说明 |
|------|------|
| 支持格式 | PDF、DOC、DOCX |
| 文件大小 | 最大 50MB |
| 存储方式 | 本地 `uploads/{yyyyMMdd}/`，使用绝对路径避免 Tomcat 临时目录问题 |
| 解析模式 | 同步解析，Mock 默认开启 |
| 重复解析 | 允许，覆盖同一 `file_id` 的上次结果 |
| 解析中 | 状态为 `PARSING` 时不允许重复触发 |

## AI 解析说明

### Mock 模式（默认，无需 API Key）

- 根据文件名生成标题、年级、学科、教学目标、关键词、摘要
- `modelTag` 为 `mock-v1`
- 适合本地开发、面试演示

### DeepSeek 模式（可选）

1. 在 [DeepSeek 开放平台](https://platform.deepseek.com/) 申请 API Key
2. 在 `application-local.yml` 中配置：

```yaml
app:
  ai:
    provider: deepseek
    deepseek:
      api-key: sk-你的key
```

3. 重启服务，调用解析接口，`modelTag` 应为 `deepseek-chat`

DeepSeek 模式下会先用 PDFBox / POI 抽取文档文本，再调用 `chat/completions` 接口生成结构化 JSON。

## 自测说明

推荐使用 Knife4j 在线调试，步骤见 [docs/knife4j-self-test.md](docs/knife4j-self-test.md)。

自测清单：

- [ ] 上传 PDF / DOC / DOCX 成功
- [ ] 上传 TXT 等非法类型失败（`code=40001`）
- [ ] 文件列表分页、筛选正常
- [ ] 解析前详情 `parseResult` 为空
- [ ] 解析后返回标题、年级、学科、目标、关键词、摘要
- [ ] 解析结果写入数据库，`durationMs`、`modelTag` 有值
- [ ] 删除物理文件后解析失败，`failReason` 有记录

## 配置说明

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `server.port` | 8080 | 服务端口 |
| `app.upload.dir` | `./uploads` | 文件存储目录（自动转为绝对路径） |
| `app.ai.provider` | `mock` | AI 提供方：`mock` / `deepseek` |
| `app.ai.deepseek.model` | `deepseek-chat` | DeepSeek 模型名 |
| `app.ai.deepseek.max-content-chars` | 8000 | 送入模型的文本最大长度 |

敏感配置（MySQL 密码、API Key）请放在 `application-local.yml`，不要提交 Git。

## AI 工具使用说明

> 题目要求：说明用了哪些 AI 工具、让 AI 做了什么、人工检查并修改了什么。

### 使用的工具

- **Cursor IDE** + **Claude**（AI 编程助手）

### AI 辅助完成的内容

| 环节 | AI 做了什么 |
|------|-------------|
| 项目脚手架 | 补充 Maven 依赖、分层包结构、Spring Boot 配置 |
| 数据库设计 | 生成建表 SQL、Entity、Mapper、枚举类 |
| 接口实现 | 生成 Controller / Service / 统一响应体 / 全局异常处理 |
| AI 解析模块 | 设计 `TeachingPlanParser` 接口、Mock 实现、DeepSeek 接入 |
| 文档 | 生成 README、接口文档、Knife4j 自测说明 |
| 问题排查 | 协助定位上传路径、YAML 配置等运行时问题 |

### 人工检查与修改的内容

| 环节 | 人工做了什么 |
|------|-------------|
| 需求对齐 | 确认 4 个接口与题目要求一一对应，字段覆盖完整 |
| 上传校验 | 检查 50MB 限制、文件类型白名单、空文件处理 |
| 路径修复（修改） | 修复 `./uploads` 相对路径在 Tomcat 下写入失败的问题，改为绝对路径 + `Files.copy` |
| 解析逻辑（修改） | 校验状态流转（PENDING → PARSING → SUCCESS/FAILED）、失败时 `fail_reason` 落库 |
| 配置安全（修改） | 拆分 `application-local.yml` 存放密码和 API Key，加入 `.gitignore` |
| YAML 配置 | 修正错误的占位符 `${app.api-key}`，明确 Mock / DeepSeek 切换方式 |
| 文档 | 补充启动步骤、自测清单、AI 工具使用说明，确保命令可直接执行 |
| 联调自测 | 通过 Knife4j 实际上传、解析、验证数据库与本地文件 |

