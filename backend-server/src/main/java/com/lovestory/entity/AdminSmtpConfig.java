package com.lovestory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("admin_smtp_config")
public class AdminSmtpConfig {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("admin_user_id")
    private Long adminUserId;

    @TableField("admin_email")
    private String adminEmail;

    @TableField("smtp_host")
    private String smtpHost;

    @TableField("smtp_port")
    private Integer smtpPort;

    @TableField("smtp_username")
    private String smtpUsername;

    @TableField("smtp_password")
    private String smtpPassword;

    @TableField("smtp_ssl_enable")
    private Boolean smtpSslEnable;

    @TableField("smtp_starttls_enable")
    private Boolean smtpStarttlsEnable;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
