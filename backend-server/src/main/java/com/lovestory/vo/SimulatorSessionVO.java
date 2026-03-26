package com.lovestory.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
/**
 * 文件总结：
 * 模拟器会话快照返回体，承载场景、回合、分数、结局与历史消息。
 */
public class SimulatorSessionVO {
    private String sessionId;
    private String targetGender;
    private Long targetPersonalityId;
    private String targetPersonality;
    private String targetPersonalityName;
    private String emotionIntensity;
    private String sceneTitle;
    private String sceneDescription;
    private int turn;
    private int maxTurn;
    private int remainingTurns;
    private int affinity;
    private String status;
    private String ending;
    private String openingLine;
    private List<SimulatorMessageVO> messages = new ArrayList<>();
}
