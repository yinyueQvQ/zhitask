package cs.sbs.web.personalprojectweb2026.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 64, message = "分类名称过长")
    private String name;

    @Size(max = 16, message = "颜色格式无效")
    private String color;
}
