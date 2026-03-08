package com.foodshare.module.food.dto;

import com.foodshare.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class FoodQueryRequest extends PageQuery {

    private Long categoryId;
    private String keyword;
    private String sort;
    private Integer status;
    private Long userId;
}
