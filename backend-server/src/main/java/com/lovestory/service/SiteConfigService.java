package com.lovestory.service;

import com.lovestory.dto.SiteConfigUpdateRequest;
import com.lovestory.entity.SiteConfig;
import com.lovestory.vo.SiteHomeVO;

public interface SiteConfigService {
    SiteConfig getAdminConfig();

    void updateAdminConfig(SiteConfigUpdateRequest request);

    SiteHomeVO getSiteHome();
}
