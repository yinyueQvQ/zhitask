package cs.sbs.web.personalprojectweb2026.controller;

import cs.sbs.web.personalprojectweb2026.common.ApiResponse;
import cs.sbs.web.personalprojectweb2026.common.PageResult;
import cs.sbs.web.personalprojectweb2026.domain.enums.TaskStatus;
import cs.sbs.web.personalprojectweb2026.dto.task.TaskRequest;
import cs.sbs.web.personalprojectweb2026.dto.task.TaskResponse;
import cs.sbs.web.personalprojectweb2026.security.SecurityUtils;
import cs.sbs.web.personalprojectweb2026.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ApiResponse<TaskResponse> create(@Valid @RequestBody TaskRequest request) {
        return ApiResponse.ok(taskService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/stats/overview")
    public ApiResponse<Map<String, Long>> stats() {
        return ApiResponse.ok(taskService.stats(SecurityUtils.currentUserId()));
    }

    @GetMapping("/stats/priority")
    public ApiResponse<Map<String, Long>> priorityStats() {
        return ApiResponse.ok(taskService.priorityStats(SecurityUtils.currentUserId()));
    }

    @PostMapping("/parent/{parentId}/complete-all")
    public ApiResponse<Integer> completeAllSubtasks(@PathVariable Long parentId) {
        int count = taskService.completeAllSubtasks(SecurityUtils.currentUserId(), parentId);
        return ApiResponse.ok("已标记 " + count + " 个子任务为完成", count);
    }

    @GetMapping("/{id}")
    public ApiResponse<TaskResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(taskService.getById(SecurityUtils.currentUserId(), id));
    }

    @GetMapping
    public ApiResponse<PageResult<TaskResponse>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean parentOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(taskService.search(
                SecurityUtils.currentUserId(), keyword, status, categoryId, parentOnly, page, size));
    }

    @PutMapping("/{id}")
    public ApiResponse<TaskResponse> update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return ApiResponse.ok(taskService.update(SecurityUtils.currentUserId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        taskService.delete(SecurityUtils.currentUserId(), id);
        return ApiResponse.ok("删除成功", null);
    }
}
