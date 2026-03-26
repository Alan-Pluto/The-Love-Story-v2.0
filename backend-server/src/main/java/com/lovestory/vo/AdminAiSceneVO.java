package com.lovestory.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
/**
 * 文件总结：
 * 后台AI场景展示结构，提供场景配置列表与编辑回填信息。
 */
public class AdminAiSceneVO {

    private Long id;

    private String category;

    private String title;

    private String userViewPrompt;

    private String aiSystemPrompt;

    private String openingLine;

    private List<String> genders = new ArrayList<>();

    private List<Long> personalities = new ArrayList<>();

    private Boolean enabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
