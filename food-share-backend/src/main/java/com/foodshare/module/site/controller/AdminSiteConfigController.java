package com.foodshare.module.site.controller;

import com.foodshare.common.R;
import com.foodshare.module.site.dto.UpdateSiteBackgroundRequest;
import com.foodshare.module.site.service.SiteConfigService;
import com.foodshare.module.site.vo.SiteBackgroundVO;
import com.foodshare.security.AdminRequired;
import com.foodshare.utils.FileUtil;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@AdminRequired
@Validated
@RestController
@RequestMapping("/api/admin/site-config")
public class AdminSiteConfigController {

    private final SiteConfigService siteConfigService;
    private final FileUtil fileUtil;

    public AdminSiteConfigController(SiteConfigService siteConfigService, FileUtil fileUtil) {
        this.siteConfigService = siteConfigService;
        this.fileUtil = fileUtil;
    }

    @GetMapping("/backgrounds")
    public R<List<SiteBackgroundVO>> backgrounds() {
        return R.success(siteConfigService.listBackgroundConfigs());
    }

    @PutMapping("/background")
    public R<SiteBackgroundVO> updateBackground(@Valid @RequestBody UpdateSiteBackgroundRequest request) {
        return R.success(siteConfigService.updateBackgroundConfig(request));
    }

    @PostMapping(value = "/background/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> uploadBackground(@RequestParam("file") MultipartFile file) {
        return R.success(fileUtil.save(file, "background"));
    }
}
