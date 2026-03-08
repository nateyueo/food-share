package com.foodshare.module.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ImportAvatarRequest {

    @NotBlank(message = "图片地址不能为空")
    private String url;
}