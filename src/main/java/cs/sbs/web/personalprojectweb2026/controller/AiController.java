package cs.sbs.web.personalprojectweb2026.controller;

import cs.sbs.web.personalprojectweb2026.common.ApiResponse;
import cs.sbs.web.personalprojectweb2026.domain.entity.ChatMessage;
import cs.sbs.web.personalprojectweb2026.domain.entity.ChatSession;
import cs.sbs.web.personalprojectweb2026.dto.ai.AiChatRequest;
import cs.sbs.web.personalprojectweb2026.dto.ai.AiDecomposeRequest;
import cs.sbs.web.personalprojectweb2026.dto.task.TaskResponse;
import cs.sbs.web.personalprojectweb2026.security.SecurityUtils;
import cs.sbs.web.personalprojectweb2026.service.AiTaskService;
import cs.sbs.web.personalprojectweb2026.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiTaskService aiTaskService;
    private final ChatService chatService;
    private final ExecutorService sseExecutor = Executors.newCachedThreadPool();

    @PostMapping("/decompose")
    public ApiResponse<List<TaskResponse>> decompose(@Valid @RequestBody AiDecomposeRequest request) {
        return ApiResponse.ok("AI 已拆解并创建任务", aiTaskService.decomposeAndSave(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/priority/{taskId}")
    public ApiResponse<String> suggestPriority(@PathVariable Long taskId) {
        return ApiResponse.ok(aiTaskService.suggestPriority(SecurityUtils.currentUserId(), taskId));
    }

    @GetMapping("/weekly-report")
    public ApiResponse<String> weeklyReport() {
        return ApiResponse.ok("AI 周报已生成", chatService.generateWeeklyReport(SecurityUtils.currentUserId()));
    }

    @GetMapping("/summarize/{parentId}")
    public ApiResponse<String> summarizeParent(@PathVariable Long parentId) {
        return ApiResponse.ok("进度总结已生成",
                aiTaskService.summarizeParent(SecurityUtils.currentUserId(), parentId));
    }

    @GetMapping("/chat/sessions")
    public ApiResponse<List<ChatSession>> sessions() {
        return ApiResponse.ok(chatService.listSessions(SecurityUtils.currentUserId()));
    }

    @GetMapping("/chat/sessions/{sessionId}/messages")
    public ApiResponse<List<ChatMessage>> messages(@PathVariable Long sessionId) {
        return ApiResponse.ok(chatService.getMessages(SecurityUtils.currentUserId(), sessionId));
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(@Valid @RequestBody AiChatRequest request) {
        Long userId = SecurityUtils.currentUserId();
        SecurityContext securityContext = SecurityContextHolder.getContext();
        SseEmitter emitter = new SseEmitter(120_000L);
        sseExecutor.execute(() -> {
            SecurityContextHolder.setContext(securityContext);
            try {
                chatService.streamChat(userId, request).subscribe(
                        chunk -> {
                            try {
                                emitter.send(SseEmitter.event().data(chunk));
                            } catch (IOException e) {
                                emitter.completeWithError(e);
                            }
                        },
                        err -> {
                            SecurityContextHolder.clearContext();
                            emitter.completeWithError(err);
                        },
                        () -> {
                            emitter.complete();
                            SecurityContextHolder.clearContext();
                        }
                );
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
                emitter.completeWithError(e);
            }
        });
        return emitter;
    }
}
