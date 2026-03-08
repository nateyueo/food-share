package com.foodshare.module.admin.vo;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminUserVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private String phone;
    private Integer age;
    private Integer gender;
    private String bio;
    private Integer role;
    private Integer status;
    private Integer foodCount;
    private Integer followCount;
    private Integer fansCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}