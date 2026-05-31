# 智任务（ZhiTask）

> 2026 春季 Web 应用程序开发 · 课程个人项目  
> 作者：yinyueQvQ  
> 主题：**多智能体协作任务系统（Agentic Task Manager）**

[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/wYRiuCZ1)

---

## 一句话介绍

**智任务** 是一个带 AI 助手的个人任务管理 Web 应用：输入模糊需求（如「帮我策划下周团建」），AI 自动拆解为多条子任务；支持优先级建议、SSE 流式生产力教练对话，以及中英文界面切换。

---

## 在线访问

| 项 | 链接 |
|----|------|
| 演示视频 | https://www.bilibili.com/video/BV1QtVU6sENN/ |
| 在线部署（前端） | _待补充_ |
| 在线部署（后端 API） | _待补充_ |

> 本地演示账号：**demo** / **demo123**

---

## 核心功能

| 功能 | 说明 |
|------|------|
| 用户认证 | JWT 注册 / 登录，数据按用户隔离 |
| 任务管理 | CRUD、搜索、状态筛选、分类筛选、附件上传下载 |
| **分类管理** | 自定义分类名称与颜色，任务页按分类筛选 |
| **AI 一键拆解** | 模糊需求 → 父任务 + 6～8 条子任务（JSON 结构化入库） |
| **子任务详情** | 父任务列表 **双击** 进入，按优先级 URGENT→LOW 排序 |
| **子任务批量完成** | 一键将全部子任务标为已完成 |
| **AI 进度总结** | 针对父任务，根据子任务清单生成 Markdown 进度报告 |
| **优先级建议** | 针对单条任务，AI 给出详细分析与行动建议 |
| **工作台统计** | 待办/进行中/完成率、逾期与即将到期、优先级分布图 |
| **AI 周报** | 基于任务数据一键生成生产力分析（Markdown） |
| **AI 生产力教练** | ChatGPT 风格对话，SSE 流式 + Markdown 渲染 + 会话历史 |
| **逾期提醒** | 任务卡片高亮已逾期 / 3 天内到期 |
| **操作反馈** | 全局 Toast 提示拆解、删除、批量完成等结果 |
| Prompt 模板管理 | 存于数据库 `prompt_templates`，支持 `{{变量}}` 渲染 |
| 中英文切换 | 登录页 / 侧边栏「中 / EN」，偏好 localStorage 持久化 |
| Docker Compose | 一键启动 PostgreSQL + 后端 + 前端 |

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 21 · Spring Boot 3.5 · Spring Security + JWT · JPA · Spring AI |
| 前端 | Vue 3 · TypeScript · Vite · Pinia · Vue Router |
| 数据库 | H2（开发）/ PostgreSQL 16（Docker / 生产） |
| AI | DeepSeek（OpenAI 兼容 API）· Mock 降级模式 |

---

## 快速启动

### 环境要求

- JDK 21+
- Node.js 20+
- （可选）Docker Desktop

### 1. 后端

**真实 LLM（推荐，需配置 `.env`）：**

```powershell
cd D:\githubhomework\personal-project-yinyueQvQ
copy .env.example .env    # 编辑 .env 填入 API Key
.\run-with-ai.ps1
```

**Mock 模式（无需 API Key）：**

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
cd D:\githubhomework\personal-project-yinyueQvQ
.\mvnw.cmd spring-boot:run
```

- API：http://localhost:8080
- Swagger：http://localhost:8080/swagger-ui.html

> Windows 若报 `此时不应有 Files\Java\jdk-21""==""`，先执行：  
> `$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'`
>
> 若报 `Port 8080 was already in use`：  
> `netstat -ano | findstr :8080` → `taskkill /PID <PID> /F`

### 2. 前端（新开终端）

```powershell
cd D:\githubhomework\personal-project-yinyueQvQ\frontend
npm install
npm run dev
```

访问 http://localhost:5173 ，登录 `demo / demo123`。

### 3. Docker 一键启动

```powershell
docker compose up --build
```

- 前端：http://localhost
- 后端：http://localhost:8080

---

## 推荐演示流程

1. 登录 `demo / demo123`
2. **分类** → 新建「工作」「学习」等标签（可选）
3. **概览** → 查看统计卡片、优先级分布图 → 点 **生成 AI 周报**
4. **任务** → 选分类筛选 → AI 智能拆解团建需求 → **一键拆解**
5. 子任务页 → **AI 进度总结** → **全部标为完成**（观察 Toast 反馈）
6. 父任务列表注意 **逾期 / 即将到期** 高亮 → **双击** 进入子任务 → **优先级建议**
7. **AI 教练** → 快捷提问或自定义问题，观察 SSE 流式输出与会话历史
8. 切换 **中 / EN** 语言，重复 3～4 步展示 i18n

---

## 系统架构

```mermaid
flowchart LR
    Browser[Vue3 前端] -->|REST + JWT| API[Spring Boot API]
    Browser -->|SSE| AIStream[/api/ai/chat/stream]
    API --> DB[(H2 / PostgreSQL)]
    API --> Prompt[(prompt_templates)]
    API --> LLM[DeepSeek / Mock]
```

详细架构与 API 说明 → [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)

---

## 项目文档

| 文档 | 内容 |
|------|------|
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | 系统架构图、分层设计、核心 API |
| [`docs/PROMPT_REPORT.md`](docs/PROMPT_REPORT.md) | Prompt 工程迭代报告（**提交物**） |
| [`docs/DATABASE.md`](docs/DATABASE.md) | ER 图与表结构说明（**提交物**） |
| [`docs/DEV_GUIDE.md`](docs/DEV_GUIDE.md) | 开发指南、Mock / 真实 LLM 配置 |
| [`docs/COURSE_REQUIREMENTS.md`](docs/COURSE_REQUIREMENTS.md) | 课程作业要求与评分标准 |

---

## 目录结构

```
personal-project-yinyueQvQ/
├── README.md                 ← 本文件（项目说明，GitHub 首页）
├── run-with-ai.ps1           ← 读取 .env 启动后端
├── docker-compose.yml
├── src/main/java/.../        ← Spring Boot 后端
├── frontend/                 ← Vue 3 前端
└── docs/                     ← 架构 / Prompt / 数据库 / 课程要求
```

---

## AI 辅助开发说明

本项目使用 **Cursor** 辅助完成架构设计与核心代码实现，人工负责需求对齐、功能验收与测试。

**AI 辅助比例：约 70% 代码生成 / 30% 人工审查与调整**

---

## 提交物对照

| 提交物 | 位置 | 状态 |
|--------|------|------|
| 代码仓库 | 本 GitHub 仓库 | ✅ |
| 系统架构图 | `docs/ARCHITECTURE.md` | ✅ |
| Prompt 报告 | `docs/PROMPT_REPORT.md` | ✅ |
| ER / 数据库设计 | `docs/DATABASE.md` | ✅ |
| docker-compose | 根目录 | ✅ |
| README | 根目录 `README.md` | ✅ |
| 演示视频 | [B 站：web期末作业](https://www.bilibili.com/video/BV1QtVU6sENN/) | ✅ |
| 外网部署 | 见上方「在线访问」 | ⏳ 可选 |

**截止日期：2026 年 06 月 14 日 24:00**（以 GitHub 最后一次 Push 为准）

---

## 常见问题

**Q：没有 API Key 能用吗？**  
A：可以。Mock 模式（`AI_MOCK_ENABLED=true`）可演示完整流程；配置 Key 后使用 `run-with-ai.ps1` 切换真实模型。

**Q：子任务在哪看？**  
A：拆解后在父任务列表 **双击** 带「N 个子任务」标签的条目进入详情页。

**Q：`.env` 会提交到 Git 吗？**  
A：不会，已在 `.gitignore` 中忽略。请勿将 API Key 写入代码或提交记录。

---

## License

课程个人项目，仅供学习使用。
