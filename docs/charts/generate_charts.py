"""
智任务 PPT 图表生成脚本
运行: python generate_charts.py
输出: ./output/ 目录下的 PNG 图片
"""

from __future__ import annotations

import os
from pathlib import Path

import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyBboxPatch, FancyArrowPatch, Circle, Ellipse
import numpy as np

# ── 全局样式 ──────────────────────────────────────────────
OUTPUT_DIR = Path(__file__).parent / "output"
COLORS = {
    "primary": "#1a237e",
    "accent": "#7c4dff",
    "light": "#e8eaf6",
    "mid": "#5c6bc0",
    "green": "#43a047",
    "orange": "#fb8c00",
    "red": "#e53935",
    "bg": "#fafafa",
    "box_client": "#e3f2fd",
    "box_backend": "#ede7f6",
    "box_data": "#e8f5e9",
    "box_llm": "#fff3e0",
    "text": "#212121",
    "subtext": "#616161",
}


def setup_style():
    plt.rcParams.update({
        "font.sans-serif": ["Microsoft YaHei", "SimHei", "DejaVu Sans"],
        "axes.unicode_minus": False,
        "figure.facecolor": "white",
        "axes.facecolor": "white",
    })


def save(fig, name: str, dpi: int = 150):
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    path = OUTPUT_DIR / name
    fig.savefig(path, dpi=dpi, bbox_inches="tight", facecolor="white")
    plt.close(fig)
    print(f"  [OK] {path.name}")


def draw_box(ax, x, y, w, h, text, color, fontsize=9, bold=False, subtext=None):
    box = FancyBboxPatch(
        (x, y), w, h,
        boxstyle="round,pad=0.02,rounding_size=0.08",
        facecolor=color, edgecolor=COLORS["primary"], linewidth=1.2,
    )
    ax.add_patch(box)
    weight = "bold" if bold else "normal"
    if subtext:
        ax.text(x + w / 2, y + h * 0.62, text, ha="center", va="center",
                fontsize=fontsize, fontweight=weight, color=COLORS["text"])
        ax.text(x + w / 2, y + h * 0.32, subtext, ha="center", va="center",
                fontsize=fontsize - 1, color=COLORS["subtext"])
    else:
        ax.text(x + w / 2, y + h / 2, text, ha="center", va="center",
                fontsize=fontsize, fontweight=weight, color=COLORS["text"])


def draw_arrow(ax, x1, y1, x2, y2, style="-|>", color="#455a64", lw=1.2):
    ax.annotate("", xy=(x2, y2), xytext=(x1, y1),
                arrowprops=dict(arrowstyle=style, color=color, lw=lw))


def draw_group(ax, x, y, w, h, label, color):
    rect = FancyBboxPatch(
        (x, y), w, h,
        boxstyle="round,pad=0.01,rounding_size=0.1",
        facecolor=color, edgecolor=COLORS["mid"], linewidth=1.5, alpha=0.35,
    )
    ax.add_patch(rect)
    ax.text(x + 0.15, y + h - 0.25, label, fontsize=10, fontweight="bold",
            color=COLORS["primary"], va="top")


# ── 图1：评分标准饼图 ─────────────────────────────────────
def chart_scoring_pie():
    labels = ["功能完整性\n25分", "AI深度集成\n20分", "架构代码\n20分",
              "文档演示\n15分", "数据库设计\n10分", "UI/UX\n10分"]
    sizes = [25, 20, 20, 15, 10, 10]
    colors = ["#1a237e", "#7c4dff", "#5c6bc0", "#7986cb", "#9fa8da", "#c5cae9"]

    fig, ax = plt.subplots(figsize=(10, 7))
    wedges, texts, autotexts = ax.pie(
        sizes, labels=labels, colors=colors, autopct="%1.0f%%",
        startangle=140, pctdistance=0.75, labeldistance=1.12,
        wedgeprops=dict(edgecolor="white", linewidth=2),
    )
    for t in autotexts:
        t.set_fontsize(11)
        t.set_fontweight("bold")
        t.set_color("white")
    for t in texts:
        t.set_fontsize(10)

    ax.set_title("课程项目评分标准（总分 100 + 额外加分 10）",
                 fontsize=14, fontweight="bold", color=COLORS["primary"], pad=16)
    fig.text(0.5, 0.02, "额外加分：外网部署 +5  |  Vector DB 等进阶技术 +5",
             ha="center", fontsize=9, color=COLORS["subtext"])
    save(fig, "01_scoring_pie.png")


# ── 图2：系统总体架构图 ───────────────────────────────────
def chart_system_architecture():
    fig, ax = plt.subplots(figsize=(14, 9))
    ax.set_xlim(0, 14)
    ax.set_ylim(0, 9)
    ax.axis("off")
    ax.set_title("智任务 — 系统总体架构图", fontsize=15, fontweight="bold",
                 color=COLORS["primary"], pad=12)

    draw_group(ax, 0.3, 5.8, 13.4, 2.8, "浏览器 / Vue3 前端", COLORS["box_client"])
    draw_box(ax, 0.8, 6.3, 3.5, 1.5, "任务管理看板", COLORS["box_client"])
    draw_box(ax, 5.0, 6.3, 3.8, 1.5, "ChatGPT 风格\n对话组件", COLORS["box_client"])
    draw_box(ax, 9.5, 6.3, 3.5, 1.5, "登录 / 注册", COLORS["box_client"])

    draw_group(ax, 0.3, 2.2, 13.4, 3.2, "Spring Boot 后端", COLORS["box_backend"])
    draw_box(ax, 0.6, 2.7, 2.2, 1.2, "JWT\n鉴权", COLORS["box_backend"], fontsize=8)
    draw_box(ax, 3.1, 2.7, 2.4, 1.2, "REST\nControllers", COLORS["box_backend"], fontsize=8)
    draw_box(ax, 5.8, 2.7, 2.4, 1.2, "Service\n业务层", COLORS["box_backend"], fontsize=8)
    draw_box(ax, 8.5, 2.7, 2.4, 1.2, "AI 服务\nPrompt模板", COLORS["box_backend"], fontsize=8)
    draw_box(ax, 11.2, 2.7, 2.2, 1.2, "JPA\nRepository", COLORS["box_backend"], fontsize=8)

    draw_group(ax, 0.3, 0.2, 6.5, 1.7, "数据层", COLORS["box_data"])
    draw_box(ax, 0.6, 0.5, 2.8, 1.0, "PostgreSQL / H2", COLORS["box_data"], fontsize=8)
    draw_box(ax, 3.7, 0.5, 3.0, 1.0, "tasks / users / chat", COLORS["box_data"], fontsize=8)

    draw_group(ax, 7.2, 0.2, 6.5, 1.7, "大语言模型", COLORS["box_llm"])
    draw_box(ax, 7.5, 0.5, 2.8, 1.0, "OpenAI 兼容 API", COLORS["box_llm"], fontsize=8)
    draw_box(ax, 10.6, 0.5, 2.8, 1.0, "Mock 降级模式", COLORS["box_llm"], fontsize=8)

    # 箭头
    draw_arrow(ax, 7.0, 5.8, 7.0, 5.4)
    ax.text(7.3, 5.55, "HTTPS + JWT / SSE", fontsize=8, color=COLORS["subtext"])
    draw_arrow(ax, 7.0, 2.2, 3.5, 1.7)
    draw_arrow(ax, 9.7, 2.7, 9.0, 1.7)
    draw_arrow(ax, 9.7, 2.2, 9.0, 1.7, color=COLORS["orange"])

    save(fig, "02_system_architecture.png")


# ── 图3：数据库 ER 图 ─────────────────────────────────────
def chart_er_diagram():
    fig, ax = plt.subplots(figsize=(14, 9))
    ax.set_xlim(0, 14)
    ax.set_ylim(0, 9)
    ax.axis("off")
    ax.set_title("智任务 — 数据库 ER 关系图", fontsize=15, fontweight="bold",
                 color=COLORS["primary"], pad=12)

    def entity(x, y, name, fields, color="#e8eaf6"):
        h = 0.35 + len(fields) * 0.28
        header = FancyBboxPatch((x, y), 3.2, 0.45,
                                boxstyle="round,pad=0.01,rounding_size=0.05",
                                facecolor=COLORS["primary"], edgecolor=COLORS["primary"])
        ax.add_patch(header)
        ax.text(x + 1.6, y + 0.22, name, ha="center", va="center",
                fontsize=9, fontweight="bold", color="white")
        body = FancyBboxPatch((x, y - h + 0.45), 3.2, h - 0.45,
                              boxstyle="round,pad=0.01,rounding_size=0.05",
                              facecolor=color, edgecolor=COLORS["mid"], linewidth=1)
        ax.add_patch(body)
        for i, f in enumerate(fields):
            ax.text(x + 0.15, y - 0.05 - i * 0.28, f, fontsize=7.5,
                    color=COLORS["text"], family="monospace")
        return x + 1.6, y, x + 1.6, y - h + 0.45

    entities = [
        (0.5, 7.5, "USERS", ["id  PK", "username  UK", "email  UK", "password_hash"]),
        (5.5, 7.5, "CATEGORIES", ["id  PK", "user_id  FK", "name", "color"]),
        (10.0, 7.5, "PROMPT_TEMPLATES", ["id  PK", "prompt_type  UK", "system_prompt", "version"]),
        (0.5, 4.0, "TASKS", ["id  PK", "user_id  FK", "parent_id  FK", "category_id  FK",
                              "title", "status", "priority", "due_date", "ai_suggested"]),
        (5.5, 4.0, "CHAT_SESSIONS", ["id  PK", "user_id  FK", "title"]),
        (10.0, 4.0, "CHAT_MESSAGES", ["id  PK", "session_id  FK", "role", "content"]),
    ]
    centers = {}
    for x, y, name, fields in entities:
        cx, top, _, bottom = entity(x, y, name, fields)
        centers[name] = (cx, top, bottom)

    relations = [
        ("USERS", "TASKS", "1:N 拥有"),
        ("USERS", "CATEGORIES", "1:N 拥有"),
        ("USERS", "CHAT_SESSIONS", "1:N 拥有"),
        ("CATEGORIES", "TASKS", "1:N 分类"),
        ("TASKS", "TASKS", "1:N 父子"),
        ("CHAT_SESSIONS", "CHAT_MESSAGES", "1:N 包含"),
    ]
    for a, b, label in relations:
        if a == b:
            cx, top, bottom = centers[a]
            ax.annotate("", xy=(cx + 1.8, (top + bottom) / 2),
                        xytext=(cx + 1.8, top - 0.3),
                        arrowprops=dict(arrowstyle="-|>", color=COLORS["accent"], lw=1))
            ax.text(cx + 2.1, (top + bottom) / 2, label, fontsize=7, color=COLORS["accent"])
        else:
            ax1, ay1 = centers[a][0], centers[a][2]
            ax2, ay2 = centers[b][0], centers[b][1]
            mid_y = (ay1 + ay2) / 2
            ax.plot([ax1, ax1, ax2, ax2], [ay1, mid_y, mid_y, ay2],
                    color=COLORS["mid"], lw=1, alpha=0.7)
            ax.text((ax1 + ax2) / 2, mid_y + 0.1, label, fontsize=7,
                    ha="center", color=COLORS["subtext"])

    save(fig, "03_er_diagram.png")


# ── 图4：AI 任务拆解流程图 ────────────────────────────────
def chart_ai_decompose_flow():
    fig, ax = plt.subplots(figsize=(14, 5))
    ax.set_xlim(0, 14)
    ax.set_ylim(0, 5)
    ax.axis("off")
    ax.set_title("AI 任务智能拆解 — 业务流程", fontsize=14, fontweight="bold",
                 color=COLORS["primary"], pad=10)

    steps = [
        (0.3, "用户输入\n模糊需求", COLORS["box_client"]),
        (2.5, "POST\n/api/ai/decompose", COLORS["box_backend"]),
        (4.7, "读取\nTASK_DECOMPOSE\n模板", COLORS["box_backend"]),
        (7.0, "渲染 Prompt\n注入变量", COLORS["box_backend"]),
        (9.2, "调用 LLM\nSpring AI", COLORS["box_llm"]),
        (11.4, "解析 JSON\n写入 tasks 表", COLORS["box_data"]),
    ]
    for i, (x, text, color) in enumerate(steps):
        draw_box(ax, x, 1.8, 1.8, 1.4, text, color, fontsize=8)
        if i < len(steps) - 1:
            draw_arrow(ax, x + 1.8, 2.5, steps[i + 1][0], 2.5)

    # 判断分支
    diamond_x, diamond_y = 9.2, 0.5
    diamond = mpatches.FancyBboxPatch(
        (diamond_x, diamond_y), 1.8, 0.9,
        boxstyle="round,pad=0.02", facecolor="#fff9c4",
        edgecolor=COLORS["orange"], linewidth=1.2,
    )
    ax.add_patch(diamond)
    ax.text(diamond_x + 0.9, diamond_y + 0.45, "返回纯 JSON?", ha="center", va="center", fontsize=8)
    draw_arrow(ax, 10.1, 1.8, 10.1, 1.4, color=COLORS["orange"])
    draw_box(ax, 11.4, 0.3, 1.8, 0.9, "Mock 降级", "#ffccbc", fontsize=8)
    ax.text(10.5, 0.15, "否", fontsize=8, color=COLORS["red"])
    ax.text(11.0, 3.5, "是 → 批量创建父子任务", fontsize=8, color=COLORS["green"])

    save(fig, "04_ai_decompose_flow.png")


# ── 图5：技术栈分层图 ─────────────────────────────────────
def chart_tech_stack():
    layers = [
        ("表现层", ["Vue 3 + TypeScript", "Vite + Pinia + Vue Router", "marked + DOMPurify"], "#e3f2fd"),
        ("应用层", ["Spring Boot 3.5", "Spring Security + JWT", "Spring AI + SSE"], "#ede7f6"),
        ("数据层", ["Spring Data JPA", "PostgreSQL 16", "H2 开发环境"], "#e8f5e9"),
        ("基础设施", ["Docker Compose", "Nginx 前端", "OpenAI 兼容 API"], "#fff3e0"),
    ]

    fig, ax = plt.subplots(figsize=(10, 8))
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 8)
    ax.axis("off")
    ax.set_title("智任务 — 技术栈分层", fontsize=14, fontweight="bold",
                 color=COLORS["primary"], pad=12)

    y = 6.8
    for name, items, color in layers:
        draw_group(ax, 1, y - 1.3, 8, 1.5, name, color)
        item_w = 7.6 / len(items)
        for i, item in enumerate(items):
            draw_box(ax, 1.2 + i * (item_w + 0.1), y - 1.1, item_w, 0.9, item, color, fontsize=8)
        if y > 1.5:
            draw_arrow(ax, 5, y - 1.35, 5, y - 1.65, color=COLORS["accent"])
        y -= 1.7

    save(fig, "05_tech_stack.png")


# ── 图6：DDD 分层架构 ─────────────────────────────────────
def chart_ddd_layers():
    fig, ax = plt.subplots(figsize=(10, 7))
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 7)
    ax.axis("off")
    ax.set_title("后端 DDD 分层架构", fontsize=14, fontweight="bold",
                 color=COLORS["primary"], pad=12)

    layers = [
        ("controller/", "接口适配、参数校验、统一 ApiResponse", "#e3f2fd"),
        ("service/", "业务编排（任务、认证、AI、对话）", "#ede7f6"),
        ("repository/", "JPA 数据访问", "#e8f5e9"),
        ("domain/", "实体、枚举（User, Task, Chat...）", "#fff3e0"),
    ]
    side = [
        ("dto/", "请求/响应对象", "#f3e5f5"),
        ("security/", "JWT、UserPrincipal", "#fce4ec"),
        ("config/", "Security、CORS、初始化", "#e0f2f1"),
        ("exception/", "BusinessException、全局处理", "#fff8e1"),
    ]

    y = 5.5
    for pkg, desc, color in layers:
        draw_box(ax, 1, y, 5.5, 0.9, f"{pkg}\n{desc}", color, fontsize=8)
        draw_arrow(ax, 3.75, y, 3.75, y - 0.35)
        y -= 1.3

    y2 = 5.5
    for pkg, desc, color in side:
        draw_box(ax, 7, y2, 2.5, 0.9, f"{pkg}\n{desc}", color, fontsize=7.5)
        y2 -= 1.3

    save(fig, "06_ddd_layers.png")


# ── 图7：项目生命周期时间轴 ───────────────────────────────
def chart_project_lifecycle():
    phases = [
        ("需求分析", ["选定主题：多智能体协作任务系统", "功能：拆解/优先级/生产力分析"]),
        ("设计", ["DDD 分层 + REST API", "ER 图 + 索引优化", "Prompt 模板化设计"]),
        ("开发", ["Spring Boot + JWT + Spring AI", "Vue3 对话组件 + 任务看板"]),
        ("部署", ["Docker Compose 一键启动", "可选 Render / Vercel"]),
        ("答辩", ["演示视频 + 架构图", "Prompt 工程报告"]),
    ]
    colors = ["#1a237e", "#3949ab", "#5c6bc0", "#7986cb", "#9fa8da"]

    fig, ax = plt.subplots(figsize=(14, 5))
    ax.set_xlim(0, 14)
    ax.set_ylim(0, 5)
    ax.axis("off")
    ax.set_title("智任务 — 项目全生命周期", fontsize=14, fontweight="bold",
                 color=COLORS["primary"], pad=12)

    ax.plot([0.8, 13.2], [2.5, 2.5], color=COLORS["mid"], lw=3, solid_capstyle="round")

    n = len(phases)
    for i, (phase, items) in enumerate(phases):
        x = 0.8 + i * (12.4 / (n - 1))
        circle = Circle((x, 2.5), 0.22, facecolor=colors[i], edgecolor="white", linewidth=2, zorder=5)
        ax.add_patch(circle)
        ax.text(x, 2.5, str(i + 1), ha="center", va="center", fontsize=9,
                fontweight="bold", color="white", zorder=6)
        ax.text(x, 3.1, phase, ha="center", fontsize=10, fontweight="bold", color=colors[i])
        box_y = 0.6 if i % 2 == 0 else 3.6
        draw_box(ax, x - 1.3, box_y, 2.6, 0.35 + len(items) * 0.35,
                 "\n".join(items), COLORS["light"], fontsize=7.5)
        line_y = 2.72 if box_y < 2.5 else 2.28
        ax.plot([x, x], [line_y, box_y + (1.5 if box_y > 2.5 else 0)], color=colors[i], lw=1, alpha=0.5)

    save(fig, "07_project_lifecycle.png")


# ── 图8：SSE 流式对话时序图 ──────────────────────────────
def chart_sse_sequence():
    participants = ["用户", "Vue 前端", "Spring Boot", "Prompt 模板库", "LLM API"]
    n = len(participants)
    x_positions = np.linspace(1, 13, n)

    fig, ax = plt.subplots(figsize=(14, 8))
    ax.set_xlim(0, 14)
    ax.set_ylim(0, 8)
    ax.axis("off")
    ax.set_title("SSE 流式对话 — 时序图", fontsize=14, fontweight="bold",
                 color=COLORS["primary"], pad=12)

    # 参与者头
    for i, (x, name) in enumerate(zip(x_positions, participants)):
        draw_box(ax, x - 0.7, 7.0, 1.4, 0.6, name, COLORS["box_client"], fontsize=8, bold=True)
        ax.plot([x, x], [0.5, 7.0], color=COLORS["mid"], lw=1, linestyle="--", alpha=0.5)

    messages = [
        (0, 1, 6.5, "输入生产力分析问题"),
        (1, 2, 6.0, "POST /api/ai/chat/stream (JWT)"),
        (2, 3, 5.5, "加载 PRODUCTIVITY_ANALYSIS"),
        (2, 2, 5.0, "注入 stats 统计数据"),
        (2, 4, 4.5, "流式请求"),
        (4, 2, 3.8, "chunk (循环)"),
        (2, 1, 3.3, "text/event-stream"),
        (1, 0, 2.8, "实时渲染 Markdown"),
        (2, 2, 2.2, "保存 chat_messages"),
    ]

    for src, dst, y, msg in messages:
        x1, x2 = x_positions[src], x_positions[dst]
        color = COLORS["primary"] if src != dst else COLORS["green"]
        if src == dst:
            ax.annotate("", xy=(x1 + 0.5, y), xytext=(x1, y),
                        arrowprops=dict(arrowstyle="-|>", color=color, lw=1))
            ax.plot([x1, x1 + 0.5, x1 + 0.5, x1], [y, y, y - 0.15, y - 0.15],
                    color=color, lw=1)
            ax.text(x1 + 0.7, y - 0.05, msg, fontsize=7.5, color=COLORS["text"])
        else:
            draw_arrow(ax, x1, y, x2, y, color=color)
            mid = (x1 + x2) / 2
            ax.text(mid, y + 0.12, msg, ha="center", fontsize=7.5, color=COLORS["text"])

    ax.text(7, 3.55, "← SSE 逐 token 推送循环 →", ha="center", fontsize=8,
            color=COLORS["accent"], style="italic")

    save(fig, "08_sse_sequence.png")


# ── 图9：三大 AI 能力雷达图 ───────────────────────────────
def chart_ai_capabilities_radar():
    categories = ["任务拆解", "优先级建议", "生产力对话", "Prompt工程", "流式输出", "Mock降级"]
    values = [95, 90, 92, 98, 95, 100]
    N = len(categories)
    angles = np.linspace(0, 2 * np.pi, N, endpoint=False).tolist()
    values_plot = values + [values[0]]
    angles_plot = angles + [angles[0]]

    fig, ax = plt.subplots(figsize=(8, 8), subplot_kw=dict(polar=True))
    ax.plot(angles_plot, values_plot, "o-", linewidth=2, color=COLORS["accent"])
    ax.fill(angles_plot, values_plot, alpha=0.25, color=COLORS["accent"])
    ax.set_xticks(angles)
    ax.set_xticklabels(categories, fontsize=10)
    ax.set_ylim(0, 100)
    ax.set_yticks([20, 40, 60, 80, 100])
    ax.set_title("智任务 — AI 能力覆盖", fontsize=14, fontweight="bold",
                 color=COLORS["primary"], pad=20)
    save(fig, "09_ai_capabilities_radar.png")


# ── 主入口 ────────────────────────────────────────────────
def main():
    setup_style()
    print(f"输出目录: {OUTPUT_DIR.resolve()}\n")
    chart_scoring_pie()
    chart_system_architecture()
    chart_er_diagram()
    chart_ai_decompose_flow()
    chart_tech_stack()
    chart_ddd_layers()
    chart_project_lifecycle()
    chart_sse_sequence()
    chart_ai_capabilities_radar()
    print(f"\n共生成 {len(list(OUTPUT_DIR.glob('*.png')))} 张图表。")


if __name__ == "__main__":
    main()
