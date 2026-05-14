package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.literature.dto.AuditDTO;
import com.literature.entity.Literature;
import com.literature.entity.Message;
import com.literature.mapper.LiteratureMapper;
import com.literature.mapper.MessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 管理员 - 作品管理服务
 */
@Service
@RequiredArgsConstructor
public class AdminLiteratureService {

    private static final String AUDIT_APPROVED = "APPROVED";
    private static final String AUDIT_REJECTED = "REJECTED";

    private final LiteratureMapper literatureMapper;
    private final MessageMapper messageMapper;

    /**
     * 管理员查询作品列表（支持按审核状态、类型、关键词、创作者过滤）
     */
    public Page<Literature> listLiteratures(Integer page, Integer size,
                                            String auditStatus, String type,
                                            String keyword, Long creatorId) {
        Page<Literature> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Literature> wrapper = new LambdaQueryWrapper<>();

        if (auditStatus != null && !auditStatus.isEmpty()) {
            // wrapper.eq(Literature::getAuditStatus, auditStatus); // 暂时注释，待数据库迁移后启用
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Literature::getType, type);
        }
        if (creatorId != null) {
            wrapper.eq(Literature::getCreatorId, creatorId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Literature::getTitle, keyword)
                    .or().like(Literature::getAuthor, keyword)
                    .or().like(Literature::getDescription, keyword));
        }
        wrapper.orderByDesc(Literature::getCreateTime);

        return literatureMapper.selectPage(pageParam, wrapper);
    }

    /**
     * 审核作品（通过 / 拒绝）
     */
    @Transactional
    public void audit(Long literatureId, AuditDTO dto, Long auditorId) {
        Literature literature = literatureMapper.selectById(literatureId);
        if (literature == null) {
            throw new RuntimeException("作品不存在");
        }

        boolean approved = AUDIT_APPROVED.equals(dto.getDecision());

        if (!approved && (dto.getRejectReason() == null || dto.getRejectReason().trim().isEmpty())) {
            throw new RuntimeException("拒绝时必须填写拒绝原因");
        }

        // literature.setAuditStatus(dto.getDecision()); // 暂时注释，待数据库迁移后启用
        // literature.setRejectReason(approved ? null : dto.getRejectReason()); // 暂时注释，待数据库迁移后启用
        // literature.setAuditorId(auditorId); // 暂时注释，待数据库迁移后启用
        // literature.setAuditTime(LocalDateTime.now()); // 暂时注释，待数据库迁移后启用
        literatureMapper.updateById(literature);

        // 向作者发送站内消息
        Message message = new Message();
        message.setSenderId(auditorId);
        message.setReceiverId(literature.getCreatorId());
        message.setType("SYSTEM");
        message.setTargetId(literatureId);
        message.setIsRead(0);
        if (approved) {
            message.setTitle("作品审核通过");
            message.setContent("您的作品《" + literature.getTitle() + "》已通过审核，已公开展示。");
        } else {
            message.setTitle("作品审核未通过");
            message.setContent("您的作品《" + literature.getTitle()
                    + "》未通过审核，原因：" + dto.getRejectReason());
        }
        messageMapper.insert(message);
    }

    /**
     * 管理员强制删除作品
     */
    @Transactional
    public void forceDelete(Long literatureId, Long operatorId) {
        Literature literature = literatureMapper.selectById(literatureId);
        if (literature == null) {
            throw new RuntimeException("作品不存在");
        }

        literatureMapper.deleteById(literatureId);

        // 通知作者
        Message message = new Message();
        message.setSenderId(operatorId);
        message.setReceiverId(literature.getCreatorId());
        message.setType("SYSTEM");
        message.setTitle("作品已被管理员删除");
        message.setContent("您的作品《" + literature.getTitle() + "》因违反平台规定已被管理员删除。");
        message.setIsRead(0);
        messageMapper.insert(message);
    }
}
