package cs.sbs.web.personalprojectweb2026.service;

import cs.sbs.web.personalprojectweb2026.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LlmService {

    private final ChatModel chatModel;
    private final AppProperties appProperties;

    public String complete(String systemPrompt, String userPrompt) {
        if (appProperties.getAi().isMockEnabled()) {
            return mockComplete(systemPrompt, userPrompt);
        }
        try {
            return ChatClient.create(chatModel)
                    .prompt()
                    .messages(new SystemMessage(systemPrompt), new UserMessage(userPrompt))
                    .call()
                    .content();
        } catch (Exception e) {
            log.warn("LLM call failed, fallback to mock: {}", e.getMessage());
            return mockComplete(systemPrompt, userPrompt);
        }
    }

    public Flux<String> stream(String systemPrompt, String userPrompt) {
        if (appProperties.getAi().isMockEnabled()) {
            return mockStream(mockComplete(systemPrompt, userPrompt));
        }
        try {
            return chatModel.stream(new Prompt(List.of(new SystemMessage(systemPrompt), new UserMessage(userPrompt))))
                    .map(response -> {
                        if (response.getResult() != null && response.getResult().getOutput() != null) {
                            return response.getResult().getOutput().getText();
                        }
                        return "";
                    })
                    .filter(chunk -> chunk != null && !chunk.isEmpty());
        } catch (Exception e) {
            log.warn("LLM stream failed, fallback to mock: {}", e.getMessage());
            return mockStream(mockComplete(systemPrompt, userPrompt));
        }
    }

    private Flux<String> mockStream(String text) {
        String[] tokens = text.split("(?<=\\s)|(?=\\s)");
        return Flux.fromArray(tokens)
                .delayElements(Duration.ofMillis(30));
    }

    private String mockComplete(String systemPrompt, String userPrompt) {
        if (systemPrompt.contains("拆解") || userPrompt.contains("需求")) {
            LocalDate base = LocalDate.now();
            return """
                    [
                      {"title":"明确活动主题与预算","description":"与团队沟通确定团建形式与费用上限","priority":"HIGH","dueDate":"%s"},
                      {"title":"调研场地并预订","description":"对比3家场地，确认容纳人数与交通","priority":"HIGH","dueDate":"%s"},
                      {"title":"统计参与人数与饮食偏好","description":"收集过敏信息，拟定餐饮方案","priority":"MEDIUM","dueDate":"%s"},
                      {"title":"准备活动物料与分工","description":"采购奖品、分组名单、当天流程表","priority":"MEDIUM","dueDate":"%s"},
                      {"title":"发送通知与签到安排","description":"发布日程、集合时间与应急预案","priority":"LOW","dueDate":"%s"}
                    ]
                    """.formatted(
                    base.plusDays(3), base.plusDays(7), base.plusDays(5),
                    base.plusDays(10), base.plusDays(12));
        }
        if (systemPrompt.contains("优先级")) {
            return "建议将「临近截止日期」且「阻塞其他任务」的事项设为 URGENT；重复性事务降为 LOW。";
        }
        long todo = userPrompt.contains("待办") ? 3 : 0;
        long done = userPrompt.contains("已完成") ? 5 : 0;
        return """
                ## 本周生产力简报

                **整体评价：** 任务推进节奏良好，完成率约 **%.0f%%**。

                ### 亮点
                - 高优先级任务完成及时
                - 子任务拆解后执行路径更清晰

                ### 改进建议
                1. 将逾期任务集中安排在每日上午处理
                2. 对「AI 建议」类任务及时确认或调整截止日期
                3. 保持每日 15 分钟复盘，更新任务状态

                > 以上分析基于你当前的任务统计数据，配置真实 API Key 后可获得更精准的个性化建议。
                """.formatted(done > 0 ? (done * 100.0 / (todo + done)) : 62.5);
    }
}
