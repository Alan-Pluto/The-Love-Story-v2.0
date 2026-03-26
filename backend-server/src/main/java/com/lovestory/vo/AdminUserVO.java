package com.lovestory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminUserVO {
    private Long id;
    private String username;
    private String email;
    private Boolean isAdmin;
    private String createdAt;
    private String updatedAt;
}
