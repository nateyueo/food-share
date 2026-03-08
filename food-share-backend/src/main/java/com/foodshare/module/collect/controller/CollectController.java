package com.foodshare.module.collect.controller;

import com.foodshare.common.R;
import com.foodshare.module.collect.service.CollectService;
import com.foodshare.security.AuthContext;
import com.foodshare.security.LoginRequired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/collect")
public class CollectController {

    private final CollectService collectService;

    public CollectController(CollectService collectService) {
        this.collectService = collectService;
    }

    @LoginRequired
    @PostMapping("/{foodId}")
    public R<Boolean> toggleCollect(@PathVariable Long foodId) {
        return R.success(collectService.toggleCollect(foodId, AuthContext.getUserId()));
    }
}
