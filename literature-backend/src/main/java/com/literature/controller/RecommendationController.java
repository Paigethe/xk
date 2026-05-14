package com.literature.controller;

import com.literature.common.Result;
import com.literature.entity.Literature;
import com.literature.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 推荐控制器
 */
@RestController
@RequestMapping("/recommendation")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    /**
     * 获取用户个性化推荐（混合推荐策略）
     * 50% 基于用户协同过滤 + 30% 基于物品协同过滤 + 20% 热门推荐
     */
    @GetMapping("/personalized")
    public Result<List<Literature>> getPersonalizedRecommendations(
            HttpServletRequest request,
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            // 从请求属性中获取用户ID（由JwtInterceptor设置）
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                // 未登录用户返回热门推荐
                List<Literature> hotRecommendations = recommendationService.getHotRecommendations(limit);
                return Result.success(hotRecommendations);
            }

            List<Literature> recommendations = recommendationService.getMixedRecommendations(userId, limit);
            return Result.success(recommendations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取热门推荐
     * 基于浏览量、点赞量、评论量综合计算
     */
    @GetMapping("/hot")
    public Result<List<Literature>> getHotRecommendations(
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Literature> recommendations = recommendationService.getHotRecommendations(limit);
            return Result.success(recommendations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 基于用户的协同过滤推荐
     * 找到与当前用户兴趣相似的其他用户，推荐他们喜欢但当前用户未看过的作品
     */
    @GetMapping("/user-cf")
    public Result<List<Literature>> getUserBasedRecommendations(
            HttpServletRequest request,
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            // 从请求属性中获取用户ID（由JwtInterceptor设置）
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                return Result.unauthorized();
            }

            List<Literature> recommendations = recommendationService.recommendByUserCollaborativeFiltering(userId, limit);
            return Result.success(recommendations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 基于物品的协同过滤推荐
     * 推荐与用户喜欢的作品相似的其他作品
     */
    @GetMapping("/item-cf")
    public Result<List<Literature>> getItemBasedRecommendations(
            HttpServletRequest request,
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            // 从请求属性中获取用户ID（由JwtInterceptor设置）
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                return Result.unauthorized();
            }

            List<Literature> recommendations = recommendationService.recommendByItemCollaborativeFiltering(userId, limit);
            return Result.success(recommendations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 清除用户推荐缓存
     * 用户点赞新作品后可调用此接口刷新推荐
     */
    @PostMapping("/clear-cache")
    public Result<String> clearUserRecommendCache(HttpServletRequest request) {
        try {
            // 从请求属性中获取用户ID（由JwtInterceptor设置）
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                return Result.unauthorized();
            }

            recommendationService.clearUserRecommendCache(userId);
            return Result.success("缓存清除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
