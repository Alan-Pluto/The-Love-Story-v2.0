package com.lovestory.controller.site;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.service.SiteConfigService;
import com.lovestory.vo.SiteHomeVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site")
/**
 * 站点首页数据接口。
 *
 * 对外提供首页渲染所需配置聚合数据。
 */
public class SiteHomeController {

    private final SiteConfigService siteConfigService;

    /**
     * 构造首页控制器。
     *
     * @param siteConfigService 站点配置服务
     */
    public SiteHomeController(SiteConfigService siteConfigService) {
        this.siteConfigService = siteConfigService;
    }

    /**
     * 获取站点首页展示数据。
     *
     * @return 首页数据对象
     */
    @GetMapping("/home")
    public ApiResponse<SiteHomeVO> home() {
        return ApiResponse.success(siteConfigService.getSiteHome());
    }
}
