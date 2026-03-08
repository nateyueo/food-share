package com.foodshare.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String API_VERSION = "1.0.0";

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info().title("FoodShare API").version(API_VERSION).description("食品分享平台后端接口"));
    }
}
