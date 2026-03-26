package com.lovestory.service.simulator;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
/**
 * 文件总结：
 * 哄对象模拟器冲突场景模型，包含筛选标签与场景内容。
 */
public class SimulatorScene {

    private String id;
    private String category;
    private String title;
    private String userViewPrompt;
    private String aiSystemPrompt;
    private String openingLine;
    private List<String> genders;
    private List<String> personalities;
}
