package com.lovestory.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lovestory.service.AiChatService;
import com.lovestory.service.simulator.SimulatorScene;
import com.lovestory.service.simulator.SimulatorSessionState;
import com.lovestory.service.simulator.SimulatorAiRoundResult;
import com.lovestory.vo.SimulatorMessageVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;

/**
 * 文件总结：
 * SimulatorChatService AI 返回解析鲁棒性测试，覆盖纯JSON、混合文本和异常场景。
 */
class SimulatorChatServiceImplTest {

    @Test
    void shouldScoreFirstThenReply() {
        AiChatService aiChatService = Mockito.mock(AiChatService.class);
        SimulatorScoreModelService scoreModelService = Mockito.mock(SimulatorScoreModelService.class);
        Mockito.when(scoreModelService.requestScoreSuggestion(any(), any())).thenReturn(8);
        Mockito.when(aiChatService.chat(any())).thenReturn("【回复】我听到了你的诚意。我们慢慢来。");

        SimulatorChatServiceImpl service = new SimulatorChatServiceImpl(aiChatService, scoreModelService, new ObjectMapper());
        SimulatorAiRoundResult result = service.chatRound(buildState(), "对不起");

        Assertions.assertTrue(result.getRoleReply().contains("我听到了你的诚意"));
        Assertions.assertEquals(8, result.getScoreSuggestion());
    }

    @Test
    void shouldClampScoreBeforeSetResult() {
        AiChatService aiChatService = Mockito.mock(AiChatService.class);
        SimulatorScoreModelService scoreModelService = Mockito.mock(SimulatorScoreModelService.class);
        Mockito.when(scoreModelService.requestScoreSuggestion(any(), any())).thenReturn(35);
        Mockito.when(aiChatService.chat(any())).thenReturn("【回复】我还没完全消气，但愿意听你继续说。");

        SimulatorChatServiceImpl service = new SimulatorChatServiceImpl(aiChatService, scoreModelService, new ObjectMapper());
        SimulatorAiRoundResult result = service.chatRound(buildState(), "你别生气");

        Assertions.assertEquals(20, result.getScoreSuggestion());
        Assertions.assertTrue(result.getRoleReply().contains("愿意听你继续说"));
    }

    @Test
    void shouldThrowWhenScoreMissing() {
        AiChatService aiChatService = Mockito.mock(AiChatService.class);
        SimulatorScoreModelService scoreModelService = Mockito.mock(SimulatorScoreModelService.class);
        Mockito.when(scoreModelService.requestScoreSuggestion(any(), any())).thenThrow(new RuntimeException("score missing"));

        SimulatorChatServiceImpl service = new SimulatorChatServiceImpl(aiChatService, scoreModelService, new ObjectMapper());
        Assertions.assertThrows(RuntimeException.class, () -> service.chatRound(buildState(), "测试"));
    }

    @Test
    void shouldParseJsonReplyContent() {
        AiChatService aiChatService = Mockito.mock(AiChatService.class);
        SimulatorScoreModelService scoreModelService = Mockito.mock(SimulatorScoreModelService.class);
        Mockito.when(scoreModelService.requestScoreSuggestion(any(), any())).thenReturn(-6);
        Mockito.when(aiChatService.chat(any())).thenReturn("{\"roleReply\":\"我需要时间\",\"nextHint\":\"先让我冷静\"}");

        SimulatorChatServiceImpl service = new SimulatorChatServiceImpl(aiChatService, scoreModelService, new ObjectMapper());
        SimulatorAiRoundResult result = service.chatRound(buildState(), "我理解你");

        Assertions.assertEquals("我需要时间", result.getRoleReply());
        Assertions.assertEquals("先让我冷静", result.getNextHint());
        Assertions.assertEquals(-6, result.getScoreSuggestion());
    }

    private SimulatorSessionState buildState() {
        SimulatorSessionState state = new SimulatorSessionState();
        state.setTargetGender("female");
        state.setTargetPersonality("gentle_sensitive");
        state.setTurn(1);
        state.setAffinity(0);
        state.setScene(new SimulatorScene(
                "scene_001",
                "沟通",
                "已读不回",
            "【你做了什么】你已读未回。",
            "【场景标题】已读不回引发误会",
                "你让我很难受",
                List.of("female", "male"),
                List.of("gentle_sensitive")
        ));
        state.setHistory(List.of(
                new SimulatorMessageVO("assistant", "你让我很难受"),
                new SimulatorMessageVO("user", "对不起，我来晚了")
        ));
        return state;
    }
}
