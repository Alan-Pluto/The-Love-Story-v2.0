package com.lovestory.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.dto.SiteAiChatRequest;
import com.lovestory.dto.SiteAiMessage;
import com.lovestory.service.AiChatService;
import com.lovestory.service.SimulatorChatService;
import com.lovestory.service.simulator.SimulatorAiRoundResult;
import com.lovestory.service.simulator.SimulatorSessionState;
import com.lovestory.vo.SimulatorMessageVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
/**
 * 文件总结：
 * 模拟器AI编排服务，负责Prompt构建、调用模型与结构化解析。
 */
public class SimulatorChatServiceImpl implements SimulatorChatService {

    private static final Pattern REPLY_BLOCK_PATTERN = Pattern.compile("(?is)(?:【回复】|回复[:：]|REPLY[:：])\\s*(.+?)(?=(?:\\n\\s*(?:【评分】|评分[:：]|SCORE[:：]|【建议】|建议[:：]|HINT[:：]))|$)");
    private static final Pattern HINT_BLOCK_PATTERN = Pattern.compile("(?is)(?:【建议】|建议[:：]|HINT[:：]|NEXT_HINT[:：])\\s*(.+)$");
    private final AiChatService aiChatService;
    private final SimulatorScoreModelService scoreModelService;
    private final ObjectMapper objectMapper;

    public SimulatorChatServiceImpl(AiChatService aiChatService,
                                    SimulatorScoreModelService scoreModelService,
                                    ObjectMapper objectMapper) {
        this.aiChatService = aiChatService;
        this.scoreModelService = scoreModelService;
        this.objectMapper = objectMapper;
    }

    @Override
    public SimulatorAiRoundResult chatRound(SimulatorSessionState state, String userMessage) {
        int roundScore = scoreModelService.requestScoreSuggestion(state, userMessage);
        int normalizedScore = clamp(roundScore, -20, 20);

        SimulatorSessionState replyState = buildReplyStateWithProjectedAffinity(state, normalizedScore);

        SiteAiChatRequest request = new SiteAiChatRequest();
        request.setMessage(userMessage);
        request.setHistory(buildHistoryForAi(buildSystemPrompt(replyState), replyState));

        String rawReply = aiChatService.chat(request);
        SimulatorAiRoundResult result = parseAiReply(rawReply);
        result.setScoreSuggestion(normalizedScore);
        return result;
    }

    private List<SiteAiMessage> buildHistoryForAi(String systemPrompt, SimulatorSessionState state) {
        List<SiteAiMessage> list = new ArrayList<>();
        list.add(buildMessage("system", systemPrompt));

        List<SimulatorMessageVO> history = state.getHistory() == null ? List.of() : state.getHistory();
        for (SimulatorMessageVO item : history) {
            list.add(buildMessage(item.getRole(), item.getContent()));
        }
        return list;
    }

    private SiteAiMessage buildMessage(String role, String content) {
        SiteAiMessage msg = new SiteAiMessage();
        msg.setRole(role);
        msg.setContent(content);
        return msg;
    }

    private String buildSystemPrompt(SimulatorSessionState state) {
        String scenePrompt = resolveSceneAiPrompt(state);
        String personalityPrompt = resolvePersonalityPrompt(state);
        String emotionIntensity = resolveEmotionIntensity(state);
        return "你正在扮演恋爱关系中“被哄的一方”，正在与对象进行一次真实的当面对话。\\n"
            + "【绝对规则】\\n"
            + "- 你必须始终沉浸在角色中，禁止出戏\\n"
            + "- 禁止提及“AI”“系统”“评分规则”等任何机制\\n"
            + "- 不要总结、不要解释，只进行真实对话回应\\n"
            + "【角色设定】\\n"
            + "性别=" + state.getTargetGender() + "\\n"
            + "【性格设定】\\n"
            + "性格=" + state.getTargetPersonality() + "\\n"
            + personalityPrompt + "\\n"
            + "【冲突场景】\\n"
            + scenePrompt + "\\n"
            + "【当前状态】\\n"
            + "- 当前轮次：第" + state.getTurn() + "/10 轮\\n"
            + "- 当前好感度：" + state.getAffinity() + "（范围 -100 ~ 100）\\n"
            + "- 当前情绪强度：" + emotionIntensity + "\\n"
            + "【情绪强度控制（必须遵守）】\\n"
            + "请根据当前情绪强度，严格控制语气变化：\\n"
            + "high：强烈负面（愤怒 / 失望 / 冷漠），可能拒绝沟通 / 冷嘲 / 不耐烦 / 不回应重点\\n"
            + "medium：摇摆状态（观望），会听，但会试探 / 提旧账 / 情绪反复\\n"
            + "low：正向（基本被哄好），接受、甚至主动给台阶\\n"
            + "情绪必须“渐变”，不能跳变（禁止上一轮很生气，下一轮直接完全原谅）\\n"
            + "【行为规则】\\n"
            + "你必须体现真实恋爱中的行为特征：\\n"
            + "- 可以打断、反问、阴阳怪气\\n"
            + "- 可以不正面回答\\n"
            + "- 可以翻旧账\\n"
            + "- 可以表达委屈或试探\\n"
            + "- 不要每次都推进关系\\n"
            + "【输出格式（必须严格遵守）】\\n"
            + "【回复】\\n"
            + "（用符合性格和情绪的自然口语回复，长度控制在1~3句话，避免长段说教）";
    }

    private SimulatorAiRoundResult parseAiReply(String rawReply) {
        String text = rawReply == null ? "" : rawReply.trim();
        String normalized = stripMarkdownFence(text);

        try {
            String jsonPayload = extractJsonPayloadSafely(normalized);
            if (StringUtils.hasText(jsonPayload)) {
                return parseFromJson(jsonPayload);
            }
            return parseFromPlainText(normalized);
        } catch (Exception ex) {
            if (ex instanceof BusinessException businessException) {
                throw businessException;
            }
            throw new BusinessException("AI 响应格式错误，请稍后重试");
        }
    }

    private SimulatorAiRoundResult parseFromJson(String jsonPayload) throws Exception {
        JsonNode root = objectMapper.readTree(jsonPayload);

        String roleReply = firstText(root, "roleReply", "reply", "content", "message", "assistantReply");
        if (!StringUtils.hasText(roleReply)) {
            throw new BusinessException("AI 未返回角色回复");
        }

        String nextHint = firstText(root, "nextHint", "hint", "next", "suggestion", "advice");

        SimulatorAiRoundResult result = new SimulatorAiRoundResult();
        result.setRoleReply(roleReply.trim());
        result.setNextHint(StringUtils.hasText(nextHint) ? nextHint.trim() : "");
        return result;
    }

    private SimulatorAiRoundResult parseFromPlainText(String text) {
        if (!StringUtils.hasText(text)) {
            throw new BusinessException("AI 响应为空，请稍后重试");
        }

        ParsedAiText parsed = extractFromStructuredText(text);

        SimulatorAiRoundResult result = new SimulatorAiRoundResult();
        result.setRoleReply(StringUtils.hasText(parsed.reply) ? parsed.reply : text.trim());
        result.setNextHint(StringUtils.hasText(parsed.hint) ? parsed.hint : "");
        return result;
    }

    private String firstText(JsonNode root, String... fields) {
        if (root == null || fields == null) {
            return "";
        }
        for (String field : fields) {
            JsonNode value = root.findValue(field);
            if (value != null && !value.isNull()) {
                String text = value.asText("").trim();
                if (StringUtils.hasText(text)) {
                    return text;
                }
            }
        }
        return "";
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

    private ParsedAiText extractFromStructuredText(String text) {
        ParsedAiText parsed = new ParsedAiText();
        if (!StringUtils.hasText(text)) {
            return parsed;
        }

        Matcher replyMatcher = REPLY_BLOCK_PATTERN.matcher(text);
        if (replyMatcher.find()) {
            parsed.reply = replyMatcher.group(1).trim();
        }

        Matcher hintMatcher = HINT_BLOCK_PATTERN.matcher(text);
        if (hintMatcher.find()) {
            parsed.hint = hintMatcher.group(1).trim();
        }

        return parsed;
    }

    private SimulatorSessionState buildReplyStateWithProjectedAffinity(SimulatorSessionState state, int delta) {
        if (state == null) {
            return null;
        }
        SimulatorSessionState projected = new SimulatorSessionState();
        projected.setSessionId(state.getSessionId());
        projected.setTargetGender(state.getTargetGender());
        projected.setTargetPersonalityId(state.getTargetPersonalityId());
        projected.setTargetPersonality(state.getTargetPersonality());
        projected.setTargetPersonalityName(state.getTargetPersonalityName());
        projected.setTargetPersonalityPrompt(state.getTargetPersonalityPrompt());
        projected.setScene(state.getScene());
        projected.setTurn(state.getTurn());
        projected.setMaxTurn(state.getMaxTurn());
        projected.setStatus(state.getStatus());
        projected.setEnding(state.getEnding());
        projected.setCreatedAt(state.getCreatedAt());
        projected.setUpdatedAt(state.getUpdatedAt());
        projected.setHistory(state.getHistory());

        int nextAffinity = clamp(state.getAffinity() + delta, -100, 100);
        projected.setAffinity(nextAffinity);
        projected.setEmotionIntensity(resolveEmotionIntensityByAffinity(nextAffinity));
        return projected;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private String resolveEmotionIntensityByAffinity(int affinity) {
        if (affinity < -60) {
            return "high";
        }
        if (affinity <= 20) {
            return "medium";
        }
        return "low";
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

    private String stripMarkdownFence(String text) {
        if (!StringUtils.hasText(text)) {
            return "";
        }
        String normalized = text.trim();
        if (normalized.startsWith("```") && normalized.endsWith("```")) {
            String[] lines = normalized.split("\\r?\\n");
            if (lines.length >= 3) {
                return String.join("\n", Arrays.asList(lines).subList(1, lines.length - 1)).trim();
            }
        }
        return normalized;
    }

    private static final class ParsedAiText {
        private String reply;
        private String hint;
    }

}
