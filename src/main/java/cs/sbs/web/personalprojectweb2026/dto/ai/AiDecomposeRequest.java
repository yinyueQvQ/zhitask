package cs.sbs.web.personalprojectweb2026.dto.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AiDecomposeRequest {

    @NotBlank(message = "请描述你的任务需求")
    @Size(max = 2000, message = "需求描述过长")
    private String requirement;

    private LocalDate startDate;
    private Long categoryId;
}
