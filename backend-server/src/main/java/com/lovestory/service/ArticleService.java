package com.lovestory.service;

import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminArticleSaveRequest;
import com.lovestory.vo.ArticleDetailVO;
import com.lovestory.vo.ArticleVO;

public interface ArticleService {

    PageResult<ArticleVO> pageSiteArticles(long page, long pageSize);

    PageResult<ArticleVO> pageAdminArticles(long page, long pageSize, String keyword);

    void createArticle(AdminArticleSaveRequest request);

    void updateArticle(Long id, AdminArticleSaveRequest request);

    void deleteArticle(Long id);

    ArticleDetailVO getSiteArticleDetail(Long id);
}
