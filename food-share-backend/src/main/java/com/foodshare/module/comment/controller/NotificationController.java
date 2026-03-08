package com.foodshare.module.comment.controller;

import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.common.R;
import com.foodshare.module.comment.dto.NotificationReadRequest;
import com.foodshare.module.comment.service.CommentService;
import com.foodshare.module.comment.vo.NotificationVO;
import com.foodshare.security.AuthContext;
import com.foodshare.security.LoginRequired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    private final CommentService commentService;

    public NotificationController(CommentService commentService) {
        this.commentService = commentService;
    }

    @LoginRequired
    @GetMapping("/list")
    public R<PageResult<NotificationVO>> list(PageQuery pageQuery) {
        return R.success(commentService.listNotifications(AuthContext.getUserId(), pageQuery));
    }

    @LoginRequired
    @PutMapping("/read")
    public R<Void> read(@RequestBody(required = false) NotificationReadRequest request) {
        java.util.List<Long> ids = request == null ? null : request.getIds();
        commentService.markNotificationsRead(AuthContext.getUserId(), ids);
        return R.success();
    }
}
