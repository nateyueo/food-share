package com.foodshare.module.comment.dto;

import java.util.List;
import lombok.Data;

@Data
public class NotificationReadRequest {

    private List<Long> ids;
}