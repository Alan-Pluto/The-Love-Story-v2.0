package com.lovestory.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.dto.SimulatorStartRequest;
import com.lovestory.dto.SimulatorTurnRequest;
import com.lovestory.entity.AiPersonalityProfile;
import com.lovestory.service.ConflictSceneService;
import com.lovestory.service.SimulatorChatService;
import com.lovestory.service.SimulatorPersonalityService;
import com.lovestory.service.simulator.SimulatorAiRoundResult;
import com.lovestory.service.simulator.SimulatorScene;
import com.lovestory.vo.SimulatorSessionVO;
import com.lovestory.vo.SimulatorTurnVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;

/**
 * 文件总结：
 * SimulatorSessionService 会话流程、参数校验与限流关键路径测试。
 */
class SimulatorSessionServiceImplTest {

    private SimulatorSessionServiceImpl service;
    private Map<String, String> redisStore;
    private Map<String, Long> redisCounter;
    private SimulatorChatService simulatorChatService;
    private SimulatorPersonalityService simulatorPersonalityService;

    @BeforeEach
    void setUp() {
        StringRedisTemplate redisTemplate = Mockito.mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> valueOperations = Mockito.mock(ValueOperations.class);
        Mockito.when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        redisStore = new ConcurrentHashMap<>();
        redisCounter = new ConcurrentHashMap<>();

        Mockito.doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String value = invocation.getArgument(1);
            redisStore.put(key, value);
            return null;
        }).when(valueOperations).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));

        Mockito.when(valueOperations.get(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return redisStore.get(key);
        });

        Mockito.when(valueOperations.increment(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            long next = redisCounter.getOrDefault(key, 0L) + 1L;
            redisCounter.put(key, next);
            return next;
        });

        Mockito.when(redisTemplate.expire(anyString(), anyLong(), any(TimeUnit.class))).thenReturn(Boolean.TRUE);

        ConflictSceneService conflictSceneService = Mockito.mock(ConflictSceneService.class);
        Mockito.when(conflictSceneService.pickScene(anyString(), anyLong())).thenReturn(
            new SimulatorScene("1", "守时", "测试场景", "用户提示词", "AI提示词", "开场", List.of("female"), List.of("1"))
        );

        simulatorChatService = Mockito.mock(SimulatorChatService.class);
        SimulatorAiRoundResult aiRoundResult = new SimulatorAiRoundResult();
        aiRoundResult.setRoleReply("我听到了你的诚意。");
        aiRoundResult.setNextHint("继续说说你的具体计划。");
        aiRoundResult.setScoreSuggestion(8);
        Mockito.when(simulatorChatService.chatRound(any(), anyString())).thenReturn(aiRoundResult);

        simulatorPersonalityService = Mockito.mock(SimulatorPersonalityService.class);
        AiPersonalityProfile defaultProfile = new AiPersonalityProfile();
        defaultProfile.setId(1L);
        defaultProfile.setPersonalityName("温柔敏感型");
        defaultProfile.setGender("female");
        defaultProfile.setPersonalityPrompt("你是温柔敏感型人格。");
        defaultProfile.setEnabled(1);
        Mockito.when(simulatorPersonalityService.getEnabledProfile(anyString(), anyLong())).thenReturn(defaultProfile);

        service = new SimulatorSessionServiceImpl(
                redisTemplate,
                new ObjectMapper(),
                conflictSceneService,
            simulatorChatService,
            simulatorPersonalityService
        );
        ReflectionTestUtils.setField(service, "sessionTtlMinutes", 30L);
    }

    @Test
    void shouldStartAndTurnSuccessfully() {
        SimulatorStartRequest startRequest = new SimulatorStartRequest();
        startRequest.setTargetGender("female");
        startRequest.setTargetPersonalityId(1L);

        SimulatorSessionVO session = service.start(startRequest);
        Assertions.assertNotNull(session.getSessionId());
        Assertions.assertEquals(0, session.getAffinity());

        SimulatorTurnRequest turnRequest = new SimulatorTurnRequest();
        turnRequest.setSessionId(session.getSessionId());
        turnRequest.setMessage("对不起，我会改。");

        SimulatorTurnVO turn = service.turn(turnRequest, "127.0.0.1");
        Assertions.assertEquals(1, turn.getTurn());
        Assertions.assertEquals(8, turn.getAffinity());
        Assertions.assertTrue(turn.getDelta() <= 20 && turn.getDelta() >= -20);
    }

    @Test
    void shouldRejectInvalidPersonalityForGender() {
        Mockito.when(simulatorPersonalityService.getEnabledProfile(anyString(), anyLong())).thenReturn(null);

        SimulatorStartRequest startRequest = new SimulatorStartRequest();
        startRequest.setTargetGender("female");
        startRequest.setTargetPersonalityId(8L);

        Assertions.assertThrows(BusinessException.class, () -> service.start(startRequest));
    }

    @Test
    void shouldRejectWhenRateLimitExceeded() {
        SimulatorStartRequest startRequest = new SimulatorStartRequest();
        startRequest.setTargetGender("female");
        startRequest.setTargetPersonalityId(1L);
        SimulatorSessionVO session = service.start(startRequest);

        String rateKey = "ai:simulator:rate:127.0.0.1:" + session.getSessionId();
        redisCounter.put(rateKey, 20L);

        SimulatorTurnRequest turnRequest = new SimulatorTurnRequest();
        turnRequest.setSessionId(session.getSessionId());
        turnRequest.setMessage("我知道错了。");

        Assertions.assertThrows(BusinessException.class, () -> service.turn(turnRequest, "127.0.0.1"));
    }

    @Test
    void shouldRetryOnceWhenAiScoreMissingThenSucceed() {
        SimulatorAiRoundResult noScoreResult = new SimulatorAiRoundResult();
        noScoreResult.setRoleReply("我先听着。");
        noScoreResult.setNextHint("你继续。");
        noScoreResult.setScoreSuggestion(null);

        SimulatorAiRoundResult scoredResult = new SimulatorAiRoundResult();
        scoredResult.setRoleReply("好，我在听。");
        scoredResult.setNextHint("继续具体说。");
        scoredResult.setScoreSuggestion(6);

        Mockito.when(simulatorChatService.chatRound(any(), anyString()))
                .thenReturn(noScoreResult)
                .thenReturn(scoredResult);

        SimulatorStartRequest startRequest = new SimulatorStartRequest();
        startRequest.setTargetGender("female");
        startRequest.setTargetPersonalityId(1L);
        SimulatorSessionVO session = service.start(startRequest);

        SimulatorTurnRequest turnRequest = new SimulatorTurnRequest();
        turnRequest.setSessionId(session.getSessionId());
        turnRequest.setMessage("我知道这次是我不对");

        SimulatorTurnVO turn = service.turn(turnRequest, "127.0.0.1");
        Assertions.assertEquals(6, turn.getDelta());
        Assertions.assertEquals(6, turn.getAffinity());
        Mockito.verify(simulatorChatService, Mockito.times(2)).chatRound(any(), anyString());
    }

    @Test
    void shouldFailWhenAiScoreStillMissingAfterRetry() {
        SimulatorAiRoundResult noScoreResult = new SimulatorAiRoundResult();
        noScoreResult.setRoleReply("我先听着。");
        noScoreResult.setNextHint("你继续。");
        noScoreResult.setScoreSuggestion(null);
        Mockito.when(simulatorChatService.chatRound(any(), anyString())).thenReturn(noScoreResult);

        SimulatorStartRequest startRequest = new SimulatorStartRequest();
        startRequest.setTargetGender("female");
        startRequest.setTargetPersonalityId(1L);
        SimulatorSessionVO session = service.start(startRequest);

        SimulatorTurnRequest turnRequest = new SimulatorTurnRequest();
        turnRequest.setSessionId(session.getSessionId());
        turnRequest.setMessage("我知道这次是我不对");

        BusinessException ex = Assertions.assertThrows(BusinessException.class, () -> service.turn(turnRequest, "127.0.0.1"));
        Assertions.assertTrue(ex.getMessage().contains("评分"));
        Mockito.verify(simulatorChatService, Mockito.times(2)).chatRound(any(), anyString());
    }
}
