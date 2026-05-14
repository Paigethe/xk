package com.literature.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.literature.common.Result;
import com.literature.entity.Comment;
import com.literature.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 评论控制器
 */
@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /**
     * 分页查询评论列表
     */
    @GetMapping("/list")
    public Result<Page<Comment>> getCommentList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam Long literatureId) {
        try {
            Page<Comment> result = commentService.getCommentList(page, size, literatureId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取评论的回复列表
     */
    @GetMapping("/replies")
    public Result<List<Comment>> getReplies(@RequestParam Long parentId) {
        try {
            List<Comment> result = commentService.getReplies(parentId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 添加评论
     */
    @PostMapping("/add")
    public Result<String> addComment(@RequestBody Comment comment, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                return Result.unauthorized();
            }

            // 设置评论用户ID
            comment.setUserId(userId);

            commentService.addComment(comment);
            return Result.success("评论成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteComment(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            String role = (String) request.getAttribute("role");

            if (userId == null) {
                return Result.unauthorized();
            }

            commentService.deleteComment(id, userId, role);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
