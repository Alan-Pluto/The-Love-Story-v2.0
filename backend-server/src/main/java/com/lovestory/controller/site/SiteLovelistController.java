package com.lovestory.controller.site;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.service.LovelistService;
import com.lovestory.vo.LovelistVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site/lovelist")
/**
 * 站点恋爱清单接口。
 *
 * 提供前台恋爱清单分页查询能力。
 */
public class SiteLovelistController {

    private final LovelistService lovelistService;

    /**
     * 构造恋爱清单控制器。
     *
     * @param lovelistService 恋爱清单服务
     */
    public SiteLovelistController(LovelistService lovelistService) {
        this.lovelistService = lovelistService;
    }

    /**
     * 分页查询前台恋爱清单。
     *
     * @param page 当前页码
     * @param pageSize 每页条数
     * @return 恋爱清单分页结果
     */
    @GetMapping
    public ApiResponse<PageResult<LovelistVO>> page(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long pageSize) {
        return ApiResponse.success(lovelistService.pageSiteLovelist(page, pageSize));
    }
}
