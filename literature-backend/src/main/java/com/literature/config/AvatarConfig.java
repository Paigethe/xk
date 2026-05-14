package com.literature.config;

import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

/**
 * 头像配置
 */
@Configuration
public class AvatarConfig {

    /**
     * 系统默认头像列表
     * 使用本地存储的头像文件
     * 采用 notionists 风格 - 简洁现代的设计
     */
    public static final List<String> DEFAULT_AVATARS = Arrays.asList(
        // notionists 风格 - 简洁现代
        "/api/avatars/lily.svg",
        "/api/avatars/oliver.svg",
        "/api/avatars/sophia.svg",
        "/api/avatars/lucas.svg",
        "/api/avatars/emma.svg",
        "/api/avatars/liam.svg",
        "/api/avatars/olivia.svg",
        "/api/avatars/noah.svg",
        "/api/avatars/ava.svg",
        "/api/avatars/ethan.svg",
        "/api/avatars/isabella.svg",
        "/api/avatars/mason.svg",
        // personas 风格 - 精美人物头像
        "/api/avatars/felix.svg",
        "/api/avatars/mia.svg",
        "/api/avatars/jack.svg",
        "/api/avatars/charlotte.svg"
    );

    /**
     * 获取默认头像（第一个）
     */
    public static String getDefaultAvatar() {
        return DEFAULT_AVATARS.get(0);
    }

    /**
     * 获取所有头像列表
     */
    public static List<String> getAllAvatars() {
        return DEFAULT_AVATARS;
    }
}
