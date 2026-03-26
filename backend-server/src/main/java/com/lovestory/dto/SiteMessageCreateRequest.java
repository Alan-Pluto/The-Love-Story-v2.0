package com.lovestory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SiteMessageCreateRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String qq;

    @NotBlank
    private String text;
}
