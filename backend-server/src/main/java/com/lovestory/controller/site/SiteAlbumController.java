package com.lovestory.controller.site;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.service.AlbumService;
import com.lovestory.vo.AlbumVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site/album")
/**
 * 站点相册接口。
 *
 * 提供前台相册分页查询能力。
 */
public class SiteAlbumController {

    private final AlbumService albumService;

    /**
     * 构造相册控制器。
     *
     * @param albumService 相册服务
     */
    public SiteAlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    /**
     * 分页查询前台相册。
     *
     * @param page 当前页码
     * @param pageSize 每页条数
     * @return 相册分页结果
     */
    @GetMapping
    public ApiResponse<PageResult<AlbumVO>> page(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "12") long pageSize) {
        return ApiResponse.success(albumService.pageSiteAlbum(page, pageSize));
    }
}
