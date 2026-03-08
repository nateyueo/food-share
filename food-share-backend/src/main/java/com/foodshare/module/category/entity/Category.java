package com.foodshare.module.category.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("category")
public class Category {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String icon;
    @TableField("sort_order")
    private Integer sort;
    private Integer status;
    @TableField("parent_id")
    private Long parentId;
    @TableField("created_at")
    private LocalDateTime createTime;
}
