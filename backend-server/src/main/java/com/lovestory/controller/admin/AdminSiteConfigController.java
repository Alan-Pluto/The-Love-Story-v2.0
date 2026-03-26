package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.dto.SiteConfigUpdateRequest;
import com.lovestory.entity.SiteConfig;
import com.lovestory.service.SiteConfigService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/config/site")
/**
 * 文件总结：
 * 后台站点配置控制器，提供配置读取与更新接口。
 */
public class AdminSiteConfigController {

    private final SiteConfigService siteConfigService;

    /**
     * 构造站点配置控制器并注入配置服务。
     */
    public AdminSiteConfigController(SiteConfigService siteConfigService) {
        this.siteConfigService = siteConfigService;
    }

    /**
     * 获取后台可编辑的站点配置。
     */
    @GetMapping
    public ApiResponse<SiteConfig> getConfig() {
        return ApiResponse.success(siteConfigService.getAdminConfig());
    }

    /**
     * 更新站点配置并触发缓存失效。
     */
    @PutMapping
    public ApiResponse<Void> updateConfig(@Valid @RequestBody SiteConfigUpdateRequest request) {
        siteConfigService.updateAdminConfig(request);
        return ApiResponse.success();
    }
}
