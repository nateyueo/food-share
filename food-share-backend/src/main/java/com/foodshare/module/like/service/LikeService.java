package com.foodshare.module.like.service;

public interface LikeService {

    boolean toggleFoodLike(Long foodId, Long userId);

    boolean toggleCommentLike(Long commentId, Long userId);

    boolean hasFoodLike(Long foodId, Long userId);

    boolean hasCommentLike(Long commentId, Long userId);
}
