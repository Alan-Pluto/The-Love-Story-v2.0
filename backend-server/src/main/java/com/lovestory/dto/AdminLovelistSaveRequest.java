package com.lovestory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminLovelistSaveRequest {

    @NotNull
    private Integer icon;

    @NotBlank
    private String eventname;

    private String imgurl;
}
