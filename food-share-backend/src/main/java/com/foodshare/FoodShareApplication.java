package com.foodshare;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.foodshare.module.**.mapper")
@SpringBootApplication
public class FoodShareApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodShareApplication.class, args);
    }
}
