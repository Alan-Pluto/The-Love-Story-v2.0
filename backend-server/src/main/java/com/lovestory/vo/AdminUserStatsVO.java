package com.lovestory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminUserStatsVO {
    private Long totalUsers;
    private Long coupleUsers;
    private Integer maxCoupleUsers;
    private Boolean canCreateCoupleUsers;
    private Boolean adminEmailConfigured;
}
