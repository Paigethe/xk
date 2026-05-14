package com.literature.controller;

import com.literature.common.Result;
import com.literature.service.LikeRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 点赞记录控制器
 */
@RestController
@RequestMapping("/like")
@RequiredArgsConstructor
public class LikeRecordController {

    private final LikeRecordService likeRecordService;

    /**
     * 点赞或取消点赞
     */
    @PostMapping("/{targetId}/{targetType}")
    public Result<Boolean> toggleLike(
            @PathVariable Long targetId,
            @PathVariable String targetType,
            HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                return Result.unauthorized();
            }

            boolean isLiked = likeRecordService.toggleLike(userId, targetId, targetType);
            return Result.success(isLiked);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查是否已点赞
     */
    @GetMapping("/check/{targetId}/{targetType}")
    public Result<Boolean> checkLike(
            @PathVariable Long targetId,
            @PathVariable String targetType,
            HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                return Result.unauthorized();
            }

            boolean hasLiked = likeRecordService.hasLiked(userId, targetId, targetType);
            return Result.success(hasLiked);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取点赞数量
     */
    @GetMapping("/count/{targetId}/{targetType}")
    public Result<Long> getLikeCount(
            @PathVariable Long targetId,
            @PathVariable String targetType) {
        try {
            long count = likeRecordService.getLikeCount(targetId, targetType);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
