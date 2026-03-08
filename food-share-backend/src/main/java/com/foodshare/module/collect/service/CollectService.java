package com.foodshare.module.collect.service;

public interface CollectService {

    boolean toggleCollect(Long foodId, Long userId);

    boolean hasCollected(Long foodId, Long userId);
}
