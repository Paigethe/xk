package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.literature.entity.LikeRecord;
import com.literature.entity.Literature;
import com.literature.mapper.LikeRecordMapper;
import com.literature.mapper.LiteratureMapper;
import com.literature.mapper.ReadHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 推荐服务 - 基于协同过滤算法
 */
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final LikeRecordMapper likeRecordMapper;
    private final ReadHistoryMapper readHistoryMapper;
    private final LiteratureMapper literatureMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String RECOMMEND_CACHE_PREFIX = "recommend:user:";
    private static final int CACHE_HOURS = 6;

    /**
     * 基于用户的协同过滤推荐
     * 找到与当前用户兴趣相似的其他用户，推荐他们喜欢但当前用户未看过的作品
     */
    public List<Literature> recommendByUserCollaborativeFiltering(Long userId, int limit) {
        try {
            // 检查缓存
            String cacheKey = RECOMMEND_CACHE_PREFIX + userId + ":user-cf";
            List<Literature> cached = (List<Literature>) redisTemplate.opsForValue().get(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                return cached;
            }

            // 1. 获取当前用户点赞的作品ID集合
            Set<Long> userLikedItems = getUserLikedLiteratureIds(userId);

            // 如果用户没有点赞记录，返回热门推荐
            if (userLikedItems.isEmpty()) {
                return getHotRecommendations(limit);
            }

            // 2. 找到与当前用户相似的用户（基于点赞重合度）
            Map<Long, Double> similarUsers = findSimilarUsers(userId, userLikedItems);

            // 3. 基于相似用户的喜好，推荐当前用户未看过的作品
            Map<Long, Double> candidateScores = new HashMap<>();

            for (Map.Entry<Long, Double> entry : similarUsers.entrySet()) {
                Long similarUserId = entry.getKey();
                Double similarity = entry.getValue();

                // 获取相似用户点赞的作品
                Set<Long> similarUserLiked = getUserLikedLiteratureIds(similarUserId);

                // 排除当前用户已经点赞过的作品
                for (Long literatureId : similarUserLiked) {
                    if (!userLikedItems.contains(literatureId)) {
                        // 累加推荐分数：相似度 * 作品权重
                        candidateScores.merge(literatureId, similarity, Double::sum);
                    }
                }
            }

            // 4. 按分数排序，取前N个
            List<Long> recommendedIds = candidateScores.entrySet().stream()
                    .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                    .limit(limit)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            // 5. 获取作品详情
            List<Literature> recommendations = getLiteraturesByIds(recommendedIds);

            // 缓存结果
            if (!recommendations.isEmpty()) {
                try {
                    redisTemplate.opsForValue().set(cacheKey, recommendations, CACHE_HOURS, TimeUnit.HOURS);
                } catch (Exception cacheEx) {
                    // 缓存失败，忽略
                }
            }

            return recommendations;
        } catch (Exception ex) {
            // Redis连接失败，降级到热门推荐
            return getHotRecommendations(limit);
        }
    }

    /**
     * 基于物品的协同过滤推荐
     * 推荐与用户喜欢的作品相似的其他作品
     */
    public List<Literature> recommendByItemCollaborativeFiltering(Long userId, int limit) {
        try {
            // 检查缓存
            String cacheKey = RECOMMEND_CACHE_PREFIX + userId + ":item-cf";
            List<Literature> cached = (List<Literature>) redisTemplate.opsForValue().get(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                return cached;
            }

            // 1. 获取当前用户点赞的作品
            Set<Long> userLikedItems = getUserLikedLiteratureIds(userId);

            // 如果用户没有点赞记录，返回热门推荐
            if (userLikedItems.isEmpty()) {
                return getHotRecommendations(limit);
            }

            // 2. 找到与这些作品相似的其他作品
            Map<Long, Double> candidateScores = new HashMap<>();

            for (Long likedItemId : userLikedItems) {
                // 计算作品相似度（基于共同点赞的用户数）
                Map<Long, Double> similarItems = findSimilarItems(likedItemId, userLikedItems);

                // 累加推荐分数
                for (Map.Entry<Long, Double> entry : similarItems.entrySet()) {
                    candidateScores.merge(entry.getKey(), entry.getValue(), Double::sum);
                }
            }

            // 3. 按分数排序，取前N个
            List<Long> recommendedIds = candidateScores.entrySet().stream()
                    .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                    .limit(limit)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            // 4. 获取作品详情
            List<Literature> recommendations = getLiteraturesByIds(recommendedIds);

            // 缓存结果
            if (!recommendations.isEmpty()) {
                try {
                    redisTemplate.opsForValue().set(cacheKey, recommendations, CACHE_HOURS, TimeUnit.HOURS);
                } catch (Exception cacheEx) {
                    // 缓存失败，忽略
                }
            }

            return recommendations;
        } catch (Exception ex) {
            // Redis连接失败，降级到热门推荐
            return getHotRecommendations(limit);
        }
    }

    /**
     * 热门推荐 - 基于浏览量、点赞量、评论量
     * 综合分数 = 点赞数 * 3 + 评论数 * 2 + 浏览数 * 0.1
     */
    public List<Literature> getHotRecommendations(int limit) {
        try {
            String cacheKey = "recommend:hot";
            List<Literature> cached = (List<Literature>) redisTemplate.opsForValue().get(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                return cached.stream().limit(limit).collect(Collectors.toList());
            }

            // 查询所有已发布作品
            LambdaQueryWrapper<Literature> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Literature::getIsPublished, 1);
            wrapper.orderByDesc(Literature::getLikeCount);
            wrapper.last("LIMIT " + (limit * 2)); // 多取一些，然后排序

            List<Literature> allLiterature = literatureMapper.selectList(wrapper);

            // 计算综合分数并排序
            List<Literature> sorted = allLiterature.stream()
                    .sorted((a, b) -> {
                        double scoreA = calculateHotScore(a);
                        double scoreB = calculateHotScore(b);
                        return Double.compare(scoreB, scoreA);
                    })
                    .limit(limit)
                    .collect(Collectors.toList());

            // 缓存1小时
            if (!sorted.isEmpty()) {
                try {
                    redisTemplate.opsForValue().set(cacheKey, sorted, 1, TimeUnit.HOURS);
                } catch (Exception cacheEx) {
                    // 缓存失败，忽略
                }
            }

            return sorted;
        } catch (Exception ex) {
            // Redis连接失败，直接从数据库查询
            LambdaQueryWrapper<Literature> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Literature::getIsPublished, 1);
            wrapper.orderByDesc(Literature::getLikeCount);
            wrapper.last("LIMIT " + limit);

            return literatureMapper.selectList(wrapper);
        }
    }

    /**
     * 计算热门分数
     */
    private double calculateHotScore(Literature literature) {
        int likeCount = literature.getLikeCount() != null ? literature.getLikeCount() : 0;
        int commentCount = literature.getCommentCount() != null ? literature.getCommentCount() : 0;
        int viewCount = literature.getViewCount() != null ? literature.getViewCount() : 0;

        return likeCount * 3.0 + commentCount * 2.0 + viewCount * 0.1;
    }

    /**
     * 混合推荐策略
     */
    public List<Literature> getMixedRecommendations(Long userId, int limit) {
        // 50% 基于用户协同过滤
        // 30% 基于物品协同过滤
        // 20% 热门推荐

        List<Literature> mixed = new ArrayList<>();

        int userCFCount = (int) Math.ceil(limit * 0.5);
        int itemCFCount = (int) Math.ceil(limit * 0.3);
        int hotCount = limit - userCFCount - itemCFCount + 2; // 多取几个备用

        mixed.addAll(recommendByUserCollaborativeFiltering(userId, userCFCount));
        mixed.addAll(recommendByItemCollaborativeFiltering(userId, itemCFCount));
        mixed.addAll(getHotRecommendations(hotCount));

        // 去重并限制数量
        return mixed.stream()
                .filter(Objects::nonNull)
                .distinct()
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * 获取用户点赞的作品ID集合
     */
    private Set<Long> getUserLikedLiteratureIds(Long userId) {
        LambdaQueryWrapper<LikeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LikeRecord::getUserId, userId);
        wrapper.eq(LikeRecord::getTargetType, "LITERATURE");

        List<LikeRecord> records = likeRecordMapper.selectList(wrapper);
        return records.stream()
                .map(LikeRecord::getTargetId)
                .collect(Collectors.toSet());
    }

    /**
     * 找到与目标用户相似的用户
     * 使用余弦相似度计算
     * similarity = |A ∩ B| / sqrt(|A| * |B|)
     */
    private Map<Long, Double> findSimilarUsers(Long targetUserId, Set<Long> targetUserLiked) {
        Map<Long, Double> similarities = new HashMap<>();

        // 获取所有点赞过相关作品的用户
        if (targetUserLiked.isEmpty()) {
            return similarities;
        }

        // 查询点赞过这些作品的其他用户
        LambdaQueryWrapper<LikeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LikeRecord::getTargetType, "LITERATURE");
        wrapper.in(LikeRecord::getTargetId, targetUserLiked);
        wrapper.ne(LikeRecord::getUserId, targetUserId);

        List<LikeRecord> otherUserLikes = likeRecordMapper.selectList(wrapper);

        // 按用户分组
        Map<Long, Set<Long>> userLikedItems = otherUserLikes.stream()
                .collect(Collectors.groupingBy(
                        LikeRecord::getUserId,
                        Collectors.mapping(LikeRecord::getTargetId, Collectors.toSet())
                ));

        // 计算每个用户与目标用户的相似度
        int targetUserLikeCount = targetUserLiked.size();

        for (Map.Entry<Long, Set<Long>> entry : userLikedItems.entrySet()) {
            Long otherUserId = entry.getKey();
            Set<Long> otherUserLiked = entry.getValue();

            // 计算交集
            Set<Long> intersection = new HashSet<>(targetUserLiked);
            intersection.retainAll(otherUserLiked);

            if (intersection.isEmpty()) {
                continue;
            }

            // 余弦相似度
            int intersectionSize = intersection.size();
            int otherUserLikeCount = otherUserLiked.size();
            double similarity = intersectionSize / Math.sqrt(targetUserLikeCount * otherUserLikeCount);

            // 只保留相似度大于0.1的用户
            if (similarity > 0.1) {
                similarities.put(otherUserId, similarity);
            }
        }

        return similarities;
    }

    /**
     * 找到与目标作品相似的作品
     * 基于共同点赞的用户数
     */
    private Map<Long, Double> findSimilarItems(Long targetItemId, Set<Long> excludeItems) {
        Map<Long, Double> similarities = new HashMap<>();

        // 查询点赞过目标作品的所有用户
        LambdaQueryWrapper<LikeRecord> targetWrapper = new LambdaQueryWrapper<>();
        targetWrapper.eq(LikeRecord::getTargetId, targetItemId);
        targetWrapper.eq(LikeRecord::getTargetType, "LITERATURE");

        List<LikeRecord> targetItemLikes = likeRecordMapper.selectList(targetWrapper);

        if (targetItemLikes.isEmpty()) {
            return similarities;
        }

        Set<Long> targetItemLikers = targetItemLikes.stream()
                .map(LikeRecord::getUserId)
                .collect(Collectors.toSet());

        // 查询这些用户点赞的其他作品
        LambdaQueryWrapper<LikeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LikeRecord::getTargetType, "LITERATURE");
        wrapper.in(LikeRecord::getUserId, targetItemLikers);
        wrapper.ne(LikeRecord::getTargetId, targetItemId);

        if (!excludeItems.isEmpty()) {
            wrapper.notIn(LikeRecord::getTargetId, excludeItems);
        }

        List<LikeRecord> otherItemLikes = likeRecordMapper.selectList(wrapper);

        // 按作品分组
        Map<Long, Set<Long>> itemLikers = otherItemLikes.stream()
                .collect(Collectors.groupingBy(
                        LikeRecord::getTargetId,
                        Collectors.mapping(LikeRecord::getUserId, Collectors.toSet())
                ));

        // 计算相似度（Jaccard系数）
        int targetLikerCount = targetItemLikers.size();

        for (Map.Entry<Long, Set<Long>> entry : itemLikers.entrySet()) {
            Long otherItemId = entry.getKey();
            Set<Long> otherItemLikersSet = entry.getValue();

            // 计算交集
            Set<Long> intersection = new HashSet<>(targetItemLikers);
            intersection.retainAll(otherItemLikersSet);

            if (intersection.isEmpty()) {
                continue;
            }

            // Jaccard相似度 = |A ∩ B| / |A ∪ B|
            Set<Long> union = new HashSet<>(targetItemLikers);
            union.addAll(otherItemLikersSet);

            double similarity = (double) intersection.size() / union.size();

            // 只保留相似度大于0.1的作品
            if (similarity > 0.1) {
                similarities.put(otherItemId, similarity);
            }
        }

        return similarities;
    }

    /**
     * 根据ID列表获取作品详情
     */
    private List<Literature> getLiteraturesByIds(List<Long> ids) {
        if (ids.isEmpty()) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<Literature> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Literature::getId, ids);
        wrapper.eq(Literature::getIsPublished, 1);
        wrapper.orderByDesc(Literature::getLikeCount);

        return literatureMapper.selectList(wrapper);
    }

    /**
     * 清除用户推荐缓存
     */
    public void clearUserRecommendCache(Long userId) {
        try {
            redisTemplate.delete(RECOMMEND_CACHE_PREFIX + userId + ":user-cf");
            redisTemplate.delete(RECOMMEND_CACHE_PREFIX + userId + ":item-cf");
        } catch (Exception ex) {
            // Redis连接失败，忽略
        }
    }
}
