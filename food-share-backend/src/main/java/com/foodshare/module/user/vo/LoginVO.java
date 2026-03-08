package com.foodshare.module.user.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private UserInfoVO user;
}