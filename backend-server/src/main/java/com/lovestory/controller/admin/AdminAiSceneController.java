package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminAiSceneSaveRequest;
import com.lovestory.service.AdminAiSceneService;
import com.lovestory.vo.AdminAiSceneVO;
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
@RequestMapping("/api/admin/ai/scenes")
/**
 * 文件总结：
 * 后台AI场景管理控制器，提供场景分页与增删改接口。
 */
public class AdminAiSceneController {

    private final AdminAiSceneService adminAiSceneService;

    public AdminAiSceneController(AdminAiSceneService adminAiSceneService) {
        this.adminAiSceneService = adminAiSceneService;
    }

    @GetMapping
    public ApiResponse<PageResult<AdminAiSceneVO>> page(@RequestParam(defaultValue = "1") long page,
                                                         @RequestParam(defaultValue = "10") long pageSize,
                                                         @RequestParam(required = false) String keyword,
                                                         @RequestParam(required = false) String gender,
                                                         @RequestParam(required = false) String personality,
                                                         @RequestParam(required = false) Boolean enabled) {
        return ApiResponse.success(adminAiSceneService.pageScenes(page, pageSize, keyword, gender, personality, enabled));
    }

    @PostMapping
    public ApiResponse<Void> create(@Valid @RequestBody AdminAiSceneSaveRequest request) {
        adminAiSceneService.createScene(request);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id,
                                    @Valid @RequestBody AdminAiSceneSaveRequest request) {
        adminAiSceneService.updateScene(id, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        adminAiSceneService.deleteScene(id);
        return ApiResponse.success();
    }
}
