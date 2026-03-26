package com.lovestory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
/**
 * 文件总结：
 * 哄对象模拟器开局请求参数，包含对象性别和对象性格。
 */
public class SimulatorStartRequest {

    @NotBlank
    private String targetGender;

    @NotNull
    private Long targetPersonalityId;
}
