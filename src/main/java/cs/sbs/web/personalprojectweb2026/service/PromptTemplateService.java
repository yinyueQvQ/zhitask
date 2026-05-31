package cs.sbs.web.personalprojectweb2026.service;

import cs.sbs.web.personalprojectweb2026.common.ErrorCode;
import cs.sbs.web.personalprojectweb2026.domain.entity.PromptTemplate;
import cs.sbs.web.personalprojectweb2026.domain.enums.PromptType;
import cs.sbs.web.personalprojectweb2026.exception.BusinessException;
import cs.sbs.web.personalprojectweb2026.repository.PromptTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PromptTemplateService {

    private final PromptTemplateRepository promptTemplateRepository;

    public PromptTemplate getActive(PromptType type) {
        return promptTemplateRepository.findByPromptTypeAndActiveTrue(type)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Prompt 模板未配置: " + type));
    }

    public String renderUserPrompt(PromptTemplate template, Map<String, Object> variables) {
        String rendered = template.getUserPromptTemplate();
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            rendered = rendered.replace(placeholder, value);
        }
        return rendered;
    }

    public List<PromptTemplate> listAll() {
        return promptTemplateRepository.findAll();
    }
}
