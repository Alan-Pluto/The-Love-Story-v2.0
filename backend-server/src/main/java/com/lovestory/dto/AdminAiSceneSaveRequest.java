package com.lovestory.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
/**
 * 文件总结：
 * 后台AI场景新增/编辑请求参数。
 */
public class AdminAiSceneSaveRequest {

    @NotBlank
    @Size(max = 100)
    private String category;

    @NotBlank
    @Size(max = 200)
    private String title;

    @NotBlank
    @Size(max = 8000)
    private String userViewPrompt;

    @NotBlank
    @Size(max = 12000)
    private String aiSystemPrompt;

    @NotBlank
    @Size(max = 500)
    private String openingLine;

    @NotEmpty
    private List<@NotBlank String> genders;

    @NotEmpty
    private List<@NotNull Long> personalities;

    @NotNull
    private Boolean enabled;
}
