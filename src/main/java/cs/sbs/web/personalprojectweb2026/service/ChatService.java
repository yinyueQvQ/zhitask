package cs.sbs.web.personalprojectweb2026.service;

import cs.sbs.web.personalprojectweb2026.common.ErrorCode;
import cs.sbs.web.personalprojectweb2026.domain.entity.ChatMessage;
import cs.sbs.web.personalprojectweb2026.domain.entity.ChatSession;
import cs.sbs.web.personalprojectweb2026.domain.entity.PromptTemplate;
import cs.sbs.web.personalprojectweb2026.domain.enums.PromptType;
import cs.sbs.web.personalprojectweb2026.dto.ai.AiChatRequest;
import cs.sbs.web.personalprojectweb2026.exception.BusinessException;
import cs.sbs.web.personalprojectweb2026.repository.ChatMessageRepository;
import cs.sbs.web.personalprojectweb2026.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final PromptTemplateService promptTemplateService;
    private final LlmService llmService;
    private final AiTaskService aiTaskService;

    public List<ChatSession> listSessions(Long userId) {
        return chatSessionRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    public List<ChatMessage> getMessages(Long userId, Long sessionId) {
        verifySession(userId, sessionId);
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    @Transactional
    public ChatSession createSession(Long userId, String title) {
        return chatSessionRepository.save(ChatSession.builder()
                .userId(userId)
                .title(title)
                .build());
    }

    @Transactional
    public Flux<String> streamChat(Long userId, AiChatRequest request) {
        ChatSession session = resolveSession(userId, request.getSessionId(), request.getMessage());
        saveMessage(session.getId(), "user", request.getMessage());

        PromptTemplate template = promptTemplateService.getActive(PromptType.PRODUCTIVITY_ANALYSIS);
        String context = aiTaskService.buildProductivityContext(userId);
        String userPrompt = promptTemplateService.renderUserPrompt(template, Map.of(
                "stats", context,
                "question", request.getMessage()
        ));

        StringBuilder buffer = new StringBuilder();
        return llmService.stream(template.getSystemPrompt(), userPrompt)
                .doOnNext(buffer::append)
                .doOnComplete(() -> saveMessage(session.getId(), "assistant", buffer.toString()));
    }

    public String generateWeeklyReport(Long userId) {
        PromptTemplate template = promptTemplateService.getActive(PromptType.PRODUCTIVITY_ANALYSIS);
        String context = aiTaskService.buildProductivityContext(userId);
        String userPrompt = promptTemplateService.renderUserPrompt(template, Map.of(
                "stats", context,
                "question", "请根据当前任务统计数据，生成本周生产力周报：包含完成率分析、三项亮点、三项风险、三条下周可执行建议。使用 Markdown 格式。"
        ));
        return llmService.complete(template.getSystemPrompt(), userPrompt);
    }

    private ChatSession resolveSession(Long userId, Long sessionId, String firstMessage) {
        if (sessionId != null) {
            return verifySession(userId, sessionId);
        }
        String title = firstMessage.length() > 20 ? firstMessage.substring(0, 20) + "..." : firstMessage;
        return createSession(userId, title);
    }

    private ChatSession verifySession(Long userId, Long sessionId) {
        return chatSessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "会话不存在"));
    }

    private void saveMessage(Long sessionId, String role, String content) {
        chatMessageRepository.save(ChatMessage.builder()
                .sessionId(sessionId)
                .role(role)
                .content(content)
                .build());
    }
}
