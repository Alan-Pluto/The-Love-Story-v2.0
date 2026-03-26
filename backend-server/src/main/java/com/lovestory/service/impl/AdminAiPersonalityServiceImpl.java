package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminAiPersonalitySaveRequest;
import com.lovestory.entity.AiPersonalityProfile;
import com.lovestory.mapper.AiPersonalityProfileMapper;
import com.lovestory.service.AdminAiPersonalityService;
import com.lovestory.vo.AdminAiPersonalityVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
/**
 * 文件总结：
 * 后台AI性格配置管理服务，提供分页检索与增删改。
 */
public class AdminAiPersonalityServiceImpl implements AdminAiPersonalityService {

    private final AiPersonalityProfileMapper aiPersonalityProfileMapper;

    public AdminAiPersonalityServiceImpl(AiPersonalityProfileMapper aiPersonalityProfileMapper) {
        this.aiPersonalityProfileMapper = aiPersonalityProfileMapper;
    }

    @Override
    public PageResult<AdminAiPersonalityVO> pageProfiles(long page,
                                                         long pageSize,
                                                         String keyword,
                                                         String gender,
                                                         Boolean enabled) {
        LambdaQueryWrapper<AiPersonalityProfile> wrapper = new LambdaQueryWrapper<AiPersonalityProfile>()
                .orderByAsc(AiPersonalityProfile::getSortOrder)
                .orderByAsc(AiPersonalityProfile::getId);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(AiPersonalityProfile::getPersonalityName, keyword)
                    .or().like(AiPersonalityProfile::getPersonalityPrompt, keyword));
        }

        if (StringUtils.hasText(gender)) {
            wrapper.eq(AiPersonalityProfile::getGender, normalize(gender));
        }

        if (enabled != null) {
            wrapper.eq(AiPersonalityProfile::getEnabled, Boolean.TRUE.equals(enabled) ? 1 : 0);
        }

        Page<AiPersonalityProfile> result = aiPersonalityProfileMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<AdminAiPersonalityVO> records = result.getRecords() == null
                ? Collections.emptyList()
                : result.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), records);
    }

    @Override
    public void createProfile(AdminAiPersonalitySaveRequest request) {
        AiPersonalityProfile entity = new AiPersonalityProfile();
        fillEntity(entity, request);
        LocalDateTime now = LocalDateTime.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        aiPersonalityProfileMapper.insert(entity);
    }

    @Override
    public void updateProfile(Long id, AdminAiPersonalitySaveRequest request) {
        AiPersonalityProfile existing = aiPersonalityProfileMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4044, "性格配置不存在");
        }

        fillEntity(existing, request);
        existing.setUpdatedAt(LocalDateTime.now());
        aiPersonalityProfileMapper.updateById(existing);
    }

    @Override
    public void deleteProfile(Long id) {
        AiPersonalityProfile existing = aiPersonalityProfileMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4044, "性格配置不存在");
        }
        aiPersonalityProfileMapper.deleteById(id);
    }

    private void fillEntity(AiPersonalityProfile entity, AdminAiPersonalitySaveRequest request) {
        entity.setPersonalityName(request.getPersonalityName().trim());
        entity.setGender(normalize(request.getGender()));
        entity.setPersonalityPrompt(request.getPersonalityPrompt().trim());
        entity.setSortOrder(request.getSortOrder());
        entity.setEnabled(Boolean.TRUE.equals(request.getEnabled()) ? 1 : 0);
    }

    private AdminAiPersonalityVO toVO(AiPersonalityProfile entity) {
        AdminAiPersonalityVO vo = new AdminAiPersonalityVO();
        vo.setId(entity.getId());
        vo.setPersonalityName(entity.getPersonalityName());
        vo.setGender(entity.getGender());
        vo.setPersonalityPrompt(entity.getPersonalityPrompt());
        vo.setSortOrder(entity.getSortOrder());
        vo.setEnabled(entity.getEnabled() != null && entity.getEnabled() == 1);
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
