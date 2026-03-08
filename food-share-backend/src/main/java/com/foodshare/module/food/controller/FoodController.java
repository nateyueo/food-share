package com.foodshare.module.food.controller;

import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.common.R;
import com.foodshare.module.food.dto.FoodQueryRequest;
import com.foodshare.module.food.dto.SaveFoodRequest;
import com.foodshare.module.food.service.FoodService;
import com.foodshare.module.food.vo.FoodDetailVO;
import com.foodshare.module.food.vo.FoodSummaryVO;
import com.foodshare.security.AuthContext;
import com.foodshare.security.LoginRequired;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@RequestMapping("/api/food")
public class FoodController {

    private final FoodService foodService;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    @GetMapping("/list")
    public R<PageResult<FoodSummaryVO>> list(FoodQueryRequest request) {
        return R.success(foodService.listPublicFoods(request));
    }

    @GetMapping("/hot")
    public R<List<FoodSummaryVO>> hot() {
        return R.success(foodService.listHotFoods());
    }

    @LoginRequired
    @GetMapping("/recommend")
    public R<List<FoodSummaryVO>> recommend() {
        return R.success(foodService.recommendFoods(AuthContext.getUserId()));
    }

    @GetMapping("/search")
    public R<PageResult<FoodSummaryVO>> search(FoodQueryRequest request) {
        return R.success(foodService.listPublicFoods(request));
    }

    @GetMapping("/{id}")
    public R<FoodDetailVO> detail(@PathVariable Long id) {
        Long currentUserId = AuthContext.get() == null ? null : AuthContext.get().userId();
        return R.success(foodService.getFoodDetail(id, currentUserId));
    }

    @LoginRequired
    @PostMapping
    public R<Long> create(@Valid @RequestBody SaveFoodRequest request) {
        return R.success(foodService.createFood(request, AuthContext.getUserId()));
    }

    @LoginRequired
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody SaveFoodRequest request) {
        foodService.updateFood(id, request, AuthContext.getUserId());
        return R.success();
    }

    @LoginRequired
    @PutMapping("/{id}/off-shelf")
    public R<Void> offShelf(@PathVariable Long id) {
        foodService.offShelfFood(id, AuthContext.getUserId());
        return R.success();
    }

    @LoginRequired
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        foodService.deleteFood(id, AuthContext.getUserId());
        return R.success();
    }

    @LoginRequired
    @GetMapping("/my")
    public R<PageResult<FoodSummaryVO>> myFoods(PageQuery pageQuery) {
        return R.success(foodService.listMyFoods(AuthContext.getUserId(), pageQuery));
    }

    @LoginRequired
    @GetMapping("/collected")
    public R<PageResult<FoodSummaryVO>> collectedFoods(PageQuery pageQuery) {
        return R.success(foodService.listCollectedFoods(AuthContext.getUserId(), pageQuery));
    }

    @LoginRequired
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> uploadImage(@RequestParam("file") MultipartFile file) {
        return R.success(foodService.uploadFoodImage(file));
    }
}