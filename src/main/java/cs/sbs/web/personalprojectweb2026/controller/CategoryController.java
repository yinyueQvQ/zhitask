package cs.sbs.web.personalprojectweb2026.controller;

import cs.sbs.web.personalprojectweb2026.common.ApiResponse;
import cs.sbs.web.personalprojectweb2026.domain.entity.Category;
import cs.sbs.web.personalprojectweb2026.security.SecurityUtils;
import cs.sbs.web.personalprojectweb2026.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ApiResponse<List<Category>> list() {
        return ApiResponse.ok(categoryService.listByUser(SecurityUtils.currentUserId()));
    }
}
