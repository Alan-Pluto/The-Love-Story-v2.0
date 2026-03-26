package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lovestory.auth.AuthContext;
import com.lovestory.auth.JwtTokenProvider;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.dto.AdminPasswordUpdateRequest;
import com.lovestory.dto.AdminProfileUpdateRequest;
import com.lovestory.dto.LoginRequest;
import com.lovestory.entity.AdminUser;
import com.lovestory.mapper.AdminUserMapper;
import com.lovestory.service.AuthService;
import com.lovestory.vo.AdminProfileVO;
import com.lovestory.vo.LoginVO;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

@Service
public class AuthServiceImpl implements AuthService {

    private final AdminUserMapper adminUserMapper;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(AdminUserMapper adminUserMapper, JwtTokenProvider jwtTokenProvider) {
        this.adminUserMapper = adminUserMapper;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public LoginVO login(LoginRequest request) {
        AdminUser adminUser = adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, request.getUsername())
                .last("limit 1"));

        if (adminUser == null || !passwordMatched(request.getPassword(), adminUser.getPassword())) {
            throw new BusinessException(4013, "用户名或密码错误");
        }

        String token = jwtTokenProvider.createToken(adminUser.getId(), adminUser.getUsername());
        boolean needInitCoupleUsers = Boolean.TRUE.equals(adminUser.getIsAdmin()) && countCoupleUsers() < 2;
        boolean needBindAdminEmail = Boolean.TRUE.equals(adminUser.getIsAdmin()) && !StringUtils.hasText(adminUser.getEmail());
        return new LoginVO(adminUser.getId(), adminUser.getUsername(), token, needInitCoupleUsers, needBindAdminEmail);
    }

    @Override
    public AdminProfileVO getCurrentProfile() {
        AdminUser adminUser = loadCurrentUser();
        return new AdminProfileVO(adminUser.getId(), adminUser.getUsername());
    }

    @Override
    public AdminProfileVO updateCurrentProfile(AdminProfileUpdateRequest request) {
        AdminUser adminUser = loadCurrentUser();
        String username = request.getUsername().trim();
        if (!StringUtils.hasText(username)) {
            throw new BusinessException(4002, "用户名不能为空");
        }

        if (Boolean.TRUE.equals(adminUser.getIsAdmin()) && !"admin".equalsIgnoreCase(username)) {
            throw new BusinessException(4006, "管理员账号名称不可修改");
        }

        AdminUser duplicatedUser = adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, username)
                .ne(AdminUser::getId, adminUser.getId())
                .last("limit 1"));
        if (duplicatedUser != null) {
            throw new BusinessException(4003, "用户名已存在");
        }

        adminUserMapper.update(null, new LambdaUpdateWrapper<AdminUser>()
                .eq(AdminUser::getId, adminUser.getId())
                .set(AdminUser::getUsername, username));
        return new AdminProfileVO(adminUser.getId(), username);
    }

    @Override
    public void updatePassword(AdminPasswordUpdateRequest request) {
        AdminUser adminUser = loadCurrentUser();
        if (!passwordMatched(request.getOldPassword(), adminUser.getPassword())) {
            throw new BusinessException(4014, "原密码错误");
        }
        if (request.getNewPassword().length() < 6) {
            throw new BusinessException(4004, "新密码长度不能小于6位");
        }
        if (request.getNewPassword().equals(request.getOldPassword())) {
            throw new BusinessException(4005, "新密码不能与原密码一致");
        }

        String newPassword = encodePasswordByStoredPattern(request.getNewPassword(), adminUser.getPassword());
        adminUserMapper.update(null, new LambdaUpdateWrapper<AdminUser>()
                .eq(AdminUser::getId, adminUser.getId())
            .set(AdminUser::getPassword, newPassword));
    }

        private long countCoupleUsers() {
        return adminUserMapper.selectCount(new LambdaQueryWrapper<AdminUser>()
            .eq(AdminUser::getIsAdmin, false));
        }

    private boolean passwordMatched(String raw, String saved) {
        if (!StringUtils.hasText(saved)) {
            return false;
        }
        if (saved.length() == 32) {
            String rawMd5 = DigestUtils.md5DigestAsHex(raw.getBytes());
            return saved.equalsIgnoreCase(rawMd5);
        }
        return raw.equals(saved);
    }

    private String encodePasswordByStoredPattern(String raw, String saved) {
        if (StringUtils.hasText(saved) && saved.length() == 32) {
            return DigestUtils.md5DigestAsHex(raw.getBytes());
        }
        return raw;
    }

    private AdminUser loadCurrentUser() {
        Long userId = AuthContext.getUserId();
        if (userId == null) {
            throw new BusinessException(4010, "未登录或登录已失效");
        }
        AdminUser adminUser = adminUserMapper.selectById(userId);
        if (adminUser == null) {
            throw new BusinessException(4015, "用户不存在");
        }
        return adminUser;
    }
}
