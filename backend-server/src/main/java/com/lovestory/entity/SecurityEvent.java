package com.lovestory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("security_event")
public class SecurityEvent {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String eventType;

    private String riskLevel;

    private String source;

    private String requestMethod;

    private String requestUri;

    private String clientIp;

    @TableField("qq")
    private String qq;

    private String content;

    private String detail;

    private String userAgent;

    private LocalDateTime eventTime;
}
