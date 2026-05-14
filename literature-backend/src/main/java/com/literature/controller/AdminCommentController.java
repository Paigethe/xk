package com.literature.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.literature.common.Result;
import com.literature.common.annotation.AdminOnly;
import com.literature.entity.Comment;
import com.literature.service.AdminCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 - 评论管理
 */
@RestController
@RequestMapping("/admin/comments")
@RequiredArgsConstructor
@AdminOnly
public class AdminCommentController {

    private final AdminCommentService adminCommentService;

    /**
     * 分页查询评论
     */
    @GetMapping
    public Result<Page<Comment>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(adminCommentService.listComments(page, size, keyword, status));
    }

    /**
     * 硬删除评论
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        adminCommentService.hardDelete(id);
        return Result.success("删除成功");
    }
}
