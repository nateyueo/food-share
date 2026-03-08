package com.foodshare.module.food.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

@Data
public class SaveFoodRequest {

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotNull(message = "分类不能为空")
    @JsonProperty("category_id")
    @JsonAlias("categoryId")
    private Long categoryId;

    private String description;
    private String cover;
    @JsonProperty("cook_time")
    @JsonAlias("cookTime")
    private Integer cookTime;
    private Integer difficulty;
    private String tags;
    private List<FoodIngredientItem> ingredients;
    private List<FoodStepItem> steps;
}
