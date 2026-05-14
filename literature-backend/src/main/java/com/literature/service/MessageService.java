package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.literature.entity.Message;
import com.literature.mapper.MessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 消息服务实现类
 */
@Service
@RequiredArgsConstructor
public class MessageService extends ServiceImpl<MessageMapper, Message> {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * 分页查询消息列表
     */
    public Page<Message> getMessageList(Integer page, Integer size, Long receiverId) {
        Page<Message> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, receiverId);
        wrapper.orderByDesc(Message::getCreateTime);

        return page(pageParam, wrapper);
    }

    /**
     * 获取未读消息数量
     */
    public Long getUnreadCount(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId);
        wrapper.eq(Message::getIsRead, 0);
        return count(wrapper);
    }

    /**
     * 标记消息为已读
     */
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id) {
        Message message = getById(id);
        if (message != null) {
            message.setIsRead(1);
            updateById(message);
        }
    }

    /**
     * 批量标记消息为已读
     */
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long userId) {
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Message::getReceiverId, userId);
        wrapper.eq(Message::getIsRead, 0);
        wrapper.set(Message::getIsRead, 1);
        update(wrapper);
    }

    /**
     * 删除消息
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessage(Long id) {
        removeById(id);
    }

    /**
     * 发送实时消息
     */
    public void sendRealTimeMessage(Message message) {
        // 保存消息到数据库
        save(message);

        // 通过WebSocket发送实时消息
        String destination = "/queue/messages-" + message.getReceiverId();
        messagingTemplate.convertAndSend(destination, message);
    }

    /**
     * 发送系统通知
     */
    @Transactional(rollbackFor = Exception.class)
    public void sendSystemNotification(Message message) {
        message.setType("SYSTEM");
        message.setSenderId(0L); // 系统消息发送者为0
        save(message);

        // 通过WebSocket发送
        String destination = "/queue/messages-" + message.getReceiverId();
        messagingTemplate.convertAndSend(destination, message);
    }

    /**
     * 获取最新的N条消息
     */
    public List<Message> getLatestMessages(Long userId, Integer limit) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId);
        wrapper.orderByDesc(Message::getCreateTime);
        wrapper.last("LIMIT " + limit);
        return list(wrapper);
    }
}
