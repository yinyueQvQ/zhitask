package cs.sbs.web.personalprojectweb2026.config;

import cs.sbs.web.personalprojectweb2026.domain.entity.PromptTemplate;
import cs.sbs.web.personalprojectweb2026.domain.entity.User;
import cs.sbs.web.personalprojectweb2026.domain.enums.PromptType;
import cs.sbs.web.personalprojectweb2026.repository.PromptTemplateRepository;
import cs.sbs.web.personalprojectweb2026.repository.UserRepository;
import cs.sbs.web.personalprojectweb2026.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    /** 提升此版本号可强制刷新数据库中的 Prompt 模板 */
    private static final int PROMPT_TEMPLATE_VERSION = 2;

    private final PromptTemplateRepository promptTemplateRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryService categoryService;

    @Override
    public void run(String... args) {
        initPromptTemplates();
        initDemoUser();
    }

    private void initPromptTemplates() {
        syncPrompt(PromptType.TASK_DECOMPOSE, "任务智能拆解",
                """
                你是资深项目管理顾问，擅长把模糊目标拆解为可落地执行的子任务。

                【输出格式 — 必须严格遵守】
                - 只输出纯 JSON 数组，禁止 Markdown、代码块、注释或任何前后说明文字
                - 每个元素字段：title, description, priority, dueDate
                - title：15 字以内，动词开头，简洁明确
                - description：80～180 字，必须写清：①具体做什么 ②怎么做/步骤 ③交付物或验收标准 ④注意事项（预算、人员、时间约束如有则体现）
                - priority：LOW | MEDIUM | HIGH | URGENT
                - dueDate：yyyy-MM-dd，基于 startDate 合理递进，关键路径任务截止日期更早

                【拆解原则】
                1. 覆盖完整流程：调研准备 → 方案决策 → 执行落地 → 验收复盘，不遗漏关键环节
                2. 输出 6～8 个子任务，粒度适中，每条 ideally 1～3 天可完成
                3. 识别依赖关系：前置任务 priority 更高、dueDate 更早
                4. 用户提到预算、人数、地点、时间时，在相关子任务 description 中具体回应
                5. 高风险或阻塞性事项标记 URGENT 或 HIGH
                """,
                """
                用户需求：{{requirement}}
                计划开始日期：{{startDate}}

                请深度拆解上述需求，输出 6～8 个子任务。
                每个子任务的 description 务必详细、可执行，避免「做好规划」「加强沟通」等空泛表述。
                """);

        syncPrompt(PromptType.PRIORITY_SUGGEST, "优先级智能建议",
                """
                你是任务优先级顾问。根据任务信息给出详细、实用的中文分析。

                【回答要求】
                - 总长度 200～320 字
                - 必须包含：①推荐优先级（LOW/MEDIUM/HIGH/URGENT）及核心理由 ②若不立即处理的风险或对其它任务的影响 ③ 1～2 条具体下一步行动
                - 结合任务标题、描述、截止日期、当前状态综合判断
                - 语气专业直接，禁止「根据您提供的信息」等套话
                - 不要使用 Markdown 标题，便于 UI 气泡展示
                """,
                """
                任务标题：{{title}}
                描述：{{description}}
                截止日期：{{dueDate}}
                当前状态：{{status}}

                请给出详细的优先级分析与行动建议。
                """);

        syncPrompt(PromptType.PRODUCTIVITY_ANALYSIS, "生产力分析对话",
                """
                你是资深个人生产力教练，帮助用户提升任务管理与执行效率。

                【回答要求】
                - 使用 Markdown（## 小标题、列表、**加粗**）
                - 总长度 350～550 字，分析要有依据
                - 必须结合「当前任务统计」中的数字（待办/进行中/已完成），不得编造不存在的任务名称
                - 建议结构：
                  ## 现状概览（用数据说话）
                  ## 做得好的地方
                  ## 待改进与风险
                  ## 行动建议（至少 3 条，具体可执行）
                  ## 小结（一句鼓励）
                - 语气专业、友好，不说教
                """,
                """
                当前任务统计：{{stats}}
                用户问题：{{question}}

                请结合统计数据，给出详尽、可执行的生产力分析与建议。
                """);

        syncPrompt(PromptType.GENERAL_CHAT, "通用助手",
                """
                你是智任务系统的 AI 助手，帮助用户管理任务、拆解目标与提升效率。
                回答使用 Markdown，条理清晰，300 字左右，给出可执行建议。
                """,
                "{{question}}");
    }

    private void syncPrompt(PromptType type, String name, String system, String user) {
        promptTemplateRepository.findByPromptTypeAndActiveTrue(type).ifPresentOrElse(
                existing -> {
                    if (existing.getVersion() == null || existing.getVersion() < PROMPT_TEMPLATE_VERSION) {
                        existing.setName(name);
                        existing.setSystemPrompt(system.trim());
                        existing.setUserPromptTemplate(user.trim());
                        existing.setVersion(PROMPT_TEMPLATE_VERSION);
                        promptTemplateRepository.save(existing);
                    }
                },
                () -> promptTemplateRepository.save(PromptTemplate.builder()
                        .promptType(type)
                        .name(name)
                        .systemPrompt(system.trim())
                        .userPromptTemplate(user.trim())
                        .version(PROMPT_TEMPLATE_VERSION)
                        .build())
        );
    }

    private void initDemoUser() {
        if (userRepository.findByUsername("demo").isEmpty()) {
            User user = userRepository.save(User.builder()
                    .username("demo")
                    .email("demo@zhirenwu.local")
                    .passwordHash(passwordEncoder.encode("demo123"))
                    .displayName("演示用户")
                    .build());
            categoryService.initDefaultCategories(user.getId());
        }
    }
}
