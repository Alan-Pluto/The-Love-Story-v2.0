package com.lovestory.vo;

import lombok.Data;

@Data
/**
 * 文件总结：
 * 模拟器单轮回复结构，包含角色回复、分值变化和终局状态。
 */
public class SimulatorTurnVO {
    private String sessionId;
    private int turn;
    private int maxTurn;
    private int remainingTurns;
    private int delta;
    private int affinity;
    private String status;
    private String ending;
    private String reply;
    private String nextHint;
}
