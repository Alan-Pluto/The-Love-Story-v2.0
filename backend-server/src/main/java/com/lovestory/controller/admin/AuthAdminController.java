package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.dto.AdminPasswordUpdateRequest;
import com.lovestory.dto.AdminProfileUpdateRequest;
import com.lovestory.dto.LoginRequest;
import com.lovestory.service.AuthService;
import com.lovestory.vo.AdminProfileVO;
import com.lovestory.vo.LoginVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/auth")
/**
 * 文件总结：
 * 后台认证控制器，提供登录、个人信息查询与账户信息维护接口。
 */
public class AuthAdminController {

    private final AuthService authService;

    /**
     * 构造认证控制器并注入认证服务。
     */
    public AuthAdminController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 管理员账号登录，校验通过后返回令牌及基础身份信息。
     */
    @PostMapping("/login")
    public ApiResponse<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    /**
     * 获取当前登录管理员资料。
     */
    @GetMapping("/profile")
    public ApiResponse<AdminProfileVO> profile() {
        return ApiResponse.success(authService.getCurrentProfile());
    }

    /**
     * 更新当前管理员昵称、头像等资料。
     */
    @PutMapping("/profile")
    public ApiResponse<AdminProfileVO> updateProfile(@Valid @RequestBody AdminProfileUpdateRequest request) {
        return ApiResponse.success(authService.updateCurrentProfile(request));
    }

    /**
     * 修改当前管理员登录密码。
     */
    @PutMapping("/password")
    public ApiResponse<Void> updatePassword(@Valid @RequestBody AdminPasswordUpdateRequest request) {
        authService.updatePassword(request);
        return ApiResponse.success();
    }
}
