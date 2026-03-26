package com.lovestory.service;

import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminLovelistSaveRequest;
import com.lovestory.vo.LovelistVO;

public interface LovelistService {

    PageResult<LovelistVO> pageSiteLovelist(long page, long pageSize);

    PageResult<LovelistVO> pageAdminLovelist(long page, long pageSize, String keyword);

    void createLovelist(AdminLovelistSaveRequest request);

    void updateLovelist(Long id, AdminLovelistSaveRequest request);

    void deleteLovelist(Long id);
}
