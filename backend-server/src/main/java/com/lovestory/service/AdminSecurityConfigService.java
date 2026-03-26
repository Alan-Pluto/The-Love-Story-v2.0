package com.lovestory.service;

import com.lovestory.dto.AdminSecurityAlertConfigUpdateRequest;
import com.lovestory.vo.AdminSecurityAlertConfigVO;

public interface AdminSecurityConfigService {
    AdminSecurityAlertConfigVO getSecurityAlertConfig();

    AdminSecurityAlertConfigVO updateSecurityAlertConfig(AdminSecurityAlertConfigUpdateRequest request);
}
