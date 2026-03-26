package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lovestory.common.response.PageResult;
import com.lovestory.entity.SecurityEvent;
import com.lovestory.mapper.SecurityEventMapper;
import com.lovestory.service.SecurityAlertService;
import com.lovestory.service.SecurityEventService;
import com.lovestory.vo.SecurityEventVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class SecurityEventServiceImpl implements SecurityEventService {

    private static final Logger log = LoggerFactory.getLogger(SecurityEventServiceImpl.class);

    private final SecurityEventMapper securityEventMapper;
    private final SecurityAlertService securityAlertService;

    public SecurityEventServiceImpl(SecurityEventMapper securityEventMapper,
                                    SecurityAlertService securityAlertService) {
        this.securityEventMapper = securityEventMapper;
        this.securityAlertService = securityAlertService;
    }

    @Override
    public void recordSensitiveMessageBlocked(String qq,
                                              String content,
                                              String clientIp,
                                              String requestUri,
                                              String detail) {
        saveAndAlert(buildEvent(
                "MESSAGE_SENSITIVE_BLOCKED",
            "MEDIUM",
                "SITE_MESSAGE",
                "POST",
                requestUri,
                clientIp,
                qq,
                content,
                detail,
                null
        ));
    }

    @Override
    public void recordAttackProbe(String requestMethod,
                                  String requestUri,
                                  String clientIp,
                                  String userAgent,
                                  String detail,
                                  String riskLevel) {
        saveAndAlert(buildEvent(
                "ATTACK_PROBE",
                normalizeRisk(riskLevel),
                "REQUEST_FILTER",
                requestMethod,
                requestUri,
                clientIp,
                null,
                null,
                detail,
                userAgent
        ));
    }

    @Override
    public void recordAuthFailure(String requestMethod,
                                  String requestUri,
                                  String clientIp,
                                  String userAgent,
                                  String detail,
                                  String riskLevel) {
        saveAndAlert(buildEvent(
                "ADMIN_AUTH_FAILURE",
                normalizeRisk(riskLevel),
                "JWT_AUTH_FILTER",
                requestMethod,
                requestUri,
                clientIp,
                null,
                null,
                detail,
                userAgent
        ));
    }

    @Override
    public PageResult<SecurityEventVO> pageAdminEvents(long page,
                                                        long pageSize,
                                                        String keyword,
                                                        String eventType,
                                                        String riskLevel) {
        LambdaQueryWrapper<SecurityEvent> wrapper = new LambdaQueryWrapper<SecurityEvent>()
                .orderByDesc(SecurityEvent::getId);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SecurityEvent::getRequestUri, keyword)
                    .or().like(SecurityEvent::getClientIp, keyword)
                    .or().like(SecurityEvent::getQq, keyword)
                    .or().like(SecurityEvent::getContent, keyword)
                    .or().like(SecurityEvent::getDetail, keyword));
        }

        if (StringUtils.hasText(eventType)) {
            wrapper.eq(SecurityEvent::getEventType, eventType.trim());
        }

        if (StringUtils.hasText(riskLevel)) {
            wrapper.eq(SecurityEvent::getRiskLevel, riskLevel.trim().toUpperCase());
        }

        Page<SecurityEvent> eventPage = securityEventMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<SecurityEventVO> records = eventPage.getRecords() == null
                ? Collections.emptyList()
                : eventPage.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(eventPage.getTotal(), eventPage.getCurrent(), eventPage.getSize(), records);
    }

    private void saveAndAlert(SecurityEvent event) {
        securityEventMapper.insert(event);
        CompletableFuture.runAsync(() -> {
            try {
                securityAlertService.notifyIfMatched(event);
            } catch (Exception ex) {
                log.warn("async security alert failed: {}", ex.getMessage());
            }
        });
    }

    private SecurityEvent buildEvent(String eventType,
                                     String riskLevel,
                                     String source,
                                     String requestMethod,
                                     String requestUri,
                                     String clientIp,
                                     String qq,
                                     String content,
                                     String detail,
                                     String userAgent) {
        SecurityEvent event = new SecurityEvent();
        event.setEventType(eventType);
        event.setRiskLevel(riskLevel);
        event.setSource(source);
        event.setRequestMethod(requestMethod);
        event.setRequestUri(requestUri);
        event.setClientIp(clientIp);
        event.setQq(qq);
        event.setContent(content);
        event.setDetail(detail);
        event.setUserAgent(userAgent);
        event.setEventTime(LocalDateTime.now());
        return event;
    }

    private SecurityEventVO toVO(SecurityEvent event) {
        SecurityEventVO vo = new SecurityEventVO();
        BeanUtils.copyProperties(event, vo);
        return vo;
    }

    private String normalizeRisk(String riskLevel) {
        if (!StringUtils.hasText(riskLevel)) {
            return "MEDIUM";
        }
        return riskLevel.trim().toUpperCase();
    }
}
