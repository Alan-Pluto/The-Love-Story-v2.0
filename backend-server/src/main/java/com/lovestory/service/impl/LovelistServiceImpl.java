package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.lovestory.common.cache.RedisCacheService;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminLovelistSaveRequest;
import com.lovestory.entity.LovelistEvent;
import com.lovestory.mapper.LovelistEventMapper;
import com.lovestory.service.LovelistService;
import com.lovestory.vo.LovelistVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
/**
 * 恋爱清单服务实现。
 *
 * 负责恋爱清单前后台分页查询、增删改和缓存失效。
 */
public class LovelistServiceImpl implements LovelistService {

    private static final String SITE_LOVELIST_CACHE_PREFIX = "cache:site:lovelist:";
    private static final Duration SITE_LOVELIST_LIST_TTL = Duration.ofMinutes(2);
    private static final TypeReference<PageResult<LovelistVO>> LOVELIST_PAGE_TYPE = new TypeReference<>() {
    };

    private final LovelistEventMapper lovelistEventMapper;
    private final RedisCacheService redisCacheService;

    /**
     * 构造恋爱清单服务实现。
     *
     * @param lovelistEventMapper 恋爱清单数据访问层
     * @param redisCacheService Redis 缓存服务
     */
    public LovelistServiceImpl(LovelistEventMapper lovelistEventMapper,
                               RedisCacheService redisCacheService) {
        this.lovelistEventMapper = lovelistEventMapper;
        this.redisCacheService = redisCacheService;
    }

    /**
     * 分页查询前台恋爱清单（带缓存）。
     */
    @Override
    public PageResult<LovelistVO> pageSiteLovelist(long page, long pageSize) {
        String key = SITE_LOVELIST_CACHE_PREFIX + "page:" + page + ":" + pageSize;
        return redisCacheService.getOrLoad(key, SITE_LOVELIST_LIST_TTL, LOVELIST_PAGE_TYPE,
                () -> querySiteLovelist(page, pageSize));
    }

    /**
        * 分页查询后台恋爱清单。
     */
        @Override
    public PageResult<LovelistVO> pageAdminLovelist(long page, long pageSize, String keyword) {
        LambdaQueryWrapper<LovelistEvent> wrapper = new LambdaQueryWrapper<LovelistEvent>()
                .orderByDesc(LovelistEvent::getId);

        if (StringUtils.hasText(keyword)) {
            wrapper.like(LovelistEvent::getEventname, keyword);
        }

        Page<LovelistEvent> lovelistPage = lovelistEventMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return toPageResult(lovelistPage);
    }

    /**
        * 新增恋爱清单事件。
     */
        @Override
    public void createLovelist(AdminLovelistSaveRequest request) {
        String normalizedImgUrl = normalizeImgUrl(request);
        LovelistEvent event = new LovelistEvent();
        event.setIcon(request.getIcon());
        event.setEventname(request.getEventname().trim());
        event.setImgurl(normalizedImgUrl);
        lovelistEventMapper.insert(event);
        redisCacheService.evictByPrefix(SITE_LOVELIST_CACHE_PREFIX);
    }

    /**
        * 更新恋爱清单事件。
     */
        @Override
    public void updateLovelist(Long id, AdminLovelistSaveRequest request) {
        String normalizedImgUrl = normalizeImgUrl(request);
        LovelistEvent existing = lovelistEventMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4042, "点滴记录不存在");
        }
        existing.setIcon(request.getIcon());
        existing.setEventname(request.getEventname().trim());
        existing.setImgurl(normalizedImgUrl);
        lovelistEventMapper.updateById(existing);
        redisCacheService.evictByPrefix(SITE_LOVELIST_CACHE_PREFIX);
    }

    /**
        * 删除恋爱清单事件。
     */
        @Override
    public void deleteLovelist(Long id) {
        LovelistEvent existing = lovelistEventMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4042, "点滴记录不存在");
        }
        lovelistEventMapper.deleteById(id);
        redisCacheService.evictByPrefix(SITE_LOVELIST_CACHE_PREFIX);
    }

    /**
     * 执行前台恋爱清单分页查询（无缓存部分）。
     */
    private PageResult<LovelistVO> querySiteLovelist(long page, long pageSize) {
        Page<LovelistEvent> lovelistPage = lovelistEventMapper.selectPage(new Page<>(page, pageSize),
                new LambdaQueryWrapper<LovelistEvent>().orderByDesc(LovelistEvent::getId));
        return toPageResult(lovelistPage);
    }

    /**
     * 将分页实体转换为分页 VO。
     */
    private PageResult<LovelistVO> toPageResult(Page<LovelistEvent> pageData) {
        List<LovelistVO> records = pageData.getRecords() == null
                ? Collections.emptyList()
                : pageData.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(pageData.getTotal(), pageData.getCurrent(), pageData.getSize(), records);
    }

    /**
     * 实体转 VO。
     */
    private LovelistVO toVO(LovelistEvent event) {
        LovelistVO vo = new LovelistVO();
        BeanUtils.copyProperties(event, vo);
        return vo;
    }

    /**
     * 规范化并校验事件配图地址。
     *
     * 当事件状态为“已完成”(icon=1) 时，要求必须提供图片 URL。
     */
    private String normalizeImgUrl(AdminLovelistSaveRequest request) {
        String imgUrl = request.getImgurl() == null ? "" : request.getImgurl().trim();
        if (Integer.valueOf(1).equals(request.getIcon()) && !StringUtils.hasText(imgUrl)) {
            throw new BusinessException(4001, "已完成状态必须填写图片URL");
        }
        return imgUrl;
    }
}
