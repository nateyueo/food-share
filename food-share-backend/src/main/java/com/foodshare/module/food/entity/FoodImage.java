package com.foodshare.module.food.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("food_image")
public class FoodImage {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long foodId;
    private String url;
    private Integer sort;
}