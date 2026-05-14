package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.literature.dto.LoginDTO;
import com.literature.dto.RegisterDTO;
import com.literature.entity.User;
import com.literature.mapper.UserMapper;
import com.literature.utils.JwtUtils;
import com.literature.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 */
@Service
@RequiredArgsConstructor
public class UserService extends ServiceImpl<UserMapper, User> {

    private final JwtUtils jwtUtils;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户登录
     */
    public LoginVO login(LoginDTO loginDTO) {
        // 查询用户
        User user = lambdaQuery()
                .eq(User::getUsername, loginDTO.getUsername())
                .one();

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }

        // 生成token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 返回登录信息
        return new LoginVO(token, user.getId(), user.getUsername(),
                user.getNickname(), user.getAvatar(), user.getRole());
    }

    /**
     * 用户注册
     */
    public void register(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        boolean exists = lambdaQuery()
                .eq(User::getUsername, registerDTO.getUsername())
                .exists();

        if (exists) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (registerDTO.getEmail() != null && !registerDTO.getEmail().isEmpty()) {
            exists = lambdaQuery()
                    .eq(User::getEmail, registerDTO.getEmail())
                    .exists();

            if (exists) {
                throw new RuntimeException("邮箱已被注册");
            }
        }

        // 创建新用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname());
        user.setEmail(registerDTO.getEmail());
        user.setRole("USER");
        user.setStatus(1);

        // 设置默认头像
        if (registerDTO.getAvatar() != null && !registerDTO.getAvatar().isEmpty()) {
            user.setAvatar(registerDTO.getAvatar());
        } else {
            user.setAvatar(com.literature.config.AvatarConfig.getDefaultAvatar());
        }

        save(user);
    }

    /**
     * 根据用户ID获取用户信息
     */
    public User getUserById(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 清空密码字段，不返回给前端
        user.setPassword(null);
        return user;
    }

    /**
     * 更新用户信息
     */
    public void updateUser(User user) {
        User existUser = getById(user.getId());
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 不允许修改用户名、角色和状态
        user.setUsername(null);
        user.setRole(null);
        user.setStatus(null);

        // 如果修改了密码，需要加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }

        updateById(user);
    }
}
