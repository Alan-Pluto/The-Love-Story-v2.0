package com.lovestory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
/**
 * 文件总结：
 * 哄对象模拟器单轮对话请求参数，包含会话标识与用户输入。
 */
public class SimulatorTurnRequest {

    @NotBlank
    private String sessionId;

    @NotBlank
    @Size(max = 500)
    private String message;
}
