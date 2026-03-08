package com.foodshare.utils;

public final class CacheKeyUtil {

    private static final String PREFIX = "foodshare:";
    private static final String CATEGORY_ENABLED_KEY = PREFIX + "category:enabled";
    private static final String CATEGORY_ALL_KEY = PREFIX + "category:all";
    private static final String SITE_BACKGROUNDS_KEY = PREFIX + "site:backgrounds";
    private static final String HOT_FOODS_KEY = PREFIX + "food:hot";

    private CacheKeyUtil() {
    }

    public static String enabledCategories() {
        return CATEGORY_ENABLED_KEY;
    }

    public static String allCategories() {
        return CATEGORY_ALL_KEY;
    }

    public static String siteBackgrounds() {
        return SITE_BACKGROUNDS_KEY;
    }

    public static String hotFoods() {
        return HOT_FOODS_KEY;
    }
}
