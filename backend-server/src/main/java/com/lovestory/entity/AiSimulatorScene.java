package com.lovestory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_simulator_scene")
/**
 * 文件总结：
 * 哄对象模拟器场景实体，映射数据库中的场景配置。
 */
public class AiSimulatorScene {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String category;

    private String title;

    private String userViewPrompt;

    private String aiSystemPrompt;

    private String openingLine;

    private String genders;

    private String personalities;

    private Integer enabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
