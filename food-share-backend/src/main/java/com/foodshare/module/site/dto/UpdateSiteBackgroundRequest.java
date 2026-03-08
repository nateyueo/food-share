package com.foodshare.module.site.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateSiteBackgroundRequest {

    @NotBlank(message = "配置键不能为空")
    @JsonProperty("config_key")
    @JsonAlias("configKey")
    private String configKey;

    @JsonProperty("config_value")
    @JsonAlias("configValue")
    private String configValue;
}
