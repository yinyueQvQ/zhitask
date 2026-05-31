package cs.sbs.web.personalprojectweb2026.controller;

import cs.sbs.web.personalprojectweb2026.common.ApiResponse;
import cs.sbs.web.personalprojectweb2026.domain.entity.PromptTemplate;
import cs.sbs.web.personalprojectweb2026.service.PromptTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prompts")
@RequiredArgsConstructor
public class PromptController {

    private final PromptTemplateService promptTemplateService;

    @GetMapping
    public ApiResponse<List<PromptTemplate>> list() {
        return ApiResponse.ok(promptTemplateService.listAll());
    }
}
