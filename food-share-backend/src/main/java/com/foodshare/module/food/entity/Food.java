package com.foodshare.module.food.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("food")
public class Food {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long categoryId;
    private String title;
    private String cover;
    private String description;
    private String content;
    private String ingredients;
    private Integer cookTime;
    private Integer difficulty;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private Integer commentCount;
    private Integer status;
    private Integer isTop;
    private String tags;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
