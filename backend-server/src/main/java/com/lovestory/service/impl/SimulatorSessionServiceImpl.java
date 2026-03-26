package com.lovestory.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.dto.SimulatorStartRequest;
import com.lovestory.dto.SimulatorTurnRequest;
import com.lovestory.service.ConflictSceneService;
import com.lovestory.service.SimulatorChatService;
import com.lovestory.service.SimulatorPersonalityService;
import com.lovestory.service.SimulatorSessionService;
import com.lovestory.service.simulator.SimulatorAiRoundResult;
import com.lovestory.service.simulator.SimulatorSessionState;
import com.lovestory.vo.SimulatorMessageVO;
import com.lovestory.vo.SimulatorSessionVO;
import com.lovestory.vo.SimulatorTurnVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
/**
 * 文件总结：
 * 哄对象模拟器会话服务，负责会话生命周期、分数边界与Redis持久化。
 */
public class SimulatorSessionServiceImpl implements SimulatorSessionService {

    private static final int INITIAL_AFFINITY = 0;
    private static final int MAX_AFFINITY = 100;
    private static final int MIN_AFFINITY = -100;
    private static final int MAX_TURN = 10;
    private static final int MIN_DELTA = -20;
    private static final int MAX_DELTA = 20;

    private static final String STATUS_ONGOING = "ONGOING";
    private static final String STATUS_FINISHED = "FINISHED";
    private static final String ENDING_NONE = "NONE";
    private static final String ENDING_HAPPY = "HAPPY";
    private static final String ENDING_BAD = "BAD";

    private static final String SESSION_KEY_PREFIX = "ai:simulator:session:";
    private static final String RATE_LIMIT_KEY_PREFIX = "ai:simulator:rate:";

    private static final int RATE_LIMIT_WINDOW_SECONDS = 60;
    private static final int RATE_LIMIT_MAX_REQUESTS = 20;
    private static final int CHAT_SCORE_RETRY_TIMES = 1;

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final ConflictSceneService conflictSceneService;
    private final SimulatorChatService simulatorChatService;
    private final SimulatorPersonalityService simulatorPersonalityService;

    @Value("${app.ai.simulator.session-ttl-minutes:30}")
    private long sessionTtlMinutes;

    public SimulatorSessionServiceImpl(StringRedisTemplate redisTemplate,
                                       ObjectMapper objectMapper,
                                       ConflictSceneService conflictSceneService,
                                       SimulatorChatService simulatorChatService,
                                       SimulatorPersonalityService simulatorPersonalityService) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.conflictSceneService = conflictSceneService;
        this.simulatorChatService = simulatorChatService;
        this.simulatorPersonalityService = simulatorPersonalityService;
    }

    @Override
    public SimulatorSessionVO start(SimulatorStartRequest request) {
        String gender = normalize(request.getTargetGender());
        Long personalityId = request.getTargetPersonalityId();
        var personalityProfile = validateStartOptions(gender, personalityId);

        long now = Instant.now().toEpochMilli();

        SimulatorSessionState state = new SimulatorSessionState();
        state.setSessionId(UUID.randomUUID().toString());
        state.setTargetGender(gender);
        state.setTargetPersonalityId(personalityProfile.getId());
        state.setTargetPersonality(personalityProfile.getPersonalityName());
        state.setTargetPersonalityName(personalityProfile.getPersonalityName());
        state.setTargetPersonalityPrompt(personalityProfile.getPersonalityPrompt());
        state.setScene(conflictSceneService.pickScene(gender, personalityProfile.getId()));
        if (state.getScene() == null) {
            throw new BusinessException("当前暂无可用冲突场景，请稍后重试");
        }
        state.setTurn(0);
        state.setMaxTurn(MAX_TURN);
        state.setAffinity(INITIAL_AFFINITY);
        state.setLastValidScore(0);
        state.setScoreHistory(new java.util.ArrayList<>());
        state.setEmotionIntensity(resolveEmotionIntensity(INITIAL_AFFINITY));
        state.setStatus(STATUS_ONGOING);
        state.setEnding(ENDING_NONE);
        state.setCreatedAt(now);
        state.setUpdatedAt(now);
        state.getHistory().add(new SimulatorMessageVO("assistant", state.getScene().getOpeningLine()));

        saveSession(state);
        return toSessionVO(state);
    }

    @Override
    public SimulatorTurnVO turn(SimulatorTurnRequest request, String clientIp) {
        String sessionId = normalizeSessionId(request.getSessionId());
        checkRateLimit(clientIp, sessionId);

        SimulatorSessionState state = requireSession(sessionId);
        if (STATUS_FINISHED.equals(state.getStatus())) {
            throw new BusinessException("本局已结束，请点击再来一局");
        }
        if (state.getTurn() >= MAX_TURN) {
            throw new BusinessException("对话轮次已达上限，请重新开始");
        }

        String userMessage = request.getMessage() == null ? "" : request.getMessage().trim();
        if (!StringUtils.hasText(userMessage)) {
            throw new BusinessException("消息内容不能为空");
        }

        state.setTurn(state.getTurn() + 1);
        SimulatorAiRoundResult aiRoundResult = chatRoundWithScoreRetry(state, userMessage);
        int delta = resolveDelta(aiRoundResult);
        state.setLastValidScore(delta);
        if (state.getScoreHistory() == null) {
            state.setScoreHistory(new java.util.ArrayList<>());
        }
        state.getScoreHistory().add(delta);
        state.setAffinity(clamp(state.getAffinity() + delta, MIN_AFFINITY, MAX_AFFINITY));
        state.setEmotionIntensity(resolveEmotionIntensity(state.getAffinity()));

        String reply = StringUtils.hasText(aiRoundResult.getRoleReply())
                ? aiRoundResult.getRoleReply().trim()
                : "我现在还是有点难受，你能再认真和我说说吗？";

        String nextHint = StringUtils.hasText(aiRoundResult.getNextHint())
                ? aiRoundResult.getNextHint().trim()
                : "你可以先表达理解，再告诉我你下一步的具体做法。";

        state.getHistory().add(new SimulatorMessageVO("user", userMessage));
        state.getHistory().add(new SimulatorMessageVO("assistant", reply));

        if (state.getAffinity() >= MAX_AFFINITY) {
            state.setStatus(STATUS_FINISHED);
            state.setEnding(ENDING_HAPPY);
        } else if (state.getAffinity() <= MIN_AFFINITY || state.getTurn() >= MAX_TURN) {
            state.setStatus(STATUS_FINISHED);
            state.setEnding(ENDING_BAD);
        }

        state.setUpdatedAt(Instant.now().toEpochMilli());
        saveSession(state);

        SimulatorTurnVO vo = new SimulatorTurnVO();
        vo.setSessionId(state.getSessionId());
        vo.setTurn(state.getTurn());
        vo.setMaxTurn(MAX_TURN);
        vo.setRemainingTurns(Math.max(0, MAX_TURN - state.getTurn()));
        vo.setDelta(delta);
        vo.setAffinity(state.getAffinity());
        vo.setStatus(state.getStatus());
        vo.setEnding(state.getEnding());
        vo.setReply(reply);
        vo.setNextHint(nextHint);
        return vo;
    }

    @Override
    public SimulatorSessionVO getSession(String sessionId) {
        SimulatorSessionState state = requireSession(normalizeSessionId(sessionId));
        return toSessionVO(state);
    }

    private int resolveDelta(SimulatorAiRoundResult aiRoundResult) {
        Integer scoreSuggestion = aiRoundResult.getScoreSuggestion();
        if (scoreSuggestion == null) {
            throw new BusinessException("评分模型未返回有效分数，请稍后重试");
        }
        return clamp(scoreSuggestion, MIN_DELTA, MAX_DELTA);
    }

    private SimulatorAiRoundResult chatRoundWithScoreRetry(SimulatorSessionState state, String userMessage) {
        BusinessException lastException = null;
        for (int attempt = 0; attempt <= CHAT_SCORE_RETRY_TIMES; attempt++) {
            try {
                SimulatorAiRoundResult result = simulatorChatService.chatRound(state, userMessage);
                if (result == null || result.getScoreSuggestion() == null) {
                    throw new BusinessException("评分模型未返回有效分数，请稍后重试");
                }
                return result;
            } catch (BusinessException ex) {
                lastException = ex;
                if (!shouldRetryForMissingScore(ex) || attempt >= CHAT_SCORE_RETRY_TIMES) {
                    throw ex;
                }
            }
        }
        throw lastException == null ? new BusinessException("评分模型未返回有效分数，请稍后重试") : lastException;
    }

    private boolean shouldRetryForMissingScore(BusinessException ex) {
        if (ex == null || !StringUtils.hasText(ex.getMessage())) {
            return false;
        }
        String msg = ex.getMessage();
        return msg.contains("评分") || msg.contains("分数") || msg.toLowerCase(Locale.ROOT).contains("score");
    }

    private void checkRateLimit(String clientIp, String sessionId) {
        String ip = StringUtils.hasText(clientIp) ? clientIp.trim() : "unknown";
        String key = RATE_LIMIT_KEY_PREFIX + ip + ":" + sessionId;

        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, RATE_LIMIT_WINDOW_SECONDS, TimeUnit.SECONDS);
        }

        if (count != null && count > RATE_LIMIT_MAX_REQUESTS) {
            throw new BusinessException("请求过于频繁，请稍后再试");
        }
    }

    private SimulatorSessionState requireSession(String sessionId) {
        String payload = redisTemplate.opsForValue().get(sessionKey(sessionId));
        if (!StringUtils.hasText(payload)) {
            throw new BusinessException("会话不存在或已过期，请重新开始");
        }

        try {
            SimulatorSessionState state = objectMapper.readValue(payload, SimulatorSessionState.class);
            if (state.getHistory() == null) {
                state.setHistory(new java.util.ArrayList<>());
            }
            if (state.getScoreHistory() == null) {
                state.setScoreHistory(new java.util.ArrayList<>());
            }
            return state;
        } catch (Exception ex) {
            throw new BusinessException("会话读取失败，请重新开始");
        }
    }

    private void saveSession(SimulatorSessionState state) {
        try {
            String payload = objectMapper.writeValueAsString(state);
            redisTemplate.opsForValue().set(sessionKey(state.getSessionId()), payload, sessionTtlMinutes, TimeUnit.MINUTES);
        } catch (JsonProcessingException ex) {
            throw new BusinessException("会话保存失败，请稍后重试");
        }
    }

    private com.lovestory.entity.AiPersonalityProfile validateStartOptions(String gender, Long personalityId) {
        if (!"female".equals(gender) && !"male".equals(gender)) {
            throw new BusinessException("对象性别参数不合法");
        }
        com.lovestory.entity.AiPersonalityProfile profile = simulatorPersonalityService.getEnabledProfile(gender, personalityId);
        if (profile == null) {
            throw new BusinessException("该性格不属于当前性别选项");
        }
        return profile;
    }

    private String resolveEmotionIntensity(int affinity) {
        if (affinity < -60) {
            return "high";
        }
        if (affinity <= 20) {
            return "medium";
        }
        return "low";
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeSessionId(String sessionId) {
        return sessionId == null ? "" : sessionId.trim();
    }

    private String sessionKey(String sessionId) {
        return SESSION_KEY_PREFIX + sessionId;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private SimulatorSessionVO toSessionVO(SimulatorSessionState state) {
        SimulatorSessionVO vo = new SimulatorSessionVO();
        vo.setSessionId(state.getSessionId());
        vo.setTargetGender(state.getTargetGender());
        vo.setTargetPersonalityId(state.getTargetPersonalityId());
        vo.setTargetPersonality(state.getTargetPersonality());
        vo.setTargetPersonalityName(state.getTargetPersonalityName());
        vo.setEmotionIntensity(state.getEmotionIntensity());
        vo.setSceneTitle(state.getScene() == null ? "" : state.getScene().getTitle());
        vo.setSceneDescription(state.getScene() == null ? "" : state.getScene().getUserViewPrompt());
        vo.setTurn(state.getTurn());
        vo.setMaxTurn(MAX_TURN);
        vo.setRemainingTurns(Math.max(0, MAX_TURN - state.getTurn()));
        vo.setAffinity(state.getAffinity());
        vo.setStatus(state.getStatus());
        vo.setEnding(state.getEnding());
        vo.setOpeningLine(state.getScene() == null ? "" : state.getScene().getOpeningLine());
        vo.setMessages(state.getHistory());
        return vo;
    }
}
