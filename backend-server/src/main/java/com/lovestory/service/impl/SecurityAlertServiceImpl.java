package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lovestory.config.SecurityAlertProperties;
import com.lovestory.entity.AdminSecurityAlertConfig;
import com.lovestory.entity.AdminSmtpConfig;
import com.lovestory.entity.AdminUser;
import com.lovestory.entity.SecurityEvent;
import com.lovestory.mail.MailSendRequest;
import com.lovestory.mapper.AdminSecurityAlertConfigMapper;
import com.lovestory.mapper.AdminSmtpConfigMapper;
import com.lovestory.mapper.AdminUserMapper;
import com.lovestory.service.MailSenderService;
import com.lovestory.service.SecurityAlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class SecurityAlertServiceImpl implements SecurityAlertService {

    private static final Logger log = LoggerFactory.getLogger(SecurityAlertServiceImpl.class);

    private final MailSenderService mailSenderService;
    private final SecurityAlertProperties securityAlertProperties;
    private final AdminSecurityAlertConfigMapper adminSecurityAlertConfigMapper;
    private final AdminSmtpConfigMapper adminSmtpConfigMapper;
    private final AdminUserMapper adminUserMapper;

    public SecurityAlertServiceImpl(MailSenderService mailSenderService,
                                    SecurityAlertProperties securityAlertProperties,
                                    AdminSecurityAlertConfigMapper adminSecurityAlertConfigMapper,
                                    AdminSmtpConfigMapper adminSmtpConfigMapper,
                                    AdminUserMapper adminUserMapper) {
        this.mailSenderService = mailSenderService;
        this.securityAlertProperties = securityAlertProperties;
        this.adminSecurityAlertConfigMapper = adminSecurityAlertConfigMapper;
        this.adminSmtpConfigMapper = adminSmtpConfigMapper;
        this.adminUserMapper = adminUserMapper;
    }

    @Override
    public void notifyIfMatched(SecurityEvent event) {
        if (event == null) {
            return;
        }
        AdminSecurityAlertConfig alertConfig = loadAlertConfig();
        if (!Boolean.TRUE.equals(alertConfig.getAlertEnabled())) {
            return;
        }
        if (!shouldAlert(event.getRiskLevel(), alertConfig.getMinRiskLevel())) {
            return;
        }

        try {
            AdminSmtpConfig smtpConfig = loadAdminSmtpConfig();
            String[] recipients = loadCoupleEmails();
            if (recipients.length == 0) {
                return;
            }

            MailSendRequest request = new MailSendRequest();
            request.setSmtpHost(smtpConfig.getSmtpHost());
            request.setSmtpPort(smtpConfig.getSmtpPort());
            request.setSmtpUsername(smtpConfig.getSmtpUsername());
            request.setSmtpPassword(smtpConfig.getSmtpPassword());
            request.setSmtpSslEnable(Boolean.TRUE.equals(smtpConfig.getSmtpSslEnable()));
            request.setSmtpStarttlsEnable(Boolean.TRUE.equals(smtpConfig.getSmtpStarttlsEnable()));
            request.setFrom(resolveFromAddress(smtpConfig));
            request.setTo(recipients);
            request.setSubject(buildSubject(event));
            request.setText(buildBody(event));
            mailSenderService.sendPlain(request);
        } catch (Exception ex) {
            log.warn("send security alert email failed: {}", ex.getMessage());
        }
    }

    private boolean shouldAlert(String eventRiskLevel, String minRiskLevel) {
        return riskRank(eventRiskLevel) >= riskRank(minRiskLevel);
    }

    private int riskRank(String riskLevel) {
        String value = StringUtils.hasText(riskLevel)
                ? riskLevel.trim().toUpperCase(Locale.ROOT)
                : "MEDIUM";
        if ("CRITICAL".equals(value)) {
            return 3;
        }
        if ("HIGH".equals(value)) {
            return 2;
        }
        if ("MEDIUM".equals(value)) {
            return 1;
        }
        return 0;
    }

    private String buildSubject(SecurityEvent event) {
        SecurityAlertProperties.Alert alert = securityAlertProperties.getAlert();
        String prefix = StringUtils.hasText(alert.getSubjectPrefix()) ? alert.getSubjectPrefix() : "[LoveStory Security]";
        return prefix + " " + event.getRiskLevel() + " " + event.getEventType();
    }

    private String buildBody(SecurityEvent event) {
        return "检测到达到告警阈值的安全事件\n"
                + "事件类型: " + nullSafe(event.getEventType()) + "\n"
                + "风险等级: " + nullSafe(event.getRiskLevel()) + "\n"
                + "来源: " + nullSafe(event.getSource()) + "\n"
                + "请求: " + nullSafe(event.getRequestMethod()) + " " + nullSafe(event.getRequestUri()) + "\n"
                + "IP: " + nullSafe(event.getClientIp()) + "\n"
                + "QQ: " + nullSafe(event.getQq()) + "\n"
                + "内容: " + nullSafe(event.getContent()) + "\n"
                + "说明: " + nullSafe(event.getDetail()) + "\n"
                + "时间: " + String.valueOf(event.getEventTime());
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private AdminSecurityAlertConfig loadAlertConfig() {
        AdminSecurityAlertConfig config = adminSecurityAlertConfigMapper.selectOne(new LambdaQueryWrapper<AdminSecurityAlertConfig>()
                .orderByDesc(AdminSecurityAlertConfig::getId)
                .last("limit 1"));
        if (config == null) {
            config = new AdminSecurityAlertConfig();
            config.setAlertEnabled(false);
            config.setMinRiskLevel("HIGH");
            return config;
        }
        if (!StringUtils.hasText(config.getMinRiskLevel())) {
            config.setMinRiskLevel("HIGH");
        }
        return config;
    }

    private AdminSmtpConfig loadAdminSmtpConfig() {
        AdminSmtpConfig config = adminSmtpConfigMapper.selectOne(new LambdaQueryWrapper<AdminSmtpConfig>()
                .orderByDesc(AdminSmtpConfig::getId)
                .last("limit 1"));
        if (config == null || !StringUtils.hasText(config.getAdminEmail())) {
            throw new IllegalStateException("admin smtp config missing");
        }
        return config;
    }

    private String[] loadCoupleEmails() {
        List<AdminUser> coupleUsers = adminUserMapper.selectList(null).stream()
                .filter(item -> !Boolean.TRUE.equals(item.getIsAdmin()))
                .filter(item -> StringUtils.hasText(item.getEmail()))
                .collect(Collectors.toList());
        return coupleUsers.stream().map(AdminUser::getEmail).toArray(String[]::new);
    }

    private String resolveFromAddress(AdminSmtpConfig config) {
        if (StringUtils.hasText(config.getSmtpUsername()) && config.getSmtpUsername().contains("@")) {
            return config.getSmtpUsername().trim();
        }
        return config.getAdminEmail();
    }
}
