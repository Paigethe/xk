package com.literature.controller;

import com.literature.common.Result;
import com.literature.config.AvatarConfig;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 头像控制器
 */
@RestController
@RequestMapping("/avatar")
public class AvatarController {

    /**
     * 获取所有系统头像
     */
    @GetMapping("/list")
    public Result<List<String>> getAvatarList() {
        return Result.success(AvatarConfig.getAllAvatars());
    }

    /**
     * 获取默认头像
     */
    @GetMapping("/default")
    public Result<String> getDefaultAvatar() {
        return Result.success(AvatarConfig.getDefaultAvatar());
    }
}
