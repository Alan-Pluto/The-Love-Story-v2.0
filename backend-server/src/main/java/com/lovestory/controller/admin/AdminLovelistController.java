package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminLovelistSaveRequest;
import com.lovestory.service.LovelistService;
import com.lovestory.vo.LovelistVO;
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
@RequestMapping("/api/admin/lovelist")
/**
 * 文件总结：
 * 后台恋爱清单管理控制器，支持分页、新增、修改、删除。
 */
public class AdminLovelistController {

    private final LovelistService lovelistService;

    /**
     * 构造恋爱清单管理控制器并注入业务服务。
     */
    public AdminLovelistController(LovelistService lovelistService) {
        this.lovelistService = lovelistService;
    }

    /**
     * 分页查询后台恋爱清单，可按关键词过滤。
     */
    @GetMapping
    public ApiResponse<PageResult<LovelistVO>> page(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long pageSize,
                                                    @RequestParam(required = false) String keyword) {
        return ApiResponse.success(lovelistService.pageAdminLovelist(page, pageSize, keyword));
    }

    /**
     * 新增恋爱清单条目。
     */
    @PostMapping
    public ApiResponse<Void> create(@Valid @RequestBody AdminLovelistSaveRequest request) {
        lovelistService.createLovelist(request);
        return ApiResponse.success();
    }

    /**
     * 按ID更新恋爱清单条目。
     */
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id,
                                    @Valid @RequestBody AdminLovelistSaveRequest request) {
        lovelistService.updateLovelist(id, request);
        return ApiResponse.success();
    }

    /**
     * 按ID删除恋爱清单条目。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        lovelistService.deleteLovelist(id);
        return ApiResponse.success();
    }
}
