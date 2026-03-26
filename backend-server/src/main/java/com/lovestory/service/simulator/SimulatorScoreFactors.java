package com.lovestory.service.simulator;

import lombok.Data;

@Data
/**
 * 文件总结：
 * 模拟器评分因子结构，供服务端按权重计算分数波动。
 */
public class SimulatorScoreFactors {

    private Double empathy;
    private Double accountability;
    private Double actionability;
    private Double tone;
    private Double offense;
}
