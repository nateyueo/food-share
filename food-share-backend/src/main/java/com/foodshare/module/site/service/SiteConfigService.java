package com.foodshare.module.site.service;

import com.foodshare.module.site.dto.UpdateSiteBackgroundRequest;
import com.foodshare.module.site.vo.SiteBackgroundVO;
import java.util.List;
import java.util.Map;

public interface SiteConfigService {

    Map<String, String> getBackgroundConfigs();

    List<SiteBackgroundVO> listBackgroundConfigs();

    SiteBackgroundVO updateBackgroundConfig(UpdateSiteBackgroundRequest request);
}
