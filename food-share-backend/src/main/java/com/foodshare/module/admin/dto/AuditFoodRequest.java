package com.foodshare.module.admin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AuditFoodRequest {

    @NotNull(message = "审核状态不能为空")
    private Integer status;

    private String reason;
}