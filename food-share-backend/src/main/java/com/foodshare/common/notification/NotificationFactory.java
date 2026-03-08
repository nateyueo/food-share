package com.foodshare.common.notification;

import com.foodshare.module.comment.entity.Notification;

public interface NotificationFactory {
    Notification create(NotificationCommand command);
}
