package com.lovestory.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.dto.SiteAiChatRequest;
import com.lovestory.dto.SiteAiMessage;
import com.lovestory.service.AiChatService;
import com.lovestory.service.simulator.SimulatorSessionState;
import com.lovestory.vo.SimulatorMessageVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
/**
 * 文件总结：
 * 模拟器评分模型服务，负责评分请求构造、上下文组织与分数解析。
 */
public class SimulatorScoreModelService {

    private static final Pattern INT_PATTERN = Pattern.compile("-?\\d+");
    private static final Pattern SCORE_LABELED_PATTERN = Pattern.compile("(?i)(scoresuggestion|score|delta|得分|分数|本轮)[^\\-\\d]{0,12}(-?\\d+)");
    private static final int SCORE_MAX_TOKENS = 3;

    private final AiChatService aiChatService;
    private final ObjectMapper objectMapper;

    public SimulatorScoreModelService(AiChatService aiChatService, ObjectMapper objectMapper) {
        this.aiChatService = aiChatService;
        this.objectMapper = objectMapper;
    }

    public int requestScoreSuggestion(SimulatorSessionState state, String userMessage) {
        SiteAiChatRequest scoreRequest = new SiteAiChatRequest();
        scoreRequest.setHistory(buildHistoryForScore(state));
        scoreRequest.setMessage(userMessage);
        scoreRequest.setMaxTokens(SCORE_MAX_TOKENS);

        String raw = aiChatService.chat(scoreRequest);
        Integer score = extractScoreFromText(stripMarkdownFence(raw == null ? "" : raw));
        if (score == null) {
            throw new BusinessException("AI 未返回有效分数，请稍后重试");
        }
        return score;
    }

    private List<SiteAiMessage> buildHistoryForScore(SimulatorSessionState state) {
        List<SiteAiMessage> list = new ArrayList<>();
        String previousAssistantReply = resolvePreviousAssistantReply(state);
        String previousUserReply = resolvePreviousUserReply(state);
        List<Integer> scoreHistory = resolveScoreHistory(state);
        List<String> userHistory = resolveHistoricalUserMessages(state);
        String scoreHistoryText = joinScoreHistory(scoreHistory);
        int pairCount = Math.min(scoreHistory.size(), userHistory.size());
        boolean hasPreviousUserRound = pairCount > 0;

        list.add(buildMessage("system", buildScorePrompt(state, previousAssistantReply, previousUserReply, scoreHistoryText, hasPreviousUserRound)));

//        // 首轮无历史评分数据时不注入；其余轮次按 assistant(评分)+user(对应发言) 交替注入。
//        if (hasPreviousUserRound) {
//            for (int i = 0; i < pairCount; i++) {
//                list.add(buildMessage("assistant", String.valueOf(scoreHistory.get(i))));
//                list.add(buildMessage("user", userHistory.get(i)));
//            }
//        }
        return list;
    }

    private SiteAiMessage buildMessage(String role, String content) {
        SiteAiMessage msg = new SiteAiMessage();
        msg.setRole(role);
        msg.setContent(content);
        return msg;
    }

    private String buildScorePrompt(SimulatorSessionState state,
                                    String previousAssistantReply,
                                    String previousUserReply,
                                    String scoreHistoryText,
                                    boolean hasPreviousUserRound) {
        String scenePrompt = resolveSceneAiPrompt(state);
        String personalityPrompt = resolvePersonalityPrompt(state);
        String emotionIntensity = resolveEmotionIntensity(state);
        String assistantHistory = StringUtils.hasText(previousAssistantReply) ? previousAssistantReply : "无";
        String userHistory = StringUtils.hasText(previousUserReply) ? previousUserReply : "无";
        return "你是“恋爱互动评分系统”。你的任务是根据历史对话内容，评估“用户是否有效地在哄系统”。"
                + "【恋爱冲突场景】"
                + scenePrompt
                + "【当前轮次对话历史】"
                + "系统上一轮回复：" + assistantHistory
                + "；用户上一轮发言：" + userHistory
                + "【角色背景】"
                + "性别=" + (state == null ? "" : state.getTargetGender()) + "，性格=" + (state == null ? "" : state.getTargetPersonality()) + "。"
                + "【性格设定】"
                + personalityPrompt
                + "【情绪强度】"
                + emotionIntensity
                + "【评分强度调节（必须执行）】"
                + "根据当前好感度，调整评分严格程度："
                + "- 好感度 < -60（强负面）：严格评分，普通道歉不得给正分，必须有共情+行动承诺才可能加分\n"
                + "- 好感度处于 -60 ~ 60（中性区）：正常评分\n"
                + "- 好感度 > 60（缓和状态）：更容易加分，但单轮不得超过 +12\n"
                + "【强制判定步骤（必须执行，不得跳过）】"
                + "你必须先判断用户发言是否命中以下行为（逐条判断，并用于评分）："
                + "正向行为："
                + "1. 是否存在真诚道歉"
                + "2. 是否共情对方情绪"
                + "3. 是否给出合理解释"
                + "4. 是否表达在乎或给出承诺"
                + "负向行为："
                + "5. 是否敷衍（如“别生气了”）"
                + "6. 是否转移责任"
                + "7. 是否忽视对方情绪"
                + "8. 是否反过来指责对方"
                + "【评分计算规则（必须执行）】"
                + "- 每命中1个正向行为：+2 ~ +5"
                + "- 每命中1个负向行为：-3 ~ -6"
                + "- 至少必须应用1个加分或扣分项，禁止无依据评分"
                + "- 若同时存在正负行为，必须相互抵消后再给最终分"
                + "【评分锚点（必须严格参考）】"
                + "+15 ~ +20：明显优秀（强共情 + 真诚道歉 + 明确承诺）"
                + "+8 ~ +14：有效安抚（有共情 + 有态度）"
                + "+1 ~ +7：轻微安抚（有尝试但较弱）"
                + "0：无效沟通（未起到安抚作用）"
                + "-1 ~ -7：轻微负面（敷衍/轻微忽视）"
                + "-8 ~ -14：明显踩雷（讲道理/推责/无共情）"
                + "-15 ~ -20：严重伤害（指责/攻击/冷漠）"
                + "【情绪强度影响（必须执行）】"
                + "- 当情绪强度较高时：负向行为权重 ×1.5，正向行为权重 ×0.7"
                + "- 当情绪强度较低时：正向行为更容易生效"
                + "【对比评估（必须执行）】"
                + (hasPreviousUserRound
                ? "- 将当前用户发言与上一轮用户发言对比：若更好 → 适当加分；若更差 → 必须扣分"
                : "- 首轮无对比，跳过")
                + "【评分波动约束（必须执行）】"
                + "- 不允许连续两轮评分相同"
                + "- 若上一轮评分 ≥ 10，本轮默认不得 ≥ 10，除非明显更优"
                + "- 若评分变化小于3分，必须重新评估后调整"
                + "【评分约束】"
                + "- 常规评分范围：-15 ~ +15"
                + "- 仅在明显优秀或极差时使用 ±15 ~ ±20"
                + "【输出格式（必须严格遵守）】"
                + "只输出一个整数，例如：10"
                + "禁止解释、禁止复述用户原话、禁止输出任何非数字字符"
                + "【自检】"
                + "输出前检查："
                + "1. 是否命中了至少一个评分行为"
                + "2. 是否符合评分锚点区间"
                + "3. 是否满足波动约束"
                + "4. 最终结果必须为 -20 到 +20 的整数，否则必须修正";
    }

    private String resolvePreviousAssistantReply(SimulatorSessionState state) {
        List<SimulatorMessageVO> history = state == null || state.getHistory() == null ? List.of() : state.getHistory();
        for (int i = history.size() - 1; i >= 0; i--) {
            SimulatorMessageVO item = history.get(i);
            if (item != null && "assistant".equalsIgnoreCase(item.getRole()) && StringUtils.hasText(item.getContent())) {
                return item.getContent().trim();
            }
        }
        if (state != null && state.getScene() != null && StringUtils.hasText(state.getScene().getOpeningLine())) {
            return state.getScene().getOpeningLine().trim();
        }
        return "";
    }

    private String resolvePreviousUserReply(SimulatorSessionState state) {
        List<SimulatorMessageVO> history = state == null || state.getHistory() == null ? List.of() : state.getHistory();
        for (int i = history.size() - 1; i >= 0; i--) {
            SimulatorMessageVO item = history.get(i);
            if (item != null && "user".equalsIgnoreCase(item.getRole()) && StringUtils.hasText(item.getContent())) {
                return item.getContent().trim();
            }
        }
        return "";
    }

    private List<String> resolveHistoricalUserMessages(SimulatorSessionState state) {
        if (state == null || state.getHistory() == null || state.getHistory().isEmpty()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (SimulatorMessageVO item : state.getHistory()) {
            if (item == null || !"user".equalsIgnoreCase(item.getRole()) || !StringUtils.hasText(item.getContent())) {
                continue;
            }
            result.add(item.getContent().trim());
        }
        return result;
    }

    private List<Integer> resolveScoreHistory(SimulatorSessionState state) {
        if (state == null || state.getScoreHistory() == null || state.getScoreHistory().isEmpty()) {
            return List.of();
        }
        List<Integer> result = new ArrayList<>();
        for (Integer score : state.getScoreHistory()) {
            if (score == null || score < -20 || score > 20) {
                continue;
            }
            result.add(score);
        }
        return result;
    }

    private String joinScoreHistory(List<Integer> scoreHistory) {
        if (scoreHistory == null || scoreHistory.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < scoreHistory.size(); i++) {
            if (i > 0) {
                builder.append(",");
            }
            builder.append(scoreHistory.get(i));
        }
        return builder.toString();
    }

    private String resolveSceneAiPrompt(SimulatorSessionState state) {
        if (state == null || state.getScene() == null) {
            return "";
        }
        if (StringUtils.hasText(state.getScene().getAiSystemPrompt())) {
            return state.getScene().getAiSystemPrompt().trim();
        }
        return state.getScene().getTitle();
    }

    private String resolvePersonalityPrompt(SimulatorSessionState state) {
        if (state == null) {
            return "";
        }
        if (StringUtils.hasText(state.getTargetPersonalityPrompt())) {
            return state.getTargetPersonalityPrompt().trim();
        }
        return state.getTargetPersonality();
    }

    private String resolveEmotionIntensity(SimulatorSessionState state) {
        if (state == null || !StringUtils.hasText(state.getEmotionIntensity())) {
            return "medium";
        }
        return state.getEmotionIntensity().trim().toLowerCase();
    }

    private Integer extractScoreFromText(String text) {
        if (!StringUtils.hasText(text)) {
            return null;
        }

        String jsonPayload = extractJsonPayloadSafely(text);
        if (StringUtils.hasText(jsonPayload)) {
            try {
                JsonNode root = objectMapper.readTree(jsonPayload);
                Integer fromJson = firstInteger(root,
                        "scoreSuggestion", "score", "delta", "affinityDelta", "score_change");
                if (fromJson != null) {
                    return fromJson;
                }
            } catch (Exception ignored) {
                // ignore and continue to regex extraction
            }
        }

        Matcher labeled = SCORE_LABELED_PATTERN.matcher(text);
        if (labeled.find()) {
            try {
                return Integer.parseInt(labeled.group(2));
            } catch (NumberFormatException ignored) {
                // continue
            }
        }

        Matcher matcher = INT_PATTERN.matcher(text);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private Integer firstInteger(JsonNode root, String... fields) {
        if (root == null || fields == null) {
            return null;
        }
        for (String field : fields) {
            JsonNode value = root.findValue(field);
            if (value == null || value.isNull()) {
                continue;
            }
            Integer parsed = parseIntegerNode(value);
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    private Integer parseIntegerNode(JsonNode value) {
        if (value.isInt() || value.isLong()) {
            return value.intValue();
        }
        if (value.isFloat() || value.isDouble() || value.isBigDecimal()) {
            return (int) Math.round(value.asDouble());
        }
        if (value.isTextual()) {
            Matcher matcher = INT_PATTERN.matcher(value.asText(""));
            if (matcher.find()) {
                try {
                    return Integer.parseInt(matcher.group());
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private String extractJsonPayloadSafely(String text) {
        if (!StringUtils.hasText(text)) {
            return "";
        }

        String normalized = text.trim();
        if (normalized.startsWith("\"") && normalized.endsWith("\"")) {
            try {
                String unescaped = objectMapper.readValue(normalized, String.class);
                return extractJsonPayloadSafely(unescaped);
            } catch (Exception ignored) {
                return "";
            }
        }
        if (normalized.startsWith("{") && normalized.endsWith("}")) {
            return normalized;
        }

        int start = normalized.indexOf('{');
        int end = normalized.lastIndexOf('}');
        if (start < 0 || end <= start) {
            return "";
        }
        return normalized.substring(start, end + 1).trim();
    }

    private String stripMarkdownFence(String text) {
        if (!StringUtils.hasText(text)) {
            return "";
        }
        String normalized = text.trim();
        if (normalized.startsWith("```") && normalized.endsWith("```")) {
            String[] lines = normalized.split("\\r?\\n");
            if (lines.length >= 3) {
                return String.join("\n", List.of(lines).subList(1, lines.length - 1)).trim();
            }
        }
        return normalized;
    }
}
