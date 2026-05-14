package com.literature.controller;

import com.literature.common.Result;
import com.literature.common.annotation.AdminOnly;
import com.literature.entity.Literature;
import com.literature.service.AdminStatsService;
import com.literature.vo.OverviewStatsVO;
import com.literature.vo.TrendPointVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理后台 - 数据统计
 */
@RestController
@RequestMapping("/admin/stats")
@RequiredArgsConstructor
@AdminOnly
public class AdminStatsController {

    private final AdminStatsService adminStatsService;

    /**
     * 总览数据
     */
    @GetMapping("/overview")
    public Result<OverviewStatsVO> overview() {
        return Result.success(adminStatsService.overview());
    }

    /**
     * 趋势数据
     *
     * @param dimension user / literature / comment / like
     * @param days 天数（默认 7 天，最大 90 天）
     */
    @GetMapping("/trend")
    public Result<List<TrendPointVO>> trend(
            @RequestParam(defaultValue = "user") String dimension,
            @RequestParam(defaultValue = "7") Integer days) {
        return Result.success(adminStatsService.trend(dimension, days));
    }

    /**
     * 热门作品 Top N
     */
    @GetMapping("/top-literatures")
    public Result<List<Literature>> topLiteratures(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(adminStatsService.topLiteratures(limit));
    }
}
