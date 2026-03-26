package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lovestory.entity.AiPersonalityProfile;
import com.lovestory.mapper.AiPersonalityProfileMapper;
import com.lovestory.service.SimulatorPersonalityService;
import com.lovestory.vo.SimulatorPersonalityOptionVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
/**
 * 文件总结：
 * 模拟器性格配置服务，提供可选项查询与开局性格解析。
 */
public class SimulatorPersonalityServiceImpl implements SimulatorPersonalityService {

    private final AiPersonalityProfileMapper aiPersonalityProfileMapper;

    public SimulatorPersonalityServiceImpl(AiPersonalityProfileMapper aiPersonalityProfileMapper) {
        this.aiPersonalityProfileMapper = aiPersonalityProfileMapper;
    }

    @Override
    public AiPersonalityProfile getEnabledProfile(String gender, Long personalityId) {
        if (!StringUtils.hasText(gender) || personalityId == null || personalityId <= 0) {
            return null;
        }
        return aiPersonalityProfileMapper.selectOne(new LambdaQueryWrapper<AiPersonalityProfile>()
                .eq(AiPersonalityProfile::getEnabled, 1)
                .eq(AiPersonalityProfile::getGender, normalize(gender))
                .eq(AiPersonalityProfile::getId, personalityId)
                .last("limit 1"));
    }

    @Override
    public List<SimulatorPersonalityOptionVO> listEnabledOptions(String gender) {
        LambdaQueryWrapper<AiPersonalityProfile> wrapper = new LambdaQueryWrapper<AiPersonalityProfile>()
                .eq(AiPersonalityProfile::getEnabled, 1)
                .orderByAsc(AiPersonalityProfile::getSortOrder)
                .orderByAsc(AiPersonalityProfile::getId);

        if (StringUtils.hasText(gender)) {
            wrapper.eq(AiPersonalityProfile::getGender, normalize(gender));
        }

        List<AiPersonalityProfile> records = aiPersonalityProfileMapper.selectList(wrapper);
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }

        return records.stream()
            .map(item -> new SimulatorPersonalityOptionVO(item.getId(), item.getPersonalityName(), item.getGender()))
                .collect(Collectors.toList());
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
