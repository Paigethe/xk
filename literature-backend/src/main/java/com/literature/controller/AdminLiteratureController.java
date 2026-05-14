package com.literature.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.literature.common.Result;
import com.literature.common.annotation.AdminOnly;
import com.literature.dto.AuditDTO;
import com.literature.entity.Literature;
import com.literature.service.AdminLiteratureService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 管理后台 - 作品管理
 */
@RestController
@RequestMapping("/admin/literatures")
@RequiredArgsConstructor
@AdminOnly
public class AdminLiteratureController {

    private final AdminLiteratureService adminLiteratureService;

    /**
     * 分页查询作品（管理视角，含草稿/待审核/已拒绝）
     */
    @GetMapping
    public Result<Page<Literature>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String auditStatus,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long creatorId) {
        return Result.success(adminLiteratureService.listLiteratures(
                page, size, auditStatus, type, keyword, creatorId));
    }

    /**
     * 审核作品
     */
    @PostMapping("/{id}/audit")
    public Result<String> audit(@PathVariable Long id,
                                @Validated @RequestBody AuditDTO dto,
                                HttpServletRequest request) {
        Long auditorId = (Long) request.getAttribute("userId");
        adminLiteratureService.audit(id, dto, auditorId);
        return Result.success("审核完成");
    }

    /**
     * 强制删除作品
     */
    @DeleteMapping("/{id}")
    public Result<String> forceDelete(@PathVariable Long id, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("userId");
        adminLiteratureService.forceDelete(id, operatorId);
        return Result.success("删除成功");
    }
}
