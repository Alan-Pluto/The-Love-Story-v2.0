package com.lovestory.controller.site;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.service.ArticleService;
import com.lovestory.vo.ArticleDetailVO;
import com.lovestory.vo.ArticleVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site/articles")
/**
 * 站点文章接口。
 *
 * 提供文章列表分页与详情查询能力。
 */
public class SiteArticleController {

    private final ArticleService articleService;

    /**
     * 构造文章控制器。
     *
     * @param articleService 文章服务
     */
    public SiteArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /**
     * 分页查询站点文章。
     *
     * @param page 当前页码
     * @param pageSize 每页条数
     * @return 文章分页结果
     */
    @GetMapping
    public ApiResponse<PageResult<ArticleVO>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "20") long pageSize) {
        return ApiResponse.success(articleService.pageSiteArticles(page, pageSize));
    }

    /**
     * 查询文章详情。
     *
     * @param id 文章 ID
     * @return 文章详情
     */
    @GetMapping("/{id}")
    public ApiResponse<ArticleDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(articleService.getSiteArticleDetail(id));
    }
}
