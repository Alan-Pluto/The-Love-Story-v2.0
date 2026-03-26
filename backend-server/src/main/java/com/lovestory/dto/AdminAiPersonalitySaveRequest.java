package com.lovestory.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
/**
 * 文件总结：
 * 后台AI性格新增/编辑请求参数。
 */
public class AdminAiPersonalitySaveRequest {

    @NotBlank
    @Size(max = 100)
    private String personalityName;

    @NotBlank
    @Pattern(regexp = "female|male")
    private String gender;

    @NotBlank
    @Size(max = 8000)
    private String personalityPrompt;

    @NotNull
    @Min(0)
    @Max(999)
    private Integer sortOrder;

    @NotNull
    private Boolean enabled;
}
