package com.literature.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.literature.common.Result;
import com.literature.common.exception.UnauthorizedException;
import com.literature.entity.Literature;
import com.literature.service.LiteratureService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 文学作品控制器
 */
@RestController
@RequestMapping("/literature")
@RequiredArgsConstructor
public class LiteratureController {

    private final LiteratureService literatureService;

    /**
     * 分页查询文学作品列表
     */
    @GetMapping("/list")
    public Result<Page<Literature>> getLiteratureList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        Page<Literature> result = literatureService.getLiteratureList(page, size, type, category, keyword);
        return Result.success(result);
    }

    /**
     * 获取作品详情
     */
    @GetMapping("/{id}")
    public Result<Literature> getLiteratureById(@PathVariable Long id) {
        Literature literature = literatureService.getLiteratureById(id);
        return Result.success(literature);
    }

    /**
     * 创建或更新作品
     */
    @PostMapping("/save")
    public Result<String> saveOrUpdateLiterature(@RequestBody Literature literature, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        if (userId == null) {
            throw new UnauthorizedException();
        }

        // 新建作品时强制绑定当前用户为作者
        if (literature.getId() == null) {
            literature.setCreatorId(userId);
        }

        literatureService.saveOrUpdateLiterature(literature, userId, role);
        return Result.success("保存成功，等待管理员审核");
    }

    /**
     * 删除作品
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteLiterature(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        if (userId == null) {
            throw new UnauthorizedException();
        }

        literatureService.deleteLiterature(id, userId, role);
        return Result.success("删除成功");
    }

    /**
     * 获取我的作品列表
     */
    @GetMapping("/my")
    public Result<Page<Literature>> getMyLiteratureList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam Long creatorId) {
        Page<Literature> result = literatureService.getMyLiteratureList(page, size, creatorId);
        return Result.success(result);
    }

    /**
     * 点赞作品
     */
    @PostMapping("/{id}/like")
    public Result<String> likeLiterature(@PathVariable Long id) {
        literatureService.likeLiterature(id);
        return Result.success("点赞成功");
    }

    /**
     * 取消点赞作品
     */
    @DeleteMapping("/{id}/like")
    public Result<String> unlikeLiterature(@PathVariable Long id) {
        literatureService.unlikeLiterature(id);
        return Result.success("取消点赞成功");
    }
}
