package com.foodshare.module.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SaveCategoryRequest {

    @NotBlank(message = "分类名称不能为空")
    private String name;
    private String icon;
    private Integer sort;
    private Integer status;
    private Long parentId;
}