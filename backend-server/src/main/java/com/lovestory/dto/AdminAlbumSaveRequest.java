package com.lovestory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminAlbumSaveRequest {

    @NotBlank
    private String imgDatd;

    @NotBlank
    private String imgText;

    @NotBlank
    private String imgUrl;
}
