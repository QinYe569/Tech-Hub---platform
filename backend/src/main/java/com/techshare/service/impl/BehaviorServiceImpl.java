package com.techshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.techshare.common.BusinessException;
import com.techshare.common.UserContext;
import com.techshare.entity.Article;
import com.techshare.entity.UserBehavior;
import com.techshare.mapper.ArticleMapper;
import com.techshare.mapper.UserBehaviorMapper;
import com.techshare.service.BehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BehaviorServiceImpl extends ServiceImpl<UserBehaviorMapper, UserBehavior> implements BehaviorService {

    @Autowired
    private UserBehaviorMapper behaviorMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private com.techshare.mapper.CategoryMapper categoryMapper;

    @Override
    public void recordBehavior(Integer behaviorType, Long articleId, Long sourceId, String keyword) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(UserContext.getUserId()); // 未登录为null
        behavior.setArticleId(articleId);
        behavior.setSourceId(sourceId);
        behavior.setBehaviorType(behaviorType);
        behavior.setSearchKeyword(keyword);
        behavior.setBehaviorTime(LocalDateTime.now());
        this.save(behavior);
    }

    @Override
    public void recordDwell(Long articleId, Integer duration) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        if (articleId == null || duration == null || duration <= 0) {
            return;
        }
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setArticleId(articleId);
        behavior.setBehaviorType(1);
        behavior.setDuration(Math.min(duration, 7200));
        behavior.setBehaviorTime(LocalDateTime.now());
        this.save(behavior);
    }

    @Override
    public List<Map<String, Object>> listHotKeywords(int limit) {
        int size = Math.min(Math.max(limit, 1), 50);
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.select("search_keyword AS keyword", "COUNT(*) AS count")
                .isNotNull("search_keyword")
                .ne("search_keyword", "")
                .groupBy("search_keyword")
                .orderByDesc("count")
                .last("LIMIT " + (size * 3));
        List<Map<String, Object>> rows = this.listMaps(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        Set<String> used = new HashSet<>();
        for (Map<String, Object> row : rows) {
            String keyword = Objects.toString(row.get("keyword"), "").trim();
            if (keyword.isEmpty() || used.contains(keyword)) {
                continue;
            }
            int hit = countPublishedMatches(keyword);
            // 搜不到内容的词不再占用热词位，避免点进去是 0 条
            if (hit == 0) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("keyword", keyword);
            Object count = row.get("count");
            item.put("count", count instanceof Number ? ((Number) count).intValue() : 0);
            item.put("hitCount", hit);
            result.add(item);
            used.add(keyword);
            if (result.size() >= size) {
                break;
            }
        }
        // 搜索日志不足时用分类名补齐，保证首页热词区始终有可点、有结果的内容
        if (result.size() < size) {
            List<com.techshare.entity.Category> categories = categoryMapper.selectList(
                    new LambdaQueryWrapper<com.techshare.entity.Category>()
                            .eq(com.techshare.entity.Category::getStatus, 1)
                            .orderByAsc(com.techshare.entity.Category::getSortNo));
            for (com.techshare.entity.Category category : categories) {
                if (result.size() >= size) {
                    break;
                }
                String name = category.getCategoryName();
                if (name == null || used.contains(name)) {
                    continue;
                }
                int hit = countPublishedMatches(name);
                if (hit == 0) {
                    continue;
                }
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("keyword", name);
                item.put("count", hit);
                item.put("hitCount", hit);
                result.add(item);
                used.add(name);
            }
        }
        return result;
    }

    /** 与站内检索保持一致：标题、摘要、正文任一命中即算有内容 */
    private int countPublishedMatches(String keyword) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1)
                .eq(Article::getVisibility, 1)
                .and(q -> q.like(Article::getTitle, keyword)
                        .or().like(Article::getSummary, keyword)
                        .or().like(Article::getContent, keyword));
        Long total = articleMapper.selectCount(wrapper);
        return total == null ? 0 : total.intValue();
    }

    @Override
    public List<Map<String, Object>> listMyBehaviors() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        List<UserBehavior> list = this.list(new LambdaQueryWrapper<UserBehavior>()
                .eq(UserBehavior::getUserId, userId)
                .orderByDesc(UserBehavior::getBehaviorTime)
                .last("LIMIT 200"));
        Set<Long> articleIds = list.stream().map(UserBehavior::getArticleId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> articleTitles = articleIds.isEmpty() ? Collections.emptyMap()
                : articleMapper.selectBatchIds(articleIds).stream()
                        .collect(Collectors.toMap(Article::getArticleId, Article::getTitle));
        return list.stream().map(b -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("behaviorId", b.getBehaviorId());
            map.put("behaviorType", b.getBehaviorType());
            map.put("duration", b.getDuration() == null ? 0 : b.getDuration());
            map.put("articleId", b.getArticleId());
            map.put("articleTitle", articleTitles.get(b.getArticleId()));
            map.put("searchKeyword", b.getSearchKeyword());
            map.put("behaviorTime", b.getBehaviorTime());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public int clearMyBehaviors(String type) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        String clearType = type == null || type.trim().isEmpty() ? "all" : type.trim();
        if (!Arrays.asList("browse", "search", "all").contains(clearType)) {
            throw new BusinessException("历史清空类型不合法");
        }
        LambdaQueryWrapper<UserBehavior> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBehavior::getUserId, userId);
        if ("browse".equals(clearType)) {
            wrapper.eq(UserBehavior::getBehaviorType, 1);
        } else if ("search".equals(clearType)) {
            wrapper.eq(UserBehavior::getBehaviorType, 2);
        }
        return behaviorMapper.delete(wrapper);
    }
}
