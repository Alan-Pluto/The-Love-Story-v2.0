package com.lovestory.mail;

import lombok.Data;

@Data
public class MailSendRequest {
    private String smtpHost;
    private Integer smtpPort;
    private String smtpUsername;
    private String smtpPassword;
    private Boolean smtpSslEnable;
    private Boolean smtpStarttlsEnable;
    private String from;
    private String[] to;
    private String subject;
    private String text;
}
