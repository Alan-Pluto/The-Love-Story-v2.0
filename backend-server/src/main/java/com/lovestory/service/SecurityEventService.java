package com.lovestory.service;

import com.lovestory.common.response.PageResult;
import com.lovestory.vo.SecurityEventVO;

public interface SecurityEventService {

    void recordSensitiveMessageBlocked(String qq,
                                       String content,
                                       String clientIp,
                                       String requestUri,
                                       String detail);

    void recordAttackProbe(String requestMethod,
                           String requestUri,
                           String clientIp,
                           String userAgent,
                           String detail,
                           String riskLevel);

    void recordAuthFailure(String requestMethod,
                           String requestUri,
                           String clientIp,
                           String userAgent,
                           String detail,
                           String riskLevel);

    PageResult<SecurityEventVO> pageAdminEvents(long page,
                                                long pageSize,
                                                String keyword,
                                                String eventType,
                                                String riskLevel);
}
