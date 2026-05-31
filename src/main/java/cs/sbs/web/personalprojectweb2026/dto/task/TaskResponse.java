package cs.sbs.web.personalprojectweb2026.dto.task;

import cs.sbs.web.personalprojectweb2026.domain.enums.TaskPriority;
import cs.sbs.web.personalprojectweb2026.domain.enums.TaskStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class TaskResponse {

    private Long id;
    private Long parentId;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate dueDate;
    private Boolean aiSuggested;
    private String attachmentFileId;
    private Instant createdAt;
    private Instant updatedAt;
    private List<TaskResponse> subtasks;
    /** 子任务数量（仅父任务列表时有值） */
    private Integer subtaskCount;
}
