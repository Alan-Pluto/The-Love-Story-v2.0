package com.lovestory.service;

import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminAiSceneSaveRequest;
import com.lovestory.vo.AdminAiSceneVO;

public interface AdminAiSceneService {

    PageResult<AdminAiSceneVO> pageScenes(long page,
                                          long pageSize,
                                          String keyword,
                                          String gender,
                                          String personality,
                                          Boolean enabled);

    void createScene(AdminAiSceneSaveRequest request);

    void updateScene(Long id, AdminAiSceneSaveRequest request);

    void deleteScene(Long id);
}
