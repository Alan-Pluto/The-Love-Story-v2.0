package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminAiSceneSaveRequest;
import com.lovestory.entity.AiSimulatorScene;
import com.lovestory.mapper.AiSimulatorSceneMapper;
import com.lovestory.service.AdminAiSceneService;
import com.lovestory.vo.AdminAiSceneVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
/**
 * 文件总结：
 * 后台AI场景管理服务，提供分页检索及增删改能力。
 */
public class AdminAiSceneServiceImpl implements AdminAiSceneService {

    private final AiSimulatorSceneMapper aiSimulatorSceneMapper;

    public AdminAiSceneServiceImpl(AiSimulatorSceneMapper aiSimulatorSceneMapper) {
        this.aiSimulatorSceneMapper = aiSimulatorSceneMapper;
    }

    @Override
    public PageResult<AdminAiSceneVO> pageScenes(long page,
                                                  long pageSize,
                                                  String keyword,
                                                  String gender,
                                                  String personality,
                                                  Boolean enabled) {
        LambdaQueryWrapper<AiSimulatorScene> wrapper = new LambdaQueryWrapper<AiSimulatorScene>()
                .orderByDesc(AiSimulatorScene::getId);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(AiSimulatorScene::getCategory, keyword)
                    .or().like(AiSimulatorScene::getTitle, keyword)
                    .or().like(AiSimulatorScene::getUserViewPrompt, keyword)
                    .or().like(AiSimulatorScene::getAiSystemPrompt, keyword)
                    .or().like(AiSimulatorScene::getOpeningLine, keyword));
        }

        if (enabled != null) {
            wrapper.eq(AiSimulatorScene::getEnabled, enabled ? 1 : 0);
        }

        if (StringUtils.hasText(gender)) {
            wrapper.like(AiSimulatorScene::getGenders, normalizeTag(gender));
        }

        if (StringUtils.hasText(personality)) {
            wrapper.like(AiSimulatorScene::getPersonalities, normalizeTag(personality));
        }

        Page<AiSimulatorScene> result = aiSimulatorSceneMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<AdminAiSceneVO> records = result.getRecords() == null
                ? Collections.emptyList()
                : result.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), records);
    }

    @Override
    public void createScene(AdminAiSceneSaveRequest request) {
        AiSimulatorScene entity = new AiSimulatorScene();
        fillEntity(entity, request);
        LocalDateTime now = LocalDateTime.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        aiSimulatorSceneMapper.insert(entity);
    }

    @Override
    public void updateScene(Long id, AdminAiSceneSaveRequest request) {
        AiSimulatorScene existing = aiSimulatorSceneMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4044, "场景不存在");
        }

        fillEntity(existing, request);
        existing.setUpdatedAt(LocalDateTime.now());
        aiSimulatorSceneMapper.updateById(existing);
    }

    @Override
    public void deleteScene(Long id) {
        AiSimulatorScene existing = aiSimulatorSceneMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4044, "场景不存在");
        }
        aiSimulatorSceneMapper.deleteById(id);
    }

    private void fillEntity(AiSimulatorScene entity, AdminAiSceneSaveRequest request) {
        entity.setCategory(request.getCategory().trim());
        entity.setTitle(request.getTitle().trim());
        entity.setUserViewPrompt(request.getUserViewPrompt().trim());
        entity.setAiSystemPrompt(request.getAiSystemPrompt().trim());
        entity.setOpeningLine(request.getOpeningLine().trim());
        entity.setGenders(joinTags(request.getGenders()));
        entity.setPersonalities(joinIds(request.getPersonalities()));
        entity.setEnabled(Boolean.TRUE.equals(request.getEnabled()) ? 1 : 0);
    }

    private AdminAiSceneVO toVO(AiSimulatorScene entity) {
        AdminAiSceneVO vo = new AdminAiSceneVO();
        vo.setId(entity.getId());
        vo.setCategory(entity.getCategory());
        vo.setTitle(entity.getTitle());
        vo.setUserViewPrompt(entity.getUserViewPrompt());
        vo.setAiSystemPrompt(entity.getAiSystemPrompt());
        vo.setOpeningLine(entity.getOpeningLine());
        vo.setGenders(splitTags(entity.getGenders()));
        vo.setPersonalities(splitIds(entity.getPersonalities()));
        vo.setEnabled(entity.getEnabled() != null && entity.getEnabled() == 1);
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private String normalizeTag(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private String joinTags(List<String> source) {
        Set<String> normalized = source == null
                ? Set.of()
                : source.stream()
                .filter(StringUtils::hasText)
                .map(this::normalizeTag)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (normalized.isEmpty()) {
            throw new BusinessException("标签不能为空");
        }
        return String.join(",", normalized);
    }

    private String joinIds(List<Long> source) {
        Set<Long> normalized = source == null
                ? Set.of()
                : source.stream()
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (normalized.isEmpty()) {
            throw new BusinessException("标签不能为空");
        }
        return normalized.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private List<String> splitTags(String value) {
        if (!StringUtils.hasText(value)) {
            return Collections.emptyList();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
    }

    private List<Long> splitIds(String value) {
        if (!StringUtils.hasText(value)) {
            return Collections.emptyList();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(this::parseLongSafely)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toList());
    }

    private Long parseLongSafely(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
