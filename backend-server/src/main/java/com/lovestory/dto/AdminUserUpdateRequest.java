package com.lovestory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class AdminUserUpdateRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    private String password;

    @Email(message = "邮箱格式不正确")
    private String email;
}
