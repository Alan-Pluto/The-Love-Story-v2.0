package com.lovestory.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminSmtpConfigUpdateRequest {

    @Email(message = "管理员邮箱格式不正确")
    @NotBlank(message = "管理员邮箱不能为空")
    private String adminEmail;

    @NotBlank(message = "SMTP主机不能为空")
    private String smtpHost;

    @NotNull(message = "SMTP端口不能为空")
    private Integer smtpPort;

    @NotBlank(message = "SMTP用户名不能为空")
    private String smtpUsername;

    @NotBlank(message = "SMTP密码不能为空")
    private String smtpPassword;

    private Boolean smtpSslEnable = Boolean.TRUE;

    private Boolean smtpStarttlsEnable = Boolean.FALSE;
}
