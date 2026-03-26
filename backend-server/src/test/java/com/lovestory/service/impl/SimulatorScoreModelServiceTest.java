package com.lovestory.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lovestory.dto.SiteAiChatRequest;
import com.lovestory.service.AiChatService;
import com.lovestory.service.simulator.SimulatorScene;
import com.lovestory.service.simulator.SimulatorSessionState;
import com.lovestory.vo.SimulatorMessageVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;

/**
 * 文件总结：
 * 评分模型服务测试，覆盖max_tokens覆盖与分数解析行为。
 */
class SimulatorScoreModelServiceTest {

    @Test
    void shouldUseScoreSpecificMaxTokensAndParseInteger() {
        AiChatService aiChatService = Mockito.mock(AiChatService.class);
        Mockito.when(aiChatService.chat(any())).thenReturn("-5");

        SimulatorScoreModelService service = new SimulatorScoreModelService(aiChatService, new ObjectMapper());
        int score = service.requestScoreSuggestion(buildState(), "我知道你委屈");

        Assertions.assertEquals(-5, score);

        ArgumentCaptor<SiteAiChatRequest> captor = ArgumentCaptor.forClass(SiteAiChatRequest.class);
        Mockito.verify(aiChatService).chat(captor.capture());
        SiteAiChatRequest request = captor.getValue();
        Assertions.assertEquals(3, request.getMaxTokens());
    }

    @Test
    void shouldBuildScoreHistoryWithPreviousValidScoreAndPreviousUser() {
        AiChatService aiChatService = Mockito.mock(AiChatService.class);
        Mockito.when(aiChatService.chat(any())).thenReturn("6");

        SimulatorScoreModelService service = new SimulatorScoreModelService(aiChatService, new ObjectMapper());
        SimulatorSessionState state = buildState();
        state.setScoreHistory(List.of(3, -4, 6));
        service.requestScoreSuggestion(state, "这一轮用户新发言");

        ArgumentCaptor<SiteAiChatRequest> captor = ArgumentCaptor.forClass(SiteAiChatRequest.class);
        Mockito.verify(aiChatService).chat(captor.capture());
        SiteAiChatRequest request = captor.getValue();

        Assertions.assertEquals(3, request.getHistory().size());
        Assertions.assertEquals("system", request.getHistory().get(0).getRole());
        Assertions.assertEquals("assistant", request.getHistory().get(1).getRole());
        Assertions.assertEquals("3", request.getHistory().get(1).getContent());
        Assertions.assertEquals("user", request.getHistory().get(2).getRole());
        Assertions.assertEquals("我真的很忙", request.getHistory().get(2).getContent());
    }

    @Test
    void shouldBuildAlternatingScoreAndUserHistory() {
        AiChatService aiChatService = Mockito.mock(AiChatService.class);
        Mockito.when(aiChatService.chat(any())).thenReturn("2");

        SimulatorScoreModelService service = new SimulatorScoreModelService(aiChatService, new ObjectMapper());
        SimulatorSessionState state = buildState();
        state.setHistory(List.of(
                new SimulatorMessageVO("assistant", "开场白"),
                new SimulatorMessageVO("user", "第一轮用户发言"),
                new SimulatorMessageVO("assistant", "第一轮AI回复"),
                new SimulatorMessageVO("user", "第二轮用户发言")
        ));
        state.setScoreHistory(List.of(5, -2));

        service.requestScoreSuggestion(state, "第三轮用户发言");

        ArgumentCaptor<SiteAiChatRequest> captor = ArgumentCaptor.forClass(SiteAiChatRequest.class);
        Mockito.verify(aiChatService).chat(captor.capture());
        SiteAiChatRequest request = captor.getValue();

        Assertions.assertEquals(5, request.getHistory().size());
        Assertions.assertEquals("system", request.getHistory().get(0).getRole());
        Assertions.assertEquals("assistant", request.getHistory().get(1).getRole());
        Assertions.assertEquals("5", request.getHistory().get(1).getContent());
        Assertions.assertEquals("user", request.getHistory().get(2).getRole());
        Assertions.assertEquals("第一轮用户发言", request.getHistory().get(2).getContent());
        Assertions.assertEquals("assistant", request.getHistory().get(3).getRole());
        Assertions.assertEquals("-2", request.getHistory().get(3).getContent());
        Assertions.assertEquals("user", request.getHistory().get(4).getRole());
        Assertions.assertEquals("第二轮用户发言", request.getHistory().get(4).getContent());
    }

    @Test
    void shouldNotInjectPlaceholderHistoryOnFirstRound() {
        AiChatService aiChatService = Mockito.mock(AiChatService.class);
        Mockito.when(aiChatService.chat(any())).thenReturn("0");

        SimulatorScoreModelService service = new SimulatorScoreModelService(aiChatService, new ObjectMapper());
        SimulatorSessionState state = buildFirstRoundState();
        state.setLastValidScore(null);
        state.setScoreHistory(List.of());
        service.requestScoreSuggestion(state, "对不起");

        ArgumentCaptor<SiteAiChatRequest> captor = ArgumentCaptor.forClass(SiteAiChatRequest.class);
        Mockito.verify(aiChatService).chat(captor.capture());
        SiteAiChatRequest request = captor.getValue();

        Assertions.assertEquals(1, request.getHistory().size());
        Assertions.assertEquals("system", request.getHistory().get(0).getRole());
    }

    private SimulatorSessionState buildState() {
        SimulatorSessionState state = new SimulatorSessionState();
        state.setTargetGender("female");
        state.setTargetPersonality("gentle_sensitive");
        state.setEmotionIntensity("medium");
        state.setScene(new SimulatorScene(
                "scene_001",
                "沟通",
                "已读不回",
                "【你做了什么】你已读未回。",
                "【场景标题】已读不回引发误会",
                "我需要的是被你听见，而不是被你打发。",
                List.of("female", "male"),
                List.of("gentle_sensitive")
        ));
        state.setHistory(List.of(
                new SimulatorMessageVO("assistant", "我需要的是被你听见，而不是被你打发。"),
                new SimulatorMessageVO("user", "我真的很忙")
        ));
        state.setScoreHistory(List.of(5));
        return state;
    }

    private SimulatorSessionState buildFirstRoundState() {
        SimulatorSessionState state = buildState();
        state.setHistory(List.of(
                new SimulatorMessageVO("assistant", "我需要的是被你听见，而不是被你打发。")
        ));
        return state;
    }
}
