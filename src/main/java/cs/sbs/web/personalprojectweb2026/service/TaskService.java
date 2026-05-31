package cs.sbs.web.personalprojectweb2026.service;

import cs.sbs.web.personalprojectweb2026.common.ErrorCode;
import cs.sbs.web.personalprojectweb2026.common.PageResult;
import cs.sbs.web.personalprojectweb2026.domain.entity.Category;
import cs.sbs.web.personalprojectweb2026.domain.entity.Task;
import cs.sbs.web.personalprojectweb2026.domain.enums.TaskPriority;
import cs.sbs.web.personalprojectweb2026.domain.enums.TaskStatus;
import cs.sbs.web.personalprojectweb2026.dto.task.TaskRequest;
import cs.sbs.web.personalprojectweb2026.dto.task.TaskResponse;
import cs.sbs.web.personalprojectweb2026.exception.BusinessException;
import cs.sbs.web.personalprojectweb2026.repository.CategoryRepository;
import cs.sbs.web.personalprojectweb2026.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private static final Map<TaskPriority, Integer> PRIORITY_ORDER = Map.of(
            TaskPriority.URGENT, 0,
            TaskPriority.HIGH, 1,
            TaskPriority.MEDIUM, 2,
            TaskPriority.LOW, 3
    );

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public TaskResponse create(Long userId, TaskRequest request) {
        validateParent(userId, request.getParentId());
        validateCategory(userId, request.getCategoryId());
        validateAttachment(request.getAttachmentFileId());
        Task task = Task.builder()
                .userId(userId)
                .parentId(request.getParentId())
                .categoryId(request.getCategoryId())
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO)
                .priority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM)
                .dueDate(request.getDueDate())
                .attachmentFileId(request.getAttachmentFileId())
                .build();
        return toResponse(taskRepository.save(task), userId, false);
    }

    public TaskResponse getById(Long userId, Long id) {
        Task task = findOwned(userId, id);
        return toResponse(task, userId, true);
    }

    public PageResult<TaskResponse> search(Long userId, String keyword, TaskStatus status,
                                           Long categoryId, Boolean parentOnly, int page, int size) {
        Page<Task> result = taskRepository.search(userId, keyword, status, categoryId, parentOnly,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt")));
        Map<Long, String> categoryNames = loadCategoryNames(userId, result.getContent());
        boolean countSubtasks = Boolean.TRUE.equals(parentOnly);
        List<TaskResponse> content = result.getContent().stream()
                .map(t -> toResponse(t, categoryNames, countSubtasks ? userId : null))
                .toList();
        return PageResult.<TaskResponse>builder()
                .content(content)
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .page(page)
                .size(size)
                .build();
    }

    @Transactional
    public TaskResponse update(Long userId, Long id, TaskRequest request) {
        Task task = findOwned(userId, id);
        validateParent(userId, request.getParentId());
        validateCategory(userId, request.getCategoryId());
        if (request.getAttachmentFileId() != null) {
            validateAttachment(request.getAttachmentFileId());
            task.setAttachmentFileId(request.getAttachmentFileId());
        }
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getParentId() != null) {
            task.setParentId(request.getParentId());
        }
        if (request.getCategoryId() != null) {
            task.setCategoryId(request.getCategoryId());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        return toResponse(taskRepository.save(task), userId, true);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Task task = findOwned(userId, id);
        task.setDeleted(true);
        taskRepository.save(task);
        taskRepository.findByUserIdAndParentIdAndDeletedFalse(userId, id).forEach(child -> {
            child.setDeleted(true);
            taskRepository.save(child);
        });
    }

    @Transactional
    public TaskResponse createFromAi(Long userId, String title, String description,
                                     TaskPriority priority, java.time.LocalDate dueDate,
                                     Long categoryId, Long parentId) {
        TaskRequest req = new TaskRequest();
        req.setTitle(title);
        req.setDescription(description);
        req.setPriority(priority);
        req.setDueDate(dueDate);
        req.setCategoryId(categoryId);
        req.setParentId(parentId);
        Task task = Task.builder()
                .userId(userId)
                .parentId(parentId)
                .categoryId(categoryId)
                .title(title)
                .description(description)
                .priority(priority != null ? priority : TaskPriority.MEDIUM)
                .dueDate(dueDate)
                .aiSuggested(true)
                .build();
        return toResponse(taskRepository.save(task), userId, false);
    }

    public Map<String, Long> stats(Long userId) {
        LocalDate today = LocalDate.now();
        return Map.of(
                "todo", taskRepository.countByUserIdAndStatusAndDeletedFalse(userId, TaskStatus.TODO),
                "inProgress", taskRepository.countByUserIdAndStatusAndDeletedFalse(userId, TaskStatus.IN_PROGRESS),
                "done", taskRepository.countByUserIdAndStatusAndDeletedFalse(userId, TaskStatus.DONE),
                "overdue", taskRepository.countOverdue(userId, today, TaskStatus.DONE),
                "dueSoon", taskRepository.countDueSoon(userId, today, today.plusDays(3), TaskStatus.DONE)
        );
    }

    public Map<String, Long> priorityStats(Long userId) {
        return Map.of(
                "URGENT", taskRepository.countByUserIdAndPriorityAndDeletedFalse(userId, TaskPriority.URGENT),
                "HIGH", taskRepository.countByUserIdAndPriorityAndDeletedFalse(userId, TaskPriority.HIGH),
                "MEDIUM", taskRepository.countByUserIdAndPriorityAndDeletedFalse(userId, TaskPriority.MEDIUM),
                "LOW", taskRepository.countByUserIdAndPriorityAndDeletedFalse(userId, TaskPriority.LOW)
        );
    }

    @Transactional
    public int completeAllSubtasks(Long userId, Long parentId) {
        findOwned(userId, parentId);
        List<Task> subtasks = taskRepository.findByUserIdAndParentIdAndDeletedFalse(userId, parentId);
        int count = 0;
        for (Task sub : subtasks) {
            if (sub.getStatus() != TaskStatus.DONE) {
                sub.setStatus(TaskStatus.DONE);
                taskRepository.save(sub);
                count++;
            }
        }
        return count;
    }

    private Task findOwned(Long userId, Long id) {
        return taskRepository.findByIdAndUserIdAndDeletedFalse(id, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "任务不存在"));
    }

    private void validateParent(Long userId, Long parentId) {
        if (parentId != null) {
            findOwned(userId, parentId);
        }
    }

    private void validateCategory(Long userId, Long categoryId) {
        if (categoryId != null) {
            categoryRepository.findByIdAndUserId(categoryId, userId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "分类不存在"));
        }
    }

    private void validateAttachment(String fileId) {
        if (StringUtils.hasText(fileId) && !fileStorageService.exists(fileId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "附件不存在，请先上传文件");
        }
    }

    private TaskResponse toResponse(Task task, Long userId, boolean withSubtasks) {
        Map<Long, String> names = loadCategoryNames(userId, List.of(task));
        TaskResponse response = toResponse(task, names);
        if (withSubtasks) {
            List<TaskResponse> subs = taskRepository
                    .findByUserIdAndParentIdAndDeletedFalse(userId, task.getId())
                    .stream()
                    .sorted(Comparator
                            .comparing((Task t) -> PRIORITY_ORDER.getOrDefault(t.getPriority(), 99))
                            .thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder())))
                    .map(t -> toResponse(t, names))
                    .toList();
            response.setSubtasks(subs);
            response.setSubtaskCount(subs.size());
        }
        return response;
    }

    private TaskResponse toResponse(Task task, Map<Long, String> categoryNames) {
        return toResponse(task, categoryNames, null);
    }

    private TaskResponse toResponse(Task task, Map<Long, String> categoryNames, Long userIdForSubtaskCount) {
        TaskResponse response = TaskResponse.builder()
                .id(task.getId())
                .parentId(task.getParentId())
                .categoryId(task.getCategoryId())
                .categoryName(task.getCategoryId() != null ? categoryNames.get(task.getCategoryId()) : null)
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .aiSuggested(task.getAiSuggested())
                .attachmentFileId(task.getAttachmentFileId())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
        if (userIdForSubtaskCount != null && task.getParentId() == null) {
            response.setSubtaskCount((int) taskRepository.countByUserIdAndParentIdAndDeletedFalse(
                    userIdForSubtaskCount, task.getId()));
        }
        return response;
    }

    private Map<Long, String> loadCategoryNames(Long userId, List<Task> tasks) {
        return categoryRepository.findByUserIdOrderByNameAsc(userId).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
    }
}
