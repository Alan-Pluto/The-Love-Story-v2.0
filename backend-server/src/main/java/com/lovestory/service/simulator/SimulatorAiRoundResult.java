package com.lovestory.service.simulator;

import lombok.Data;

@Data
/**
 * 文件总结：
 * 模拟器单轮AI编排结果，包含回复、引导与评分建议。
 */
public class SimulatorAiRoundResult {

    private String roleReply;
    private String nextHint;
    private Integer scoreSuggestion;
    private SimulatorScoreFactors scoreFactors;
}
