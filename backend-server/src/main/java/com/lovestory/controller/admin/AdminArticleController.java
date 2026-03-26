package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminArticleSaveRequest;
import com.lovestory.service.ArticleService;
import com.lovestory.vo.ArticleVO;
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
@RequestMapping("/api/admin/articles")
/**
 * 文件总结：
 * 后台文章管理控制器，支持文章分页、新增、更新与删除。
 */
public class AdminArticleController {

    private final ArticleService articleService;

    /**
     * 构造文章管理控制器并注入文章服务。
     */
    public AdminArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /**
     * 分页查询后台文章列表，可按关键词过滤。
     */
    @GetMapping
    public ApiResponse<PageResult<ArticleVO>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long pageSize,
                                                   @RequestParam(required = false) String keyword) {
        return ApiResponse.success(articleService.pageAdminArticles(page, pageSize, keyword));
    }

    /**
     * 新增文章。
     */
    @PostMapping
    public ApiResponse<Void> create(@Valid @RequestBody AdminArticleSaveRequest request) {
        articleService.createArticle(request);
        return ApiResponse.success();
    }

    /**
     * 按ID更新文章内容。
     */
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id,
                                    @Valid @RequestBody AdminArticleSaveRequest request) {
        articleService.updateArticle(id, request);
        return ApiResponse.success();
    }

    /**
     * 按ID删除文章。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return ApiResponse.success();
    }
}
