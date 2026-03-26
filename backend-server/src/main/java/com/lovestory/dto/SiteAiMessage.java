package com.lovestory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SiteAiMessage {

    @NotBlank
    private String role;

    @NotBlank
    private String content;
}
