package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.literature.entity.User;
import com.literature.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理员 - 用户管理服务
 */
@Service
@RequiredArgsConstructor
public class AdminUserService {

    private static final String ROLE_USER = "USER";
    private static final String ROLE_ADMIN = "ADMIN";
    private static final String DEFAULT_RESET_PASSWORD = "123456";

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 分页搜索用户
     */
    public Page<User> listUsers(Integer page, Integer size, String keyword, String role, Integer status) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword));
        }
        if (role != null && !role.isEmpty()) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> result = userMapper.selectPage(pageParam, wrapper);

        // 隐藏密码哈希
        if (result.getRecords() != null) {
            result.getRecords().forEach(u -> u.setPassword(null));
        }
        return result;
    }

    /**
     * 切换用户状态（启用 / 禁用）
     */
    @Transactional
    public void toggleStatus(Long targetUserId, Integer status, Long operatorId) {
        if (status == null || (status != 0 && status != 1)) {
            throw new RuntimeException("状态值非法");
        }
        User user = userMapper.selectById(targetUserId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (targetUserId.equals(operatorId)) {
            throw new RuntimeException("不能修改自己的账号状态");
        }
        if (ROLE_ADMIN.equals(user.getRole()) && status == 0) {
            throw new RuntimeException("不能禁用管理员账号");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    /**
     * 修改用户角色（仅可在 USER/ADMIN 之间切换）
     */
    @Transactional
    public void updateRole(Long targetUserId, String newRole, Long operatorId) {
        if (!ROLE_USER.equals(newRole) && !ROLE_ADMIN.equals(newRole)) {
            throw new RuntimeException("角色值非法");
        }
        if (targetUserId.equals(operatorId)) {
            throw new RuntimeException("不能修改自己的角色");
        }
        User user = userMapper.selectById(targetUserId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setRole(newRole);
        userMapper.updateById(user);
    }

    /**
     * 重置用户密码为默认值 123456
     */
    @Transactional
    public String resetPassword(Long targetUserId) {
        User user = userMapper.selectById(targetUserId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(DEFAULT_RESET_PASSWORD));
        userMapper.updateById(user);
        return DEFAULT_RESET_PASSWORD;
    }

    /**
     * 删除用户
     */
    @Transactional
    public void deleteUser(Long targetUserId, Long operatorId) {
        if (targetUserId.equals(operatorId)) {
            throw new RuntimeException("不能删除自己的账号");
        }
        User user = userMapper.selectById(targetUserId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (ROLE_ADMIN.equals(user.getRole())) {
            throw new RuntimeException("不能删除管理员账号");
        }
        userMapper.deleteById(targetUserId);
    }
}
