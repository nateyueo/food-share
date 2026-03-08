package com.foodshare.module.user.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ForgotPasswordResetRequest {

    @NotBlank(message = "重置凭证不能为空")
    @JsonProperty("reset_ticket")
    @JsonAlias("resetTicket")
    private String resetTicket;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 32, message = "新密码长度需在 6 到 32 位之间")
    @JsonProperty("new_password")
    @JsonAlias("newPassword")
    private String newPassword;

    @NotBlank(message = "确认密码不能为空")
    @JsonProperty("confirm_password")
    @JsonAlias("confirmPassword")
    private String confirmPassword;
}