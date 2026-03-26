package com.lovestory.service;

import com.lovestory.dto.AdminPasswordUpdateRequest;
import com.lovestory.dto.AdminProfileUpdateRequest;
import com.lovestory.dto.LoginRequest;
import com.lovestory.vo.AdminProfileVO;
import com.lovestory.vo.LoginVO;

public interface AuthService {
    LoginVO login(LoginRequest request);

    AdminProfileVO getCurrentProfile();

    AdminProfileVO updateCurrentProfile(AdminProfileUpdateRequest request);

    void updatePassword(AdminPasswordUpdateRequest request);
}
