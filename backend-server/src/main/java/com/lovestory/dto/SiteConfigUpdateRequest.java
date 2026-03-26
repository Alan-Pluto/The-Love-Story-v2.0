package com.lovestory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SiteConfigUpdateRequest {
    @NotBlank
    private String title;
    private String boy;
    private String girl;
    private String logo;
    private String writing;
    private String boyimg;
    private String girlimg;
    private String startTime;
    private String icp;
    private String copyright;
    private String card1;
    private String card2;
    private String card3;
    private String card4;
    private String card5;
    private String deci1;
    private String deci2;
    private String deci3;
    private String deci4;
    private String deci5;
    private String bgimg;
}
