package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminSecurityAlertConfigUpdateRequest;
import com.lovestory.service.AdminSecurityConfigService;
import com.lovestory.service.SecurityEventService;
import com.lovestory.vo.AdminSecurityAlertConfigVO;
import com.lovestory.vo.SecurityEventVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/security/events")
public class AdminSecurityEventController {

    private final SecurityEventService securityEventService;
    private final AdminSecurityConfigService adminSecurityConfigService;

    public AdminSecurityEventController(SecurityEventService securityEventService,
                                        AdminSecurityConfigService adminSecurityConfigService) {
        this.securityEventService = securityEventService;
        this.adminSecurityConfigService = adminSecurityConfigService;
    }

    @GetMapping
    public ApiResponse<PageResult<SecurityEventVO>> page(@RequestParam(defaultValue = "1") long page,
                                                          @RequestParam(defaultValue = "10") long pageSize,
                                                          @RequestParam(required = false) String keyword,
                                                          @RequestParam(required = false) String eventType,
                                                          @RequestParam(required = false) String riskLevel) {
        return ApiResponse.success(securityEventService.pageAdminEvents(page, pageSize, keyword, eventType, riskLevel));
    }

    @GetMapping("/config")
    public ApiResponse<AdminSecurityAlertConfigVO> getAlertConfig() {
        return ApiResponse.success(adminSecurityConfigService.getSecurityAlertConfig());
    }

    @PutMapping("/config")
    public ApiResponse<AdminSecurityAlertConfigVO> updateAlertConfig(@Valid @RequestBody AdminSecurityAlertConfigUpdateRequest request) {
        return ApiResponse.success(adminSecurityConfigService.updateSecurityAlertConfig(request));
    }
}
