package com.foodshare.module.food.vo;

import com.foodshare.module.food.dto.FoodIngredientItem;
import com.foodshare.module.food.dto.FoodStepItem;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class FoodDetailVO {

    private Long id;
    private Long userId;
    private String userNickname;
    private String userAvatar;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String cover;
    private String description;
    private Integer cookTime;
    private Integer difficulty;
    private String tags;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private Integer commentCount;
    private Integer status;
    private Boolean liked;
    private Boolean collected;
    private List<String> images;
    private List<FoodIngredientItem> ingredients;
    private List<FoodStepItem> steps;
    private LocalDateTime createTime;
}
