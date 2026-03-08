package com.foodshare.module.food.vo;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class FoodSummaryVO {

    private Long id;
    private String title;
    private String cover;
    private String description;
    private Long categoryId;
    private String categoryName;
    private Long userId;
    private String userNickname;
    private String userAvatar;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private Integer commentCount;
    private Integer status;
    private LocalDateTime createTime;
}
