package com.foodshare.module.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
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