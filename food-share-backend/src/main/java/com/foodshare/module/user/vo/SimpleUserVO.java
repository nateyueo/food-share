package com.foodshare.module.user.vo;

import lombok.Data;

@Data
public class SimpleUserVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private Integer role;
    private Integer status;
}