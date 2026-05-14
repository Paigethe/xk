package com.literature.controller;

import com.literature.common.Result;
import com.literature.entity.ReadHistory;
import com.literature.service.ReadHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 阅读历史控制器
 */
@RestController
@RequestMapping("/read-history")
@RequiredArgsConstructor
public class ReadHistoryController {

    private final ReadHistoryService readHistoryService;

    /**
     * 保存或更新阅读进度
     */
    @PostMapping("/save")
    public Result<String> saveProgress(
            @RequestParam Long literatureId,
            @RequestParam(required = false) Integer progress,
            @RequestParam(required = false) Integer readDuration,
            HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                return Result.unauthorized();
            }

            readHistoryService.saveOrUpdateProgress(userId, literatureId, progress, readDuration);
            return Result.success("保存成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户的阅读历史列表
     */
    @GetMapping("/list")
    public Result<List<ReadHistory>> getReadHistoryList(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                return Result.unauthorized();
            }

            List<ReadHistory> historyList = readHistoryService.getUserReadHistory(userId);
            return Result.success(historyList);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户对某作品的阅读进度
     */
    @GetMapping("/progress/{literatureId}")
    public Result<ReadHistory> getReadProgress(
            @PathVariable Long literatureId,
            HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                return Result.unauthorized();
            }

            ReadHistory readHistory = readHistoryService.getReadProgress(userId, literatureId);
            return Result.success(readHistory);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除阅读历史
     */
    @DeleteMapping("/{literatureId}")
    public Result<String> deleteReadHistory(
            @PathVariable Long literatureId,
            HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                return Result.unauthorized();
            }

            readHistoryService.deleteReadHistory(userId, literatureId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
