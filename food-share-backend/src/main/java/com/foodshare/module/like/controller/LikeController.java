package com.foodshare.module.like.controller;

import com.foodshare.common.R;
import com.foodshare.module.like.service.LikeService;
import com.foodshare.security.AuthContext;
import com.foodshare.security.LoginRequired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/like")
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @LoginRequired
    @PostMapping("/food/{id}")
    public R<Boolean> toggleFoodLike(@PathVariable Long id) {
        return R.success(likeService.toggleFoodLike(id, AuthContext.getUserId()));
    }

    @LoginRequired
    @PostMapping("/comment/{id}")
    public R<Boolean> toggleCommentLike(@PathVariable Long id) {
        return R.success(likeService.toggleCommentLike(id, AuthContext.getUserId()));
    }
}
