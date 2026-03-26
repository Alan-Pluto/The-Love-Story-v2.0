package com.lovestory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
/**
 * 文件总结：
 * 模拟器开局可选性格项。
 */
public class SimulatorPersonalityOptionVO {

    private Long personalityId;

    private String personalityName;

    private String gender;
}
