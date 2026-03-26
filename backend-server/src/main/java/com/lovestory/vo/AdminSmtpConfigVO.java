package com.lovestory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminSmtpConfigVO {
    private String adminEmail;
    private String smtpHost;
    private Integer smtpPort;
    private String smtpUsername;
    private String smtpPassword;
    private Boolean smtpSslEnable;
    private Boolean smtpStarttlsEnable;
    private Boolean configured;
}
