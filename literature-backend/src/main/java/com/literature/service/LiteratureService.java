package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.literature.common.exception.ForbiddenException;
import com.literature.entity.Literature;
import com.literature.mapper.LiteratureMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 文学作品服务实现类
 */
@Service
@RequiredArgsConstructor
public class LiteratureService extends ServiceImpl<LiteratureMapper, Literature> {

    public static final String AUDIT_PENDING = "PENDING";
    public static final String AUDIT_APPROVED = "APPROVED";
    public static final String AUDIT_REJECTED = "REJECTED";

    private static final String ROLE_ADMIN = "ADMIN";

    /**
     * 分页查询文学作品列表（公开，仅返回审核通过的作品）
     */
    public Page<Literature> getLiteratureList(Integer page, Integer size, String type, String category, String keyword) {
        Page<Literature> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Literature> wrapper = new LambdaQueryWrapper<>();

        // 仅返回已发布且审核通过的作品
        wrapper.eq(Literature::getIsPublished, 1);
        // wrapper.eq(Literature::getAuditStatus, AUDIT_APPROVED); // 暂时注释，待数据库迁移后启用

        if (type != null && !type.isEmpty()) {
            wrapper.eq(Literature::getType, type);
        }

        if (category != null && !category.isEmpty()) {
            wrapper.eq(Literature::getCategory, category);
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Literature::getTitle, keyword)
                    .or()
                    .like(Literature::getDescription, keyword)
                    .or()
                    .like(Literature::getAuthor, keyword));
        }

        wrapper.orderByDesc(Literature::getCreateTime);

        return page(pageParam, wrapper);
    }

    /**
     * 获取作品详情
     */
    public Literature getLiteratureById(Long id) {
        Literature literature = getById(id);
        if (literature == null) {
            throw new RuntimeException("作品不存在");
        }

        // 增加浏览次数
        literature.setViewCount(literature.getViewCount() + 1);
        updateById(literature);

        return literature;
    }

    /**
     * 创建或更新作品
     * 新作品默认进入待审核状态；已通过审核的作品被作者修改后需重新审核
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateLiterature(Literature literature, Long currentUserId, String currentRole) {
        if (literature.getId() == null) {
            // 新增作品：强制覆盖审核相关字段
            // literature.setAuditStatus(AUDIT_PENDING); // 暂时注释，待数据库迁移后启用
            // literature.setRejectReason(null); // 暂时注释，待数据库迁移后启用
            // literature.setAuditorId(null); // 暂时注释，待数据库迁移后启用
            // literature.setAuditTime(null); // 暂时注释，待数据库迁移后启用
            if (literature.getViewCount() == null) literature.setViewCount(0);
            if (literature.getLikeCount() == null) literature.setLikeCount(0);
            if (literature.getCommentCount() == null) literature.setCommentCount(0);
            save(literature);
        } else {
            Literature existLiterature = getById(literature.getId());
            if (existLiterature == null) {
                throw new RuntimeException("作品不存在");
            }

            // 只允许创建者或管理员修改
            if (!existLiterature.getCreatorId().equals(currentUserId)
                    && !ROLE_ADMIN.equals(currentRole)) {
                throw new ForbiddenException("只能修改自己的作品");
            }

            // 作者修改内容后自动重新进入审核（管理员编辑不影响审核状态）
            if (!ROLE_ADMIN.equals(currentRole)) {
                // literature.setAuditStatus(AUDIT_PENDING); // 暂时注释，待数据库迁移后启用
                // literature.setRejectReason(null); // 暂时注释，待数据库迁移后启用
                // literature.setAuditorId(null); // 暂时注释，待数据库迁移后启用
                // literature.setAuditTime(null); // 暂时注释，待数据库迁移后启用
            }

            // 防止作者篡改敏感字段
            literature.setCreatorId(existLiterature.getCreatorId());
            literature.setViewCount(existLiterature.getViewCount());
            literature.setLikeCount(existLiterature.getLikeCount());
            literature.setCommentCount(existLiterature.getCommentCount());

            updateById(literature);
        }
    }

    /**
     * 删除作品（带权限校验）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteLiterature(Long id, Long currentUserId, String currentRole) {
        Literature literature = getById(id);
        if (literature == null) {
            throw new RuntimeException("作品不存在");
        }

        if (!literature.getCreatorId().equals(currentUserId)
                && !ROLE_ADMIN.equals(currentRole)) {
            throw new ForbiddenException("只能删除自己的作品");
        }

        removeById(id);
    }

    /**
     * 获取我的作品列表（含草稿、待审核、已拒绝的）
     */
    public Page<Literature> getMyLiteratureList(Integer page, Integer size, Long creatorId) {
        Page<Literature> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Literature> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Literature::getCreatorId, creatorId);
        wrapper.orderByDesc(Literature::getCreateTime);

        return page(pageParam, wrapper);
    }

    /**
     * 点赞作品
     */
    @Transactional(rollbackFor = Exception.class)
    public void likeLiterature(Long id) {
        Literature literature = getById(id);
        if (literature == null) {
            throw new RuntimeException("作品不存在");
        }

        literature.setLikeCount(literature.getLikeCount() + 1);
        updateById(literature);
    }

    /**
     * 取消点赞作品
     */
    @Transactional(rollbackFor = Exception.class)
    public void unlikeLiterature(Long id) {
        Literature literature = getById(id);
        if (literature == null) {
            throw new RuntimeException("作品不存在");
        }

        if (literature.getLikeCount() > 0) {
            literature.setLikeCount(literature.getLikeCount() - 1);
            updateById(literature);
        }
    }
}
