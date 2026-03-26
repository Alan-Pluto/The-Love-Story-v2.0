package com.lovestory.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SecurityEventVO {
    private Long id;
    private String eventType;
    private String riskLevel;
    private String source;
    private String requestMethod;
    private String requestUri;
    private String clientIp;
    private String qq;
    private String content;
    private String detail;
    private String userAgent;
    private LocalDateTime eventTime;
}
