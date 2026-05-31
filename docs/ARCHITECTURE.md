# 智任务 — 系统架构说明

## 1. 项目概述

**智任务** 是基于作业要求实现的 **AI 多智能体协作任务管理系统**，技术栈：

| 层级 | 技术 |
|------|------|
| 后端 | Java 21、Spring Boot 3.5、Spring Security + JWT、Spring Data JPA、Spring AI |
| 数据库 | H2（开发）、PostgreSQL 16（生产 / Docker） |
| 前端 | Vue 3、TypeScript、Vite、Pinia、Vue Router |
| AI | Prompt 模板数据库化管理、SSE 流式对话、任务智能拆解 |

## 2. 架构图

```mermaid
flowchart TB
    subgraph Client["浏览器 / Vue3 前端"]
        UI[任务管理 UI]
        Chat[ChatGPT 风格对话组件]
    end

    subgraph Backend["Spring Boot 后端"]
        SEC[JWT 鉴权过滤器]
        CTRL[REST Controllers]
        SVC[Service 业务层]
        AI[AI 服务 / Prompt 模板]
        REPO[JPA Repository]
    end

    subgraph Data["数据层"]
        PG[(PostgreSQL / H2)]
        PT[(prompt_templates)]
        TK[(tasks / users / chat)]
    end

    subgraph LLM["大语言模型"]
        API[OpenAI 兼容 API]
        MOCK[Mock 降级模式]
    end

    UI -->|HTTPS + JWT| SEC
    Chat -->|SSE /api/ai/chat/stream| SEC
    SEC --> CTRL --> SVC --> REPO --> PG
    SVC --> AI
    AI --> PT
    AI -->|Spring AI| API
    AI -.->|无 Key 时| MOCK
```

## 3. 分层设计（DDD 风格）

```
controller/     → 接口适配、参数校验、统一响应 ApiResponse
service/        → 业务编排（任务、认证、AI、对话）
repository/     → 数据访问
domain/         → 实体、枚举
dto/            → 请求/响应对象
security/       → JWT、UserPrincipal
config/         → Security、CORS、数据初始化
exception/      → BusinessException、全局异常处理
```

## 4. 核心 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/register` | 注册 |
| POST | `/api/auth/login` | 登录 |
| GET/POST/PUT/DELETE | `/api/tasks` | 任务 CRUD |
| POST | `/api/ai/decompose` | AI 拆解需求为子任务 |
| GET | `/api/ai/priority/{id}` | AI 优先级建议 |
| POST | `/api/ai/chat/stream` | SSE 流式对话 |
| GET | `/api/prompts` | Prompt 模板列表 |
| POST | `/api/files` | 附件上传（本地存储） |
| GET | `/api/files/{fileId}` | 附件下载 |

## 5. AI 设计要点

1. **Prompt 不硬编码**：存储于 `prompt_templates` 表，支持 `{{变量}}` 占位符渲染。
2. **流式输出**：`/api/ai/chat/stream` 使用 `SseEmitter` + Reactor `Flux`。
3. **Mock 降级**：`AI_MOCK_ENABLED=true` 时无需 API Key 即可演示完整流程。

## 6. 部署

见根目录 `docker-compose.yml` 一键启动 PostgreSQL + 后端 + 前端 Nginx。

**AI 辅助开发说明**：本项目在 Cursor 辅助下完成架构设计与核心代码实现，人工负责需求对齐与验收测试。
