package cs.sbs.web.personalprojectweb2026.dto.task;

import cs.sbs.web.personalprojectweb2026.domain.enums.TaskPriority;
import cs.sbs.web.personalprojectweb2026.domain.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskRequest {

    @NotBlank(message = "任务标题不能为空")
    @Size(max = 200, message = "标题不能超过 200 字")
    private String title;

    @Size(max = 5000, message = "描述过长")
    private String description;

    private Long parentId;
    private Long categoryId;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate dueDate;

    @Size(max = 64, message = "附件标识无效")
    private String attachmentFileId;
}
