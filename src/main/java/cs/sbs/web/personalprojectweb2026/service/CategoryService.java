package cs.sbs.web.personalprojectweb2026.service;

import cs.sbs.web.personalprojectweb2026.domain.entity.Category;
import cs.sbs.web.personalprojectweb2026.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> listByUser(Long userId) {
        return categoryRepository.findByUserIdOrderByNameAsc(userId);
    }

    @Transactional
    public void initDefaultCategories(Long userId) {
        if (!categoryRepository.findByUserIdOrderByNameAsc(userId).isEmpty()) {
            return;
        }
        String[][] defaults = {
                {"工作", "#3b82f6"},
                {"学习", "#8b5cf6"},
                {"生活", "#10b981"},
                {"其他", "#6b7280"}
        };
        for (String[] d : defaults) {
            categoryRepository.save(Category.builder()
                    .userId(userId)
                    .name(d[0])
                    .color(d[1])
                    .build());
        }
    }
}
