package com.foodshare.common.notification;

import com.foodshare.common.Constants;
import com.foodshare.module.comment.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationFactoryImpl implements NotificationFactory {

    @Override
    public Notification create(NotificationCommand command) {
        Notification notification = new Notification();
        notification.setUserId(command.getUserId());
        notification.setSenderId(command.getSenderId());
        notification.setType(command.getType());
        notification.setContent(command.getContent());
        notification.setTargetId(command.getTargetId());
        notification.setIsRead(Constants.NotificationReadStatus.UNREAD);
        return notification;
    }
}
