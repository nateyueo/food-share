package com.foodshare.module.site.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.ResultCode;
import com.foodshare.module.site.dto.UpdateSiteBackgroundRequest;
import com.foodshare.module.site.entity.SiteConfig;
import com.foodshare.module.site.mapper.SiteConfigMapper;
import com.foodshare.module.site.service.SiteConfigService;
import com.foodshare.module.site.support.SiteBackgroundRegistry;
import com.foodshare.module.site.vo.SiteBackgroundVO;
import com.foodshare.utils.CacheKeyUtil;
import com.foodshare.utils.RedisUtil;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SiteConfigServiceImpl implements SiteConfigService {

    private static final TypeReference<List<SiteBackgroundVO>> BACKGROUND_LIST_TYPE = new TypeReference<>() { };

    private final SiteConfigMapper siteConfigMapper;
    private final RedisUtil redisUtil;

    public SiteConfigServiceImpl(SiteConfigMapper siteConfigMapper, RedisUtil redisUtil) {
        this.siteConfigMapper = siteConfigMapper;
        this.redisUtil = redisUtil;
    }

    @Override
    public Map<String, String> getBackgroundConfigs() {
        LinkedHashMap<String, String> result = new LinkedHashMap<>();
        for (SiteBackgroundVO item : listBackgroundConfigs()) {
            result.put(item.getConfigKey(), item.getConfigValue());
        }
        return result;
    }

    @Override
    public List<SiteBackgroundVO> listBackgroundConfigs() {
        List<SiteBackgroundVO> cached = redisUtil.getObject(CacheKeyUtil.siteBackgrounds(), BACKGROUND_LIST_TYPE);
        if (cached != null) {
            return cached;
        }
        List<SiteBackgroundVO> backgroundList = loadBackgroundConfigs();
        redisUtil.setObject(CacheKeyUtil.siteBackgrounds(), backgroundList, buildSiteConfigTtl());
        return backgroundList;
    }

    @Override
    @Transactional
    public SiteBackgroundVO updateBackgroundConfig(UpdateSiteBackgroundRequest request) {
        String configKey = request.getConfigKey().trim();
        if (!SiteBackgroundRegistry.contains(configKey)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的背景配置项");
        }
        SiteConfig siteConfig = siteConfigMapper.selectOne(new LambdaQueryWrapper<SiteConfig>()
            .eq(SiteConfig::getConfigKey, configKey)
            .last("limit 1"));
        if (siteConfig == null) {
            siteConfig = new SiteConfig();
            siteConfig.setConfigKey(configKey);
            siteConfigMapper.insert(siteConfig);
        }
        siteConfig.setRemark(SiteBackgroundRegistry.labelOf(configKey));
        siteConfig.setConfigValue(normalizeValue(request.getConfigValue()));
        siteConfigMapper.updateById(siteConfig);
        evictSiteBackgroundCache();
        return new SiteBackgroundVO(configKey, SiteBackgroundRegistry.labelOf(configKey), siteConfig.getConfigValue());
    }

    private List<SiteBackgroundVO> loadBackgroundConfigs() {
        Map<String, SiteConfig> configMap = siteConfigMapper.selectList(new LambdaQueryWrapper<SiteConfig>()
                .in(SiteConfig::getConfigKey, SiteBackgroundRegistry.labels().keySet()))
            .stream()
            .collect(Collectors.toMap(SiteConfig::getConfigKey, config -> config));
        List<SiteBackgroundVO> result = new ArrayList<>();
        for (Map.Entry<String, String> entry : SiteBackgroundRegistry.labels().entrySet()) {
            SiteConfig config = configMap.get(entry.getKey());
            String configValue = config == null ? "" : normalizeValue(config.getConfigValue());
            result.add(new SiteBackgroundVO(entry.getKey(), entry.getValue(), configValue));
        }
        return result;
    }

    private String normalizeValue(String configValue) {
        return configValue == null ? "" : configValue.trim();
    }

    private Duration buildSiteConfigTtl() {
        return Duration.ofMinutes(Constants.Cache.SITE_BACKGROUND_TTL_MINUTES);
    }

    private void evictSiteBackgroundCache() {
        redisUtil.delete(CacheKeyUtil.siteBackgrounds());
    }
}
