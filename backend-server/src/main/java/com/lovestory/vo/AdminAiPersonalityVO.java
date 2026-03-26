package com.lovestory.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
/**
 * 文件总结：
 * 后台AI性格展示结构。
 */
public class AdminAiPersonalityVO {

    private Long id;

    private String personalityName;

    private String gender;

    private String personalityPrompt;

    private Integer sortOrder;

    private Boolean enabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
