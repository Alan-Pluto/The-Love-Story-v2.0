package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.lovestory.common.cache.RedisCacheService;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminAlbumSaveRequest;
import com.lovestory.entity.AlbumPhoto;
import com.lovestory.mapper.AlbumPhotoMapper;
import com.lovestory.service.AlbumService;
import com.lovestory.vo.AlbumVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
/**
 * 相册服务实现。
 *
 * 负责相册的前后台分页查询、增删改以及站点缓存失效管理。
 */
public class AlbumServiceImpl implements AlbumService {

    private static final String SITE_ALBUM_CACHE_PREFIX = "cache:site:album:";
    private static final Duration SITE_ALBUM_LIST_TTL = Duration.ofMinutes(2);
    private static final TypeReference<PageResult<AlbumVO>> ALBUM_PAGE_TYPE = new TypeReference<>() {
    };

    private final AlbumPhotoMapper albumPhotoMapper;
    private final RedisCacheService redisCacheService;

    /**
     * 构造相册服务实现。
     *
     * @param albumPhotoMapper 相册数据访问层
     * @param redisCacheService Redis 缓存服务
     */
    public AlbumServiceImpl(AlbumPhotoMapper albumPhotoMapper,
                            RedisCacheService redisCacheService) {
        this.albumPhotoMapper = albumPhotoMapper;
        this.redisCacheService = redisCacheService;
    }

    /**
     * 分页查询前台相册数据（带缓存）。
     *
     * @param page 当前页
     * @param pageSize 每页条数
     * @return 相册分页结果
     */
    @Override
    public PageResult<AlbumVO> pageSiteAlbum(long page, long pageSize) {
        String key = SITE_ALBUM_CACHE_PREFIX + "page:" + page + ":" + pageSize;
        return redisCacheService.getOrLoad(key, SITE_ALBUM_LIST_TTL, ALBUM_PAGE_TYPE,
                () -> querySiteAlbum(page, pageSize));
    }

    /**
        * 分页查询后台相册数据。
        *
        * @param page 当前页
        * @param pageSize 每页条数
        * @param keyword 关键词（按文案模糊查询）
        * @return 相册分页结果
     */
        @Override
    public PageResult<AlbumVO> pageAdminAlbum(long page, long pageSize, String keyword) {
        LambdaQueryWrapper<AlbumPhoto> wrapper = new LambdaQueryWrapper<AlbumPhoto>()
                .orderByDesc(AlbumPhoto::getId);
        if (StringUtils.hasText(keyword)) {
            wrapper.like(AlbumPhoto::getImgText, keyword);
        }
        Page<AlbumPhoto> albumPage = albumPhotoMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return toPageResult(albumPage);
    }

    /**
        * 新增相册记录。
        *
        * @param request 相册保存请求
     */
        @Override
    public void createAlbum(AdminAlbumSaveRequest request) {
        AlbumPhoto albumPhoto = new AlbumPhoto();
        albumPhoto.setImgDatd(request.getImgDatd().trim());
        albumPhoto.setImgText(request.getImgText().trim());
        albumPhoto.setImgUrl(request.getImgUrl().trim());
        albumPhotoMapper.insert(albumPhoto);
        redisCacheService.evictByPrefix(SITE_ALBUM_CACHE_PREFIX);
    }

    /**
        * 更新相册记录。
        *
        * @param id 相册 ID
        * @param request 相册保存请求
     */
        @Override
    public void updateAlbum(Long id, AdminAlbumSaveRequest request) {
        AlbumPhoto existing = albumPhotoMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4043, "相册记录不存在");
        }
        existing.setImgDatd(request.getImgDatd().trim());
        existing.setImgText(request.getImgText().trim());
        existing.setImgUrl(request.getImgUrl().trim());
        albumPhotoMapper.updateById(existing);
        redisCacheService.evictByPrefix(SITE_ALBUM_CACHE_PREFIX);
    }

    /**
        * 删除相册记录。
        *
        * @param id 相册 ID
     */
        @Override
    public void deleteAlbum(Long id) {
        AlbumPhoto existing = albumPhotoMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4043, "相册记录不存在");
        }
        albumPhotoMapper.deleteById(id);
        redisCacheService.evictByPrefix(SITE_ALBUM_CACHE_PREFIX);
    }

    /**
     * 执行前台相册分页查询（无缓存部分）。
     */
    private PageResult<AlbumVO> querySiteAlbum(long page, long pageSize) {
        Page<AlbumPhoto> albumPage = albumPhotoMapper.selectPage(new Page<>(page, pageSize),
                new LambdaQueryWrapper<AlbumPhoto>().orderByDesc(AlbumPhoto::getId));
        return toPageResult(albumPage);
    }

    /**
     * 将 MyBatis Plus 分页对象转换为通用分页返回结构。
     */
    private PageResult<AlbumVO> toPageResult(Page<AlbumPhoto> pageData) {
        List<AlbumVO> records = pageData.getRecords() == null
                ? Collections.emptyList()
                : pageData.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(pageData.getTotal(), pageData.getCurrent(), pageData.getSize(), records);
    }

    /**
     * 实体转 VO。
     */
    private AlbumVO toVO(AlbumPhoto albumPhoto) {
        AlbumVO vo = new AlbumVO();
        BeanUtils.copyProperties(albumPhoto, vo);
        return vo;
    }
}
