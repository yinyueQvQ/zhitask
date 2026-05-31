package cs.sbs.web.personalprojectweb2026.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cs.sbs.web.personalprojectweb2026.common.ErrorCode;
import cs.sbs.web.personalprojectweb2026.domain.entity.PromptTemplate;
import cs.sbs.web.personalprojectweb2026.domain.entity.Task;
import cs.sbs.web.personalprojectweb2026.domain.enums.PromptType;
import cs.sbs.web.personalprojectweb2026.domain.enums.TaskPriority;
import cs.sbs.web.personalprojectweb2026.dto.ai.AiDecomposeRequest;
import cs.sbs.web.personalprojectweb2026.dto.ai.SubTaskSuggestion;
import cs.sbs.web.personalprojectweb2026.dto.task.TaskResponse;
import cs.sbs.web.personalprojectweb2026.exception.BusinessException;
import cs.sbs.web.personalprojectweb2026.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AiTaskService {

    private final PromptTemplateService promptTemplateService;
    private final LlmService llmService;
    private final TaskService taskService;
    private final TaskRepository taskRepository;
    private final ObjectMapper objectMapper;

    private static final Pattern RELATIVE_DATE = Pattern.compile("\\+(\\d+)");

    @Transactional
    public List<TaskResponse> decomposeAndSave(Long userId, AiDecomposeRequest request) {
        PromptTemplate template = promptTemplateService.getActive(PromptType.TASK_DECOMPOSE);
        LocalDate start = request.getStartDate() != null ? request.getStartDate() : LocalDate.now();
        String userPrompt = promptTemplateService.renderUserPrompt(template, Map.of(
                "requirement", request.getRequirement(),
                "startDate", start.toString()
        ));
        String raw = llmService.complete(template.getSystemPrompt(), userPrompt);
        List<SubTaskSuggestion> suggestions = parseSubtasks(raw, start);

        Task parent = Task.builder()
                .userId(userId)
                .categoryId(request.getCategoryId())
                .title(extractParentTitle(request.getRequirement()))
                .description(request.getRequirement())
                .aiSuggested(true)
                .build();
        parent = taskRepository.save(parent);

        List<TaskResponse> created = new ArrayList<>();
        created.add(taskService.getById(userId, parent.getId()));
        for (SubTaskSuggestion s : suggestions) {
            created.add(taskService.createFromAi(userId, s.getTitle(), s.getDescription(),
                    s.getPriority(), s.getDueDate(), request.getCategoryId(), parent.getId()));
        }
        return created;
    }

    public String suggestPriority(Long userId, Long taskId) {
        Task task = taskRepository.findByIdAndUserIdAndDeletedFalse(taskId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "任务不存在"));
        PromptTemplate template = promptTemplateService.getActive(PromptType.PRIORITY_SUGGEST);
        String userPrompt = promptTemplateService.renderUserPrompt(template, Map.of(
                "title", task.getTitle(),
                "description", task.getDescription() != null ? task.getDescription() : "",
                "dueDate", task.getDueDate() != null ? task.getDueDate().toString() : "未设置",
                "status", task.getStatus().name()
        ));
        return llmService.complete(template.getSystemPrompt(), userPrompt);
    }

    public String buildProductivityContext(Long userId) {
        Map<String, Long> stats = taskService.stats(userId);
        return "待办: " + stats.get("todo") + ", 进行中: " + stats.get("inProgress")
                + ", 已完成: " + stats.get("done");
    }

    private List<SubTaskSuggestion> parseSubtasks(String raw, LocalDate start) {
        try {
            String json = extractJsonArray(raw);
            List<SubTaskSuggestion> list = objectMapper.readValue(json, new TypeReference<>() {});
            for (SubTaskSuggestion s : list) {
                if (s.getDueDate() == null) {
                    s.setDueDate(start.plusDays(7));
                }
            }
            return list;
        } catch (Exception e) {
            return List.of(
                    suggestion("梳理需求与目标", "明确范围与成功标准", TaskPriority.HIGH, start.plusDays(3)),
                    suggestion("制定执行计划", "拆分里程碑与负责人", TaskPriority.MEDIUM, start.plusDays(7)),
                    suggestion("复盘与归档", "总结经验并更新文档", TaskPriority.LOW, start.plusDays(14))
            );
        }
    }

    private String extractJsonArray(String raw) {
        int start = raw.indexOf('[');
        int end = raw.lastIndexOf(']');
        if (start >= 0 && end > start) {
            String json = raw.substring(start, end + 1);
            Matcher m = RELATIVE_DATE.matcher(json);
            StringBuffer sb = new StringBuffer();
            while (m.find()) {
                LocalDate d = LocalDate.now().plusDays(Long.parseLong(m.group(1)));
                m.appendReplacement(sb, d.toString());
            }
            m.appendTail(sb);
            return sb.toString().replace("\"dueDate\":\"+", "\"dueDate\":\"");
        }
        return raw;
    }

    private SubTaskSuggestion suggestion(String title, String desc, TaskPriority p, LocalDate due) {
        SubTaskSuggestion s = new SubTaskSuggestion();
        s.setTitle(title);
        s.setDescription(desc);
        s.setPriority(p);
        s.setDueDate(due);
        return s;
    }

    private String extractParentTitle(String requirement) {
        if (requirement.length() <= 30) {
            return requirement;
        }
        return requirement.substring(0, 27) + "...";
    }
}
