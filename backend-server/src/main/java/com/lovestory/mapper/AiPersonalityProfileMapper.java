package com.lovestory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lovestory.entity.AiPersonalityProfile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
/**
 * 文件总结：
 * AI性格设定Mapper，提供性格配置数据访问能力。
 */
public interface AiPersonalityProfileMapper extends BaseMapper<AiPersonalityProfile> {
}
