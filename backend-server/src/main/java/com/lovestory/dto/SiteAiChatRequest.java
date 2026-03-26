package com.lovestory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SiteAiChatRequest {

    @NotBlank
    private String message;

    @Valid
    private List<SiteAiMessage> history = new ArrayList<>();

    private List<String> attachmentIds = new ArrayList<>();

    private Integer maxTokens;
}
