package com.foodshare.module.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserInfoRequest {

    private static final int NICKNAME_MAX = 32;
    private static final int EMAIL_MAX = 64;
    private static final int PHONE_MAX = 16;
    private static final int BIO_MAX = 200;
    private static final int AGE_MIN = 0;
    private static final int AGE_MAX = 150;

    @Size(max = NICKNAME_MAX, message = "昵称长度不能超过32")
    private String nickname;

    @Size(max = EMAIL_MAX, message = "邮箱长度不能超过64")
    private String email;

    @Size(max = PHONE_MAX, message = "手机号长度不能超过16")
    private String phone;

    @Min(AGE_MIN)
    @Max(AGE_MAX)
    private Integer age;

    private Integer gender;

    @Size(max = BIO_MAX, message = "个人简介长度不能超过200")
    private String bio;
}