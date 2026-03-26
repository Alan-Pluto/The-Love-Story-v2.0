package com.lovestory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminSecurityAlertConfigVO {
    private Boolean alertEnabled;
    private String minRiskLevel;
    private Boolean configured;
}
