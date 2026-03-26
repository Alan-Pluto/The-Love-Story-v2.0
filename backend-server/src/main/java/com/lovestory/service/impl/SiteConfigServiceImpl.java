package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lovestory.common.cache.RedisCacheService;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.dto.SiteConfigUpdateRequest;
import com.lovestory.entity.SiteConfig;
import com.lovestory.mapper.SiteConfigMapper;
import com.lovestory.service.SiteConfigService;
import com.lovestory.vo.SiteHomeVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
/**
 * 文件总结：
 * 站点配置服务实现，负责后台配置维护与前台首页配置缓存读取。
 */
public class SiteConfigServiceImpl implements SiteConfigService {

    private static final String SITE_HOME_CACHE_KEY = "cache:site:home";
    private static final Duration SITE_HOME_CACHE_TTL = Duration.ofMinutes(5);

    private final SiteConfigMapper siteConfigMapper;
    private final RedisCacheService redisCacheService;

    public SiteConfigServiceImpl(SiteConfigMapper siteConfigMapper,
                                 RedisCacheService redisCacheService) {
        this.siteConfigMapper = siteConfigMapper;
        this.redisCacheService = redisCacheService;
    }

    /**
     * 获取后台配置详情。
     */
    @Override
    public SiteConfig getAdminConfig() {
        return getOrThrow();
    }

    /**
     * 更新后台站点配置并清理首页缓存。
     */
    @Override
    public void updateAdminConfig(SiteConfigUpdateRequest request) {
        SiteConfig config = getOrThrow();
        config.setTitle(request.getTitle());
        config.setBoy(request.getBoy());
        config.setGirl(request.getGirl());
        config.setLogo(request.getLogo());
        config.setWriting(request.getWriting());
        config.setBoyimg(request.getBoyimg());
        config.setGirlimg(request.getGirlimg());
        config.setStartTime(request.getStartTime());
        config.setIcp(request.getIcp());
        config.setCopyright(request.getCopyright());
        config.setCard1(request.getCard1());
        config.setCard2(request.getCard2());
        config.setCard3(request.getCard3());
        config.setCard4(request.getCard4());
        config.setCard5(request.getCard5());
        config.setDeci1(request.getDeci1());
        config.setDeci2(request.getDeci2());
        config.setDeci3(request.getDeci3());
        config.setDeci4(request.getDeci4());
        config.setDeci5(request.getDeci5());
        config.setBgimg(request.getBgimg());
        siteConfigMapper.updateById(config);
        redisCacheService.evict(SITE_HOME_CACHE_KEY);
    }

    /**
     * 获取前台首页配置，优先从缓存读取，未命中则回源数据库。
     */
    @Override
    public SiteHomeVO getSiteHome() {
        return redisCacheService.getOrLoad(SITE_HOME_CACHE_KEY, SITE_HOME_CACHE_TTL, SiteHomeVO.class, () -> {
            SiteConfig config = getOrThrow();
            SiteHomeVO vo = new SiteHomeVO();
            BeanUtils.copyProperties(config, vo);
            return vo;
        });
    }

    /**
     * 查询默认站点配置记录，不存在时抛出业务异常。
     */
    private SiteConfig getOrThrow() {
        SiteConfig config = siteConfigMapper.selectOne(new LambdaQueryWrapper<SiteConfig>()
                .eq(SiteConfig::getId, 1L)
                .last("limit 1"));
        if (config == null) {
            throw new BusinessException(4040, "站点配置不存在");
        }
        return config;
    }
}
