package com.literature.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.literature.common.Result;
import com.literature.common.annotation.AdminOnly;
import com.literature.entity.Message;
import com.literature.entity.User;
import com.literature.service.MessageService;
import com.literature.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * 分页查询我的消息列表
     */
    @GetMapping("/list")
    public Result<Page<Message>> getMessageList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam Long receiverId) {
        try {
            Page<Message> result = messageService.getMessageList(page, size, receiverId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount(@RequestParam Long userId) {
        try {
            Long count = messageService.getUnreadCount(userId);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 标记消息为已读
     */
    @PutMapping("/{id}/read")
    public Result<String> markAsRead(@PathVariable Long id) {
        try {
            messageService.markAsRead(id);
            return Result.success("标记成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量标记消息为已读
     */
    @PutMapping("/read-all")
    public Result<String> markAllAsRead(@RequestParam Long userId) {
        try {
            messageService.markAllAsRead(userId);
            return Result.success("标记成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除消息
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteMessage(@PathVariable Long id) {
        try {
            messageService.deleteMessage(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发送系统通知（仅管理员）
     */
    @AdminOnly
    @PostMapping("/send-system")
    public Result<String> sendSystemNotification(@RequestBody Message message) {
        try {
            messageService.sendSystemNotification(message);
            return Result.success("发送成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
