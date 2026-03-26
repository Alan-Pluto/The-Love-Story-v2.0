package com.lovestory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginVO {
    private Long userId;
    private String username;
    private String token;
    private Boolean needInitCoupleUsers;
    private Boolean needBindAdminEmail;
}
