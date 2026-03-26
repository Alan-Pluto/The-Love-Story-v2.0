package com.lovestory.service.simulator;

import com.lovestory.vo.SimulatorMessageVO;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
/**
 * 文件总结：
 * 模拟器会话状态模型，用于Redis持久化和会话恢复。
 */
public class SimulatorSessionState {

    private String sessionId;
    private String targetGender;
    private Long targetPersonalityId;
    private String targetPersonality;
    private String targetPersonalityName;
    private String targetPersonalityPrompt;
    private String emotionIntensity;
    private SimulatorScene scene;
    private int turn;
    private int maxTurn;
    private int affinity;
    private Integer lastValidScore;
    private List<Integer> scoreHistory = new ArrayList<>();
    private String status;
    private String ending;
    private long createdAt;
    private long updatedAt;
    private List<SimulatorMessageVO> history = new ArrayList<>();
}
