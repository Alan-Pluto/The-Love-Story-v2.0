package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminSmtpConfigUpdateRequest;
import com.lovestory.dto.AdminUserCreateRequest;
import com.lovestory.dto.AdminUserEmailCodeSendRequest;
import com.lovestory.dto.AdminUserUpdateRequest;
import com.lovestory.service.AdminUserService;
import com.lovestory.vo.AdminSmtpConfigVO;
import com.lovestory.vo.AdminUserStatsVO;
import com.lovestory.vo.AdminUserVO;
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
@RequestMapping("/api/admin/users")
/**
 * 文件总结：
 * 后台用户管理控制器，负责用户分页查询、新增、更新、删除与统计。
 */
public class AdminUserController {

    private final AdminUserService adminUserService;

    /**
     * 构造用户管理控制器并注入用户服务。
     */
    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /**
     * 分页查询后台用户列表，可按关键词过滤。
     */
    @GetMapping
    public ApiResponse<PageResult<AdminUserVO>> page(@RequestParam(defaultValue = "1") long page,
                                                     @RequestParam(defaultValue = "10") long pageSize,
                                                     @RequestParam(required = false) String keyword) {
        return ApiResponse.success(adminUserService.pageUsers(page, pageSize, keyword));
    }

    /**
     * 新增后台用户账号。
     */
    @PostMapping
    public ApiResponse<Void> create(@Valid @RequestBody AdminUserCreateRequest request) {
        adminUserService.createUser(request);
        return ApiResponse.success();
    }

    /**
     * 根据用户ID更新后台用户信息。
     */
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id,
                                    @Valid @RequestBody AdminUserUpdateRequest request) {
        adminUserService.updateUser(id, request);
        return ApiResponse.success();
    }

    /**
     * 删除指定后台用户。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        adminUserService.deleteUser(id);
        return ApiResponse.success();
    }

    /**
     * 获取用户总量与活跃度等统计信息。
     */
    @GetMapping("/stats")
    public ApiResponse<AdminUserStatsVO> stats() {
        return ApiResponse.success(adminUserService.getUserStats());
    }
    
    @PostMapping("/email-code/send")
    public ApiResponse<Void> sendEmailCode(@Valid @RequestBody AdminUserEmailCodeSendRequest request) {
        adminUserService.sendCreateUserEmailCode(request.getEmail());
        return ApiResponse.success();
    }
    
    @GetMapping("/smtp-config")
    public ApiResponse<AdminSmtpConfigVO> getSmtpConfig() {
        return ApiResponse.success(adminUserService.getAdminSmtpConfig());
    }
    
    @PutMapping("/smtp-config")
    public ApiResponse<AdminSmtpConfigVO> updateSmtpConfig(@Valid @RequestBody AdminSmtpConfigUpdateRequest request) {
        return ApiResponse.success(adminUserService.updateAdminSmtpConfig(request));
    }
}
