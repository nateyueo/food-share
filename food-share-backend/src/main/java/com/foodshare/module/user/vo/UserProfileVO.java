package com.foodshare.module.user.vo;

import lombok.Data;

@Data
public class UserProfileVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String bio;
    private Integer foodCount;
    private Integer followCount;
    private Integer fansCount;
    private Boolean followed;
}