package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminAlbumSaveRequest;
import com.lovestory.service.AlbumService;
import com.lovestory.vo.AlbumVO;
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
@RequestMapping("/api/admin/album")
/**
 * 文件总结：
 * 后台相册管理控制器，支持相册分页、新增、更新与删除。
 */
public class AdminAlbumController {

    private final AlbumService albumService;

    /**
     * 构造相册管理控制器并注入相册服务。
     */
    public AdminAlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    /**
     * 分页查询后台相册列表，可按关键词过滤。
     */
    @GetMapping
    public ApiResponse<PageResult<AlbumVO>> page(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long pageSize,
                                                 @RequestParam(required = false) String keyword) {
        return ApiResponse.success(albumService.pageAdminAlbum(page, pageSize, keyword));
    }

    /**
     * 新增相册记录。
     */
    @PostMapping
    public ApiResponse<Void> create(@Valid @RequestBody AdminAlbumSaveRequest request) {
        albumService.createAlbum(request);
        return ApiResponse.success();
    }

    /**
     * 按ID更新相册记录。
     */
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id,
                                    @Valid @RequestBody AdminAlbumSaveRequest request) {
        albumService.updateAlbum(id, request);
        return ApiResponse.success();
    }

    /**
     * 按ID删除相册记录。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        albumService.deleteAlbum(id);
        return ApiResponse.success();
    }
}
