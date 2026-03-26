package com.lovestory.service;

import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminUserCreateRequest;
import com.lovestory.dto.AdminSmtpConfigUpdateRequest;
import com.lovestory.dto.AdminUserUpdateRequest;
import com.lovestory.vo.AdminSmtpConfigVO;
import com.lovestory.vo.AdminUserStatsVO;
import com.lovestory.vo.AdminUserVO;

public interface AdminUserService {
    PageResult<AdminUserVO> pageUsers(long page, long pageSize, String keyword);

    void createUser(AdminUserCreateRequest request);

    void updateUser(Long id, AdminUserUpdateRequest request);

    void deleteUser(Long id);

    AdminUserStatsVO getUserStats();

    void sendCreateUserEmailCode(String targetEmail);

    AdminSmtpConfigVO getAdminSmtpConfig();

    AdminSmtpConfigVO updateAdminSmtpConfig(AdminSmtpConfigUpdateRequest request);
}
