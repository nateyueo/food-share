package com.foodshare.module.site.controller;

import com.foodshare.common.R;
import com.foodshare.module.site.service.SiteConfigService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site-config")
public class SiteConfigController {

    private final SiteConfigService siteConfigService;

    public SiteConfigController(SiteConfigService siteConfigService) {
        this.siteConfigService = siteConfigService;
    }

    @GetMapping("/backgrounds")
    public R<Map<String, String>> backgrounds() {
        return R.success(siteConfigService.getBackgroundConfigs());
    }
}
