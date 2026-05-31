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
        saveIfAbsent(PromptType.TASK_DECOMPOSE, "任务智能拆解",
                """
                你是资深项目管理助手。根据用户的模糊需求，拆解为可执行的子任务列表。
                输出必须是纯 JSON 数组，不要包含 Markdown 代码块。每个元素字段：
                title(字符串), description(字符串), priority(LOW|MEDIUM|HIGH|URGENT),
                dueDate(ISO日期 yyyy-MM-dd，基于 startDate 合理推算)。
                """,
                """
                用户需求：{{requirement}}
                计划开始日期：{{startDate}}
                请拆解为 4-6 个子任务。
                """);

        saveIfAbsent(PromptType.PRIORITY_SUGGEST, "优先级智能建议",
                "你是任务优先级顾问。根据任务信息给出简洁的中文建议（不超过150字），说明应设为何种优先级及理由。",
                """
                任务标题：{{title}}
                描述：{{description}}
                截止日期：{{dueDate}}
                当前状态：{{status}}
                """);

        saveIfAbsent(PromptType.PRODUCTIVITY_ANALYSIS, "生产力分析对话",
                """
                你是个人生产力教练。根据用户任务统计数据回答问题，使用 Markdown 格式，
                给出可执行建议。语气专业、友好。不要编造不存在的具体任务名称。
                """,
                """
                当前任务统计：{{stats}}
                用户问题：{{question}}
                """);

        saveIfAbsent(PromptType.GENERAL_CHAT, "通用助手",
                "你是智任务系统的 AI 助手，帮助用户管理任务与提升效率。",
                "{{question}}");
    }

    private void saveIfAbsent(PromptType type, String name, String system, String user) {
        if (promptTemplateRepository.findByPromptTypeAndActiveTrue(type).isEmpty()) {
            promptTemplateRepository.save(PromptTemplate.builder()
                    .promptType(type)
                    .name(name)
                    .systemPrompt(system.trim())
                    .userPromptTemplate(user.trim())
                    .build());
        }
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
