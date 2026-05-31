package cs.sbs.web.personalprojectweb2026.dto.ai;

import cs.sbs.web.personalprojectweb2026.domain.enums.TaskPriority;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SubTaskSuggestion {

    private String title;
    private String description;
    private TaskPriority priority;
    private LocalDate dueDate;
}
