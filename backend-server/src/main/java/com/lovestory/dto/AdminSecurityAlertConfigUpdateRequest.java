package com.lovestory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminSecurityAlertConfigUpdateRequest {

    @NotNull(message = "是否开启邮件提醒不能为空")
    private Boolean alertEnabled;

    @NotBlank(message = "最低提醒级别不能为空")
    private String minRiskLevel;
}
