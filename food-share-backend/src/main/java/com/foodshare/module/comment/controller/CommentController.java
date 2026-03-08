package com.foodshare.module.comment.controller;

import com.foodshare.common.R;
import com.foodshare.module.comment.dto.CreateCommentRequest;
import com.foodshare.module.comment.service.CommentService;
import com.foodshare.module.comment.vo.CommentVO;
import com.foodshare.security.AuthContext;
import com.foodshare.security.LoginRequired;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/comment")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/{foodId}")
    public R<List<CommentVO>> list(@PathVariable Long foodId) {
        Long currentUserId = AuthContext.get() == null ? null : AuthContext.get().userId();
        return R.success(commentService.listComments(foodId, currentUserId));
    }

    @LoginRequired
    @PostMapping
    public R<CommentVO> create(@Valid @RequestBody CreateCommentRequest request) {
        return R.success(commentService.createComment(request, AuthContext.getUserId()));
    }

    @LoginRequired
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        commentService.deleteOwnComment(id, AuthContext.getUserId());
        return R.success();
    }
}
