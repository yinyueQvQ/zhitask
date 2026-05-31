# 智任务 — 项目说明

> 2026 春季 Web 应用程序开发 · 课程个人项目  
> 作者：yinyueQvQ  
> 课程要求原文见仓库根目录 [`README.md`](../README.md)

---

## 一句话介绍

**智任务** 是一个「带 AI 助手的个人任务管理网站**：你输入一句模糊需求（比如「帮我策划下周团建」），AI 自动拆成多条可执行子任务；还能让 AI 给优先级建议、像 ChatGPT 一样流式对话帮你复盘本周效率。

---

## 这个项目在解决什么问题？

日常任务管理工具（Todo List）通常要求你自己一条条填任务。但真实场景里，需求往往是**模糊的**：

- 「下周要交课程报告，帮我理一下该做什么」
- 「策划一次 5000 元预算的团建」
- 「我这周效率怎么样，该怎么改进？」

**智任务** 的做法是：把大语言模型嵌进任务系统里，让 AI 帮你**拆解、建议、复盘**，而不是只做一个普通的增删改查列表。

对应课程示例主题：**多智能体协作任务系统（Agentic Task Manager）**。

---

## 你能用它做什么？

| 功能 | 在哪用 | 说明 |
|------|--------|------|
| 注册 / 登录 | 登录页 | JWT 无状态鉴权，数据按用户隔离 |
| 工作台概览 | 概览 | 看待办 / 进行中 / 已完成数量，以及最近父任务 |
| 手动建任务 | 任务 → 新建 | 填标题、描述、优先级、分类，可上传附件 |
| **AI 一键拆解** | 任务 → AI 智能拆解 | 输入模糊需求，AI 生成父任务 + 4~6 条子任务并写入数据库 |
| 优先级建议 | 任务卡片 | 点「优先级建议」，AI 根据任务信息给出简短中文建议 |
| **AI 生产力教练** | AI 教练 | ChatGPT 风格对话，SSE 流式输出，Markdown 渲染 |
| 附件管理 | 新建任务时 | 支持 txt / 图片 / pdf / doc 等，本地存储 |
| **中英文切换** | 登录页 / 侧边栏 | 右上角「中 / EN」按钮，偏好保存在浏览器 localStorage |

---

## 界面长什么样？（三个主页面）

```
┌─────────────┬──────────────────────────────────────┐
│  智任务      │  【概览】统计卡片 + 最近任务           │
│             │  【任务】搜索 / 新建 / AI拆解 / 列表    │
│  📊 概览    │  【AI教练】流式对话 + Markdown 回复    │
│  ✅ 任务    │                                      │
│  🤖 AI教练  │                                      │
│             │                                      │
│  demo  退出  │                                      │
└─────────────┴──────────────────────────────────────┘
```

---

## AI 是怎么接进去的？（核心亮点）

1. **Prompt 不写死在代码里**  
   存在数据库表 `prompt_templates`，支持 `{{变量}}` 占位符，可在运行时渲染。

2. **三种 AI 能力**
   - `TASK_DECOMPOSE` — 任务智能拆解（输出 JSON 子任务列表）
   - `PRIORITY_SUGGEST` — 优先级建议
   - `PRODUCTIVITY_ANALYSIS` — 生产力教练对话

3. **SSE 流式输出**  
   `/api/ai/chat/stream` 使用 Server-Sent Events，前端逐字显示 AI 回复。

4. **Mock 降级模式**  
   默认 `AI_MOCK_ENABLED=true`，**没有 API Key 也能完整演示**（适合答辩 / 本地调试）。  
   接入真实模型时，配置 Key 并设 `AI_MOCK_ENABLED=false` 即可。

Prompt 设计迭代过程见 [`PROMPT_REPORT.md`](./PROMPT_REPORT.md)。

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 21 · Spring Boot 3.5 · Spring Security + JWT · Spring Data JPA · Spring AI |
| 前端 | Vue 3 · TypeScript · Vite · Pinia · Vue Router |
| 数据库 | H2 内存库（开发）/ PostgreSQL 16（Docker / 生产） |
| 部署 | Docker Compose 一键启动全栈 |

系统架构与 API 说明见 [`ARCHITECTURE.md`](./ARCHITECTURE.md)，数据库 ER 见 [`DATABASE.md`](./DATABASE.md)。

---

## 怎么跑起来？

### 环境

- JDK 21+
- Node.js 20+
- （可选）Docker Desktop

> **Windows 注意**：若 `mvnw.cmd` 报 `此时不应有 Files\Java\jdk-21""==""`，说明 `JAVA_HOME` 带了引号。先执行：
> ```powershell
> $env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
> ```

### 1. 启动后端

```powershell
cd D:\githubhomework\personal-project-yinyueQvQ
.\mvnw.cmd spring-boot:run
```

- API：http://localhost:8080  
- Swagger：http://localhost:8080/swagger-ui.html  
- 演示账号：**demo** / **demo123**

> 若报 `Port 8080 was already in use`，说明上次后端没关干净：
> ```powershell
> netstat -ano | findstr :8080
> taskkill /PID <PID> /F
> ```

### 2. 启动前端（新开一个终端）

```powershell
cd frontend
npm install
npm run dev
```

浏览器打开 http://localhost:5173 ，用 `demo / demo123` 登录。

### 3. Docker 一键启动（可选）

```powershell
docker compose up --build
```

- 前端：http://localhost  
- 后端：http://localhost:8080  

更详细的配置说明见 [`DEV_GUIDE.md`](./DEV_GUIDE.md)。

---

## 推荐体验流程（答辩 / 自测用）

1. 登录 `demo / demo123`
2. 进入 **任务** → 在「AI 智能拆解」输入：`帮我策划下周的团队团建活动，预算5000元` → 点 **一键拆解**
3. 回到任务列表，查看 AI 生成的父任务（带 `AI` 标签）
4. 点某任务的 **优先级建议**，看 AI 气泡提示
5. 进入 **AI 教练**，问：`我这周任务完成率怎么样？有什么改进建议？`（观察流式输出）
6. （可选）新建任务并上传附件，测试下载

---

## 项目目录速览

```
personal-project-yinyueQvQ/
├── src/main/java/.../     # Spring Boot 后端（controller / service / domain …）
├── frontend/              # Vue 3 前端
├── docs/
│   ├── PROJECT_README.md  ← 本文件（项目说明）
│   ├── ARCHITECTURE.md    # 架构图 & API
│   ├── PROMPT_REPORT.md   # Prompt 迭代报告
│   ├── DATABASE.md        # 数据库 ER 设计
│   └── DEV_GUIDE.md       # 开发指南
├── docker-compose.yml     # 全栈容器编排
└── README.md              # 课程作业要求（模板，非本项目说明）
```

---

## 相关文档索引

| 文档 | 内容 |
|------|------|
| [ARCHITECTURE.md](./ARCHITECTURE.md) | 系统架构图、分层设计、核心 API |
| [PROMPT_REPORT.md](./PROMPT_REPORT.md) | AI Prompt 设计与迭代过程 |
| [DATABASE.md](./DATABASE.md) | 表结构、ER 关系 |
| [DEV_GUIDE.md](./DEV_GUIDE.md) | 本地开发、环境变量、LLM 配置 |
| [../README.md](../README.md) | 课程评分标准与提交要求 |

---

## AI 辅助开发说明

本项目在 **Cursor** 辅助下完成架构设计与核心代码实现，人工负责需求对齐、功能验收与测试。  
预估 AI 辅助比例：**约 70% 代码生成 / 30% 人工审查与调整**。

---

## 演示视频 & 在线地址

| 项 | 状态 |
|----|------|
| 演示视频 | 待录制（录制后在此补充链接） |
| 在线部署 | 未部署（可选加分项，部署后在此补充 URL） |

---

## 常见问题

**Q：没有 OpenAI Key 能用吗？**  
A：可以。默认 Mock 模式会返回模板化但完整的 AI 回复，足够演示全流程。

**Q：AI 拆解的子任务在哪看？**  
A：后端会创建父任务 + 子任务；当前前端列表默认只展示父任务（`parentOnly`），子任务在数据库中已关联。后续可在 UI 中展开查看。

**Q：和根目录 README 有什么区别？**  
A：根目录 `README.md` 是**老师发的作业要求**；本文件是**我这个项目的说明书**，告诉你项目是什么、怎么用。
