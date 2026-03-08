package com.foodshare.module.user.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(max = 32, message = "用户名长度不能超过 32")
    private String username;

    @NotBlank(message = "邮箱不能为空")
    @JsonProperty("email")
    @JsonAlias("email")
    private String email;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度需在 6 到 32 位之间")
    @JsonProperty("password")
    private String password;

    @NotBlank(message = "确认密码不能为空")
    @JsonProperty("confirm_password")
    @JsonAlias("confirmPassword")
    private String confirmPassword;

    private String nickname;
}