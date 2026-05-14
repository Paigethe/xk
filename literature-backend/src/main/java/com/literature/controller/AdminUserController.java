package com.literature.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.literature.common.Result;
import com.literature.common.annotation.AdminOnly;
import com.literature.entity.User;
import com.literature.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 管理后台 - 用户管理
 */
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@AdminOnly
public class AdminUserController {

    private final AdminUserService adminUserService;

    /**
     * 分页查询用户
     */
    @GetMapping
    public Result<Page<User>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        return Result.success(adminUserService.listUsers(page, size, keyword, role, status));
    }

    /**
     * 更新用户状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id,
                                       @RequestBody Map<String, Integer> body,
                                       HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("userId");
        adminUserService.toggleStatus(id, body.get("status"), operatorId);
        return Result.success("状态更新成功");
    }

    /**
     * 更新用户角色
     */
    @PutMapping("/{id}/role")
    public Result<String> updateRole(@PathVariable Long id,
                                     @RequestBody Map<String, String> body,
                                     HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("userId");
        adminUserService.updateRole(id, body.get("role"), operatorId);
        return Result.success("角色更新成功");
    }

    /**
     * 重置用户密码（默认重置为 123456）
     */
    @PostMapping("/{id}/reset-password")
    public Result<Map<String, String>> resetPassword(@PathVariable Long id) {
        String newPwd = adminUserService.resetPassword(id);
        return Result.success(Map.of("newPassword", newPwd));
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("userId");
        adminUserService.deleteUser(id, operatorId);
        return Result.success("删除成功");
    }
}
