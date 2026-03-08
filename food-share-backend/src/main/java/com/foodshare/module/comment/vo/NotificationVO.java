package com.foodshare.module.comment.vo;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class NotificationVO {

    private Long id;
    private Long userId;
    private Long senderId;
    private String senderNickname;
    private String senderAvatar;
    private Integer type;
    private String content;
    private Long targetId;
    private Integer isRead;
    private LocalDateTime createTime;
}