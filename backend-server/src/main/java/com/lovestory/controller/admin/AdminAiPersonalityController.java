package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminAiPersonalitySaveRequest;
import com.lovestory.service.AdminAiPersonalityService;
import com.lovestory.vo.AdminAiPersonalityVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/ai/personalities")
/**
 * 文件总结：
 * 后台AI性格配置控制器，提供分页与增删改接口。
 */
public class AdminAiPersonalityController {

    private final AdminAiPersonalityService adminAiPersonalityService;

    public AdminAiPersonalityController(AdminAiPersonalityService adminAiPersonalityService) {
        this.adminAiPersonalityService = adminAiPersonalityService;
    }

    @GetMapping
    public ApiResponse<PageResult<AdminAiPersonalityVO>> page(@RequestParam(defaultValue = "1") long page,
                                                               @RequestParam(defaultValue = "10") long pageSize,
                                                               @RequestParam(required = false) String keyword,
                                                               @RequestParam(required = false) String gender,
                                                               @RequestParam(required = false) Boolean enabled) {
        return ApiResponse.success(adminAiPersonalityService.pageProfiles(page, pageSize, keyword, gender, enabled));
    }

    @PostMapping
    public ApiResponse<Void> create(@Valid @RequestBody AdminAiPersonalitySaveRequest request) {
        adminAiPersonalityService.createProfile(request);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id,
                                    @Valid @RequestBody AdminAiPersonalitySaveRequest request) {
        adminAiPersonalityService.updateProfile(id, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        adminAiPersonalityService.deleteProfile(id);
        return ApiResponse.success();
    }
}
