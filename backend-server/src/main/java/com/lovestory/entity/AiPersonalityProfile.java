package com.lovestory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_personality_profile")
/**
 * 文件总结：
 * AI性格设定实体，存储每种性格的行为提示词与启用状态。
 */
public class AiPersonalityProfile {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String personalityName;

    private String gender;

    private String personalityPrompt;

    private Integer sortOrder;

    private Integer enabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
