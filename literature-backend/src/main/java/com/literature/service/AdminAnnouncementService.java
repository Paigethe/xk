package com.literature.service;

import com.literature.dto.AnnouncementDTO;
import com.literature.entity.Message;
import com.literature.entity.User;
import com.literature.mapper.MessageMapper;
import com.literature.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理员 - 系统公告服务
 */
@Service
@RequiredArgsConstructor
public class AdminAnnouncementService {

    private final MessageMapper messageMapper;
    private final UserMapper userMapper;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * 发送系统公告。receiverIds 为空时群发给所有正常状态的用户。
     *
     * @return 实际发送的消息条数
     */
    @Transactional
    public int publish(AnnouncementDTO dto, Long senderId) {
        List<Long> targets;
        if (dto.getReceiverIds() != null && !dto.getReceiverIds().isEmpty()) {
            targets = dto.getReceiverIds();
        } else {
            targets = userMapper.selectList(null).stream()
                    .filter(u -> u.getStatus() != null && u.getStatus() == 1)
                    .map(User::getId)
                    .collect(Collectors.toList());
        }

        int sent = 0;
        for (Long uid : targets) {
            Message message = new Message();
            message.setSenderId(senderId);
            message.setReceiverId(uid);
            message.setType("SYSTEM");
            message.setTitle(dto.getTitle());
            message.setContent(dto.getContent());
            message.setIsRead(0);
            messageMapper.insert(message);

            // 通过 WebSocket 实时推送
            try {
                messagingTemplate.convertAndSend("/queue/messages-" + uid, message);
            } catch (Exception ignored) {
                // WebSocket 失败不影响消息落库
            }
            sent++;
        }
        return sent;
    }
}
