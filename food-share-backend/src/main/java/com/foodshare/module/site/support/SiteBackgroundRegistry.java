package com.foodshare.module.site.support;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SiteBackgroundRegistry {

    private static final Map<String, String> LABELS = buildLabels();

    private SiteBackgroundRegistry() {
    }

    public static Map<String, String> labels() {
        return LABELS;
    }

    public static boolean contains(String configKey) {
        return LABELS.containsKey(configKey);
    }

    public static String labelOf(String configKey) {
        return LABELS.get(configKey);
    }

    private static Map<String, String> buildLabels() {
        LinkedHashMap<String, String> labels = new LinkedHashMap<>();
        labels.put("home_background", "首页背景图");
        labels.put("food_list_background", "食谱列表背景图");
        labels.put("food_detail_background", "食谱详情背景图");
        labels.put("food_publish_background", "发布食谱背景图");
        labels.put("login_background", "登录页背景图");
        labels.put("register_background", "注册页背景图");
        labels.put("user_center_background", "个人中心背景图");
        return Collections.unmodifiableMap(labels);
    }
}
