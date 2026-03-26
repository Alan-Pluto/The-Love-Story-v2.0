package com.lovestory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminArticleSaveRequest {

    @NotBlank
    private String articletitle;

    @NotBlank
    private String articlename;

    @NotBlank
    private String articletime;

    @NotBlank
    private String articletext;

    @Size(max = 255)
    private String articlebg;
}
