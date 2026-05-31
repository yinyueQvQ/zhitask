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
                      {"title":"明确目标与约束","description":"梳理团建/项目的核心目标、参与人数、预算上限与时间窗口；与相关方确认期望成果，输出一页 Brief 作为后续决策依据。","priority":"HIGH","dueDate":"%s"},
                      {"title":"调研方案并比价","description":"至少对比 3 种可行方案（场地、活动形式、餐饮），列出费用明细与优缺点；重点关注交通、容纳人数与备选预案。","priority":"HIGH","dueDate":"%s"},
                      {"title":"确定方案并预订","description":"组织简短评审选定最终方案，完成场地/供应商预订，拿到确认函；同步锁定关键资源避免档期冲突。","priority":"URGENT","dueDate":"%s"},
                      {"title":"收集参与信息","description":"统计确认参加人数、饮食禁忌与特殊需求；建立名单与分组建议，为物料与餐饮定量提供数据。","priority":"MEDIUM","dueDate":"%s"},
                      {"title":"分工与物料准备","description":"制定当天流程表与责任人分工；采购奖品、物料、标识牌等，并做一次清单核对。","priority":"MEDIUM","dueDate":"%s"},
                      {"title":"发布通知与预案","description":"向全员发送时间、地点、着装与注意事项；准备签到表、应急联系人及雨天/缺席等备选方案。","priority":"MEDIUM","dueDate":"%s"},
                      {"title":"现场执行与记录","description":"按流程推进活动，指定专人拍照/记录亮点与问题；关注时间节点与预算实际支出。","priority":"HIGH","dueDate":"%s"},
                      {"title":"复盘与总结","description":"活动结束后 2 天内收集反馈，整理照片与费用决算；输出简短复盘报告供下次改进。","priority":"LOW","dueDate":"%s"}
                    ]
                    """.formatted(
                    base.plusDays(1), base.plusDays(3), base.plusDays(5), base.plusDays(4),
                    base.plusDays(7), base.plusDays(9), base.plusDays(10), base.plusDays(12));
        }
        if (systemPrompt.contains("优先级")) {
            return mockPrioritySuggest(userPrompt);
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

    /** Mock 模式：根据任务字段生成略有个性的优先级建议（非真实 LLM） */
    private String mockPrioritySuggest(String userPrompt) {
        String title = extractField(userPrompt, "任务标题");
        String dueDate = extractField(userPrompt, "截止日期");
        String status = extractField(userPrompt, "当前状态");

        if (title.contains("团建") || title.contains("策划")) {
            return "「" + title + "」涉及场地与预算，建议设为 **HIGH**。"
                    + "场地预订和预算确认应优先于物料采购。"
                    + (dueDate.contains("未设置") ? " 建议尽快补充截止日期。" : " 请在 " + dueDate + " 前完成关键节点。");
        }
        if ("TODO".equals(status) && !dueDate.contains("未设置")) {
            return "「" + title + "」尚未开始且已有截止日 " + dueDate + "，建议设为 **URGENT** 并立即拆出第一个可执行步骤。";
        }
        if ("DONE".equals(status)) {
            return "「" + title + "」已完成，无需调整优先级；可将精力转向其他待办。";
        }
        return "「" + title + "」建议设为 **MEDIUM**。"
                + "若该任务阻塞其他事项或临近截止，可升为 HIGH/URGENT；若为日常重复事务可降为 LOW。"
                + "（Mock 模式 · 配置 API Key 后获得真实 LLM 分析）";
    }

    private String extractField(String text, String label) {
        String prefix = label + "：";
        int start = text.indexOf(prefix);
        if (start < 0) {
            return "";
        }
        start += prefix.length();
        int end = text.indexOf('\n', start);
        return end < 0 ? text.substring(start).trim() : text.substring(start, end).trim();
    }
}
