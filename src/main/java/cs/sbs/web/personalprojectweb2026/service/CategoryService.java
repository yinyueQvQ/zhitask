package cs.sbs.web.personalprojectweb2026.service;

import cs.sbs.web.personalprojectweb2026.common.ErrorCode;
import cs.sbs.web.personalprojectweb2026.domain.entity.Category;
import cs.sbs.web.personalprojectweb2026.dto.category.CategoryRequest;
import cs.sbs.web.personalprojectweb2026.exception.BusinessException;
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
    public Category create(Long userId, CategoryRequest request) {
        categoryRepository.findByUserIdOrderByNameAsc(userId).stream()
                .filter(c -> c.getName().equalsIgnoreCase(request.getName().trim()))
                .findAny()
                .ifPresent(c -> {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "分类名称已存在");
                });
        return categoryRepository.save(Category.builder()
                .userId(userId)
                .name(request.getName().trim())
                .color(request.getColor() != null ? request.getColor() : "#3b82f6")
                .build());
    }

    @Transactional
    public Category update(Long userId, Long id, CategoryRequest request) {
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "分类不存在"));
        category.setName(request.getName().trim());
        if (request.getColor() != null) {
            category.setColor(request.getColor());
        }
        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "分类不存在"));
        categoryRepository.delete(category);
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
