package com.lovestory.service;

import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminAiPersonalitySaveRequest;
import com.lovestory.vo.AdminAiPersonalityVO;

public interface AdminAiPersonalityService {

    PageResult<AdminAiPersonalityVO> pageProfiles(long page,
                                                   long pageSize,
                                                   String keyword,
                                                   String gender,
                                                   Boolean enabled);

    void createProfile(AdminAiPersonalitySaveRequest request);

    void updateProfile(Long id, AdminAiPersonalitySaveRequest request);

    void deleteProfile(Long id);
}
