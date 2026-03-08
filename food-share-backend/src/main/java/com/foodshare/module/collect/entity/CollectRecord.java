package com.foodshare.module.collect.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("collect_record")
public class CollectRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long foodId;
    private LocalDateTime createTime;
}