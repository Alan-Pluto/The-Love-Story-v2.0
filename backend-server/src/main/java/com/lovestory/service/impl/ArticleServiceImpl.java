package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.lovestory.common.cache.RedisCacheService;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminArticleSaveRequest;
import com.lovestory.entity.Article;
import com.lovestory.mapper.ArticleMapper;
import com.lovestory.service.ArticleService;
import com.lovestory.vo.ArticleDetailVO;
import com.lovestory.vo.ArticleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
/**
 * 文章服务实现。
 *
 * 负责文章前后台分页、详情查询、增删改及缓存维护。
 */
public class ArticleServiceImpl implements ArticleService {

    private static final String SITE_ARTICLE_CACHE_PREFIX = "cache:site:articles:";
    private static final Duration SITE_ARTICLE_LIST_TTL = Duration.ofMinutes(2);
    private static final Duration SITE_ARTICLE_DETAIL_TTL = Duration.ofMinutes(5);
    private static final TypeReference<PageResult<ArticleVO>> ARTICLE_PAGE_TYPE = new TypeReference<>() {
    };

    private final ArticleMapper articleMapper;
    private final RedisCacheService redisCacheService;

    /**
     * 构造文章服务实现。
     *
     * @param articleMapper 文章数据访问层
     * @param redisCacheService Redis 缓存服务
     */
    public ArticleServiceImpl(ArticleMapper articleMapper,
                              RedisCacheService redisCacheService) {
        this.articleMapper = articleMapper;
        this.redisCacheService = redisCacheService;
    }

    /**
     * 分页查询前台文章（带缓存）。
     */
    @Override
    public PageResult<ArticleVO> pageSiteArticles(long page, long pageSize) {
        String key = SITE_ARTICLE_CACHE_PREFIX + "page:" + page + ":" + pageSize;
        return redisCacheService.getOrLoad(key, SITE_ARTICLE_LIST_TTL, ARTICLE_PAGE_TYPE,
                () -> querySiteArticles(page, pageSize));
    }

    /**
        * 分页查询后台文章。
     */
        @Override
    public PageResult<ArticleVO> pageAdminArticles(long page, long pageSize, String keyword) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .orderByDesc(Article::getId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Article::getArticletitle, keyword)
                    .or().like(Article::getArticlename, keyword)
                    .or().like(Article::getArticletext, keyword));
        }
        Page<Article> articlePage = articleMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<ArticleVO> records = articlePage.getRecords() == null
                ? Collections.emptyList()
                : articlePage.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(articlePage.getTotal(), articlePage.getCurrent(), articlePage.getSize(), records);
    }

    /**
        * 新增文章。
     */
        @Override
    public void createArticle(AdminArticleSaveRequest request) {
        Article article = new Article();
        article.setArticletitle(request.getArticletitle().trim());
        article.setArticlename(request.getArticlename().trim());
        article.setArticletime(request.getArticletime().trim());
        article.setArticletext(request.getArticletext().trim());
        article.setArticlebg(normalizeArticleBg(request.getArticlebg()));
        articleMapper.insert(article);
        redisCacheService.evictByPrefix(SITE_ARTICLE_CACHE_PREFIX);
    }

    /**
        * 更新文章。
     */
        @Override
    public void updateArticle(Long id, AdminArticleSaveRequest request) {
        Article existing = articleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4044, "文章不存在");
        }
        existing.setArticletitle(request.getArticletitle().trim());
        existing.setArticlename(request.getArticlename().trim());
        existing.setArticletime(request.getArticletime().trim());
        existing.setArticletext(request.getArticletext().trim());
        existing.setArticlebg(normalizeArticleBg(request.getArticlebg()));
        articleMapper.updateById(existing);
        redisCacheService.evictByPrefix(SITE_ARTICLE_CACHE_PREFIX);
    }

    /**
        * 删除文章。
     */
        @Override
    public void deleteArticle(Long id) {
        Article existing = articleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4044, "文章不存在");
        }
        articleMapper.deleteById(id);
        redisCacheService.evictByPrefix(SITE_ARTICLE_CACHE_PREFIX);
    }

    /**
        * 查询前台文章详情（带缓存）。
     */
        @Override
    public ArticleDetailVO getSiteArticleDetail(Long id) {
        String key = SITE_ARTICLE_CACHE_PREFIX + "detail:" + id;
        return redisCacheService.getOrLoad(key, SITE_ARTICLE_DETAIL_TTL, ArticleDetailVO.class,
                () -> querySiteArticleDetail(id));
    }

    /**
     * 执行前台文章分页查询（无缓存部分）。
     */
    private PageResult<ArticleVO> querySiteArticles(long page, long pageSize) {
        Page<Article> articlePage = articleMapper.selectPage(new Page<>(page, pageSize),
                new LambdaQueryWrapper<Article>().orderByDesc(Article::getId));
        List<ArticleVO> records = articlePage.getRecords() == null
                ? Collections.emptyList()
                : articlePage.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(articlePage.getTotal(), articlePage.getCurrent(), articlePage.getSize(), records);
    }

    /**
     * 执行文章详情查询（无缓存部分）。
     */
    private ArticleDetailVO querySiteArticleDetail(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(4044, "文章不存在");
        }
        ArticleDetailVO vo = new ArticleDetailVO();
        BeanUtils.copyProperties(article, vo);
        return vo;
    }

    /**
     * 实体转文章列表 VO。
     */
    private ArticleVO toVO(Article article) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);
        return vo;
    }

    /**
     * 规范化文章背景图地址。
     */
    private String normalizeArticleBg(String articlebg) {
        if (!StringUtils.hasText(articlebg)) {
            return "";
        }
        return articlebg.trim();
    }
}
