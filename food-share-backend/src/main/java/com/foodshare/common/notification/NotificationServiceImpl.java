package com.foodshare.common.notification;

import com.foodshare.module.comment.mapper.NotificationMapper;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final NotificationFactory notificationFactory;

    public NotificationServiceImpl(NotificationMapper notificationMapper, NotificationFactory notificationFactory) {
        this.notificationMapper = notificationMapper;
        this.notificationFactory = notificationFactory;
    }

    @Override
    public void create(NotificationCommand command) {
        if (command.isSkipIfSelf() && Objects.equals(command.getUserId(), command.getSenderId())) {
            return;
        }
        notificationMapper.insert(notificationFactory.create(command));
    }
}
