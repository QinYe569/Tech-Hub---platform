package com.techshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.techshare.common.BusinessException;
import com.techshare.common.UserContext;
import com.techshare.entity.*;
import com.techshare.mapper.ArticleMapper;
import com.techshare.mapper.UserBehaviorMapper;
import com.techshare.service.ArticleService;
import com.techshare.service.BehaviorService;
import com.techshare.utils.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    @Autowired
    private UserBehaviorMapper behaviorMapper;

    @Autowired
    private BehaviorService behaviorService;

    @Override
    public IPage<Map<String, Object>> pagePublicArticles(Page<Article> page, Long categoryId, Integer difficulty, String keyword) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1)
               .eq(Article::getVisibility, 1);

        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }
        if (difficulty != null) {
            wrapper.eq(Article::getDifficulty, difficulty);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                    .or().like(Article::getSummary, keyword));
        }
        wrapper.orderByDesc(Article::getIsFeatured)
               .orderByDesc(Article::getCreateTime);

        IPage<Article> articlePage = this.page(page, wrapper);
        return convertPage(articlePage);
    }

    @Override
    public Map<String, Object> getArticleDetail(Long articleId) {
        Article article = this.getById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        // 权限检查：私密内容只有作者或管理员可看
        Long currentUserId = UserContext.getUserId();
        if (article.getVisibility() == 0) {
            if (currentUserId == null) {
                throw new BusinessException(401, "未登录");
            }
            if (!currentUserId.equals(article.getAuthorId()) && !UserContext.isAdmin()) {
                throw new BusinessException(403, "无权查看");
            }
        }
        // 浏览量+1
        this.update(new LambdaUpdateWrapper<Article>()
                .eq(Article::getArticleId, articleId)
                .setSql("view_count = view_count + 1"));

        // 记录浏览行为
        behaviorService.recordBehavior(1, articleId, null, null);

        return convertOne(article);
    }

    @Override
    public IPage<Map<String, Object>> search(Page<Article> page, String keyword, Long categoryId, Integer difficulty) {
        // 记录搜索行为
        if (StringUtils.hasText(keyword)) {
            behaviorService.recordBehavior(2, null, null, keyword);
        }
        return pagePublicArticles(page, categoryId, difficulty, keyword);
    }

    @Override
    @Transactional
    public Article createOriginal(Article article) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        article.setContentType(1);
        article.setResourceMode(1);
        article.setAuthorId(userId);
        article.setSourceId(null);
        article.setSourceUrl(null);
        article.setDedupeHash(null);
        if (article.getStatus() == null) {
            article.setStatus(1); // 原创直接通过
        }
        if (article.getVisibility() == null) {
            article.setVisibility(1);
        }
        if (article.getViewCount() == null) article.setViewCount(0);
        if (article.getLikeCount() == null) article.setLikeCount(0);
        if (article.getCollectCount() == null) article.setCollectCount(0);
        if (article.getCommentCount() == null) article.setCommentCount(0);
        if (article.getIsFeatured() == null) article.setIsFeatured(0);

        // 自动生成摘要
        if (!StringUtils.hasText(article.getSummary()) && StringUtils.hasText(article.getContent())) {
            String plainText = article.getContent().replaceAll("<[^>]+>", "").trim();
            article.setSummary(plainText.length() > 200 ? plainText.substring(0, 200) + "…" : plainText);
        }
        this.save(article);
        return article;
    }

    @Override
    @Transactional
    public void updateOriginal(Article article) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        Article existing = this.getById(article.getArticleId());
        if (existing == null) {
            throw new BusinessException("文章不存在");
        }
        if (!userId.equals(existing.getAuthorId()) && !UserContext.isAdmin()) {
            throw new BusinessException(403, "无权修改");
        }
        // 允许修改的字段
        Article update = new Article();
        update.setArticleId(existing.getArticleId());
        update.setTitle(article.getTitle());
        update.setSummary(article.getSummary());
        update.setContent(article.getContent());
        update.setContentFormat(article.getContentFormat() != null ? article.getContentFormat() : 1);
        update.setCategoryId(article.getCategoryId());
        update.setDifficulty(article.getDifficulty());
        update.setVisibility(article.getVisibility());
        if (!StringUtils.hasText(update.getSummary()) && StringUtils.hasText(update.getContent())) {
            String plainText = update.getContent().replaceAll("<[^>]+>", "").trim();
            update.setSummary(plainText.length() > 200 ? plainText.substring(0, 200) + "…" : plainText);
        }
        this.updateById(update);
    }

    @Override
    @Transactional
    public void deleteOriginal(Long articleId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        Article article = this.getById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        if (!userId.equals(article.getAuthorId()) && !UserContext.isAdmin()) {
            throw new BusinessException(403, "无权删除");
        }
        this.removeById(articleId);
    }

    @Override
    public IPage<Article> pageMyArticles(Page<Article> page, Integer status) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getAuthorId, userId);
        if (status != null) {
            wrapper.eq(Article::getStatus, status);
        }
        wrapper.orderByDesc(Article::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional
    public void audit(Long articleId, Integer status, String reason) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "仅管理员可审核");
        }
        Article article = this.getById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        article.setStatus(status);
        if (status == 2) {
            article.setRejectReason(reason);
        }
        this.updateById(article);
    }

    @Override
    public IPage<Map<String, Object>> pageAllAdmin(Page<Article> page, Integer status, String keyword) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "仅管理员可访问");
        }
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Article::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                    .or().like(Article::getSummary, keyword));
        }
        wrapper.orderByDesc(Article::getCreateTime);
        IPage<Article> articlePage = this.page(page, wrapper);
        return convertPage(articlePage);
    }

    @Override
    @Transactional
    public Article createAggregated(Article article) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "仅管理员可录入外部资源");
        }
        // 去重
        if (StringUtils.hasText(article.getSourceUrl())) {
            String hash = Md5Util.md5(article.getSourceUrl());
            Article existing = this.getOne(new LambdaQueryWrapper<Article>()
                    .eq(Article::getDedupeHash, hash));
            if (existing != null) {
                throw new BusinessException("该资源已存在");
            }
            article.setDedupeHash(hash);
        }
        article.setContentType(2);
        article.setAuthorId(null);
        article.setStatus(1);
        article.setVisibility(1);
        article.setFetchTime(LocalDateTime.now());
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCollectCount(0);
        article.setCommentCount(0);
        article.setIsFeatured(article.getIsFeatured() != null ? article.getIsFeatured() : 0);
        this.save(article);
        return article;
    }

    @Override
    public List<Map<String, Object>> getRecommendations(int limit) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1).eq(Article::getVisibility, 1);

        if (userId != null) {
            // 个性化推荐：基于用户最近行为的分类偏好
            List<UserBehavior> recentBehaviors = behaviorMapper.selectList(
                    new LambdaQueryWrapper<UserBehavior>()
                            .eq(UserBehavior::getUserId, userId)
                            .in(UserBehavior::getBehaviorType, 1, 2)
                            .orderByDesc(UserBehavior::getBehaviorTime)
                            .last("LIMIT 50"));

            // 收集偏好关键词
            Set<String> keywords = new HashSet<>();
            Set<Long> articleIds = new HashSet<>();
            for (UserBehavior b : recentBehaviors) {
                if (b.getSearchKeyword() != null) {
                    keywords.add(b.getSearchKeyword());
                }
                if (b.getArticleId() != null) {
                    articleIds.add(b.getArticleId());
                }
            }

            // 有行为数据：优先用户交互过的文章同分类下的热门文章
            if (!articleIds.isEmpty() || !keywords.isEmpty()) {
                // 获取用户交互过的文章的categoryId
                List<Long> interactedCategoryIds = null;
                if (!articleIds.isEmpty()) {
                    List<Article> interacted = this.listByIds(new ArrayList<>(articleIds));
                    interactedCategoryIds = interacted.stream()
                            .map(Article::getCategoryId)
                            .filter(Objects::nonNull)
                            .distinct()
                            .collect(Collectors.toList());
                }
                if (interactedCategoryIds != null && !interactedCategoryIds.isEmpty()) {
                    wrapper.in(Article::getCategoryId, interactedCategoryIds);
                }
                // 排除用户已经交互过的
                if (!articleIds.isEmpty()) {
                    wrapper.notIn(Article::getArticleId, articleIds);
                }
                // 关键词匹配
                if (!keywords.isEmpty()) {
                    String keyword = keywords.iterator().next(); // 取第一个关键词做简单匹配
                    wrapper.and(w -> w.like(Article::getTitle, keyword)
                            .or().like(Article::getSummary, keyword));
                }
            }
        } else {
            // 未登录：推荐精选 + 热门
            wrapper.eq(Article::getIsFeatured, 1);
        }

        wrapper.orderByDesc(Article::getIsFeatured)
               .orderByDesc(Article::getViewCount)
               .orderByDesc(Article::getCreateTime)
               .last("LIMIT " + limit);
        List<Article> list = this.list(wrapper);
        return list.stream().map(this::convertOne).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getHotArticles(int limit) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1).eq(Article::getVisibility, 1)
               .orderByDesc(Article::getViewCount)
               .orderByDesc(Article::getLikeCount)
               .last("LIMIT " + limit);
        return this.list(wrapper).stream().map(this::convertOne).collect(Collectors.toList());
    }

    @Override
    public void recordView(Long articleId) {
        behaviorService.recordBehavior(1, articleId, null, null);
    }

    // ========== 工具方法 ==========

    private Map<String, Object> convertOne(Article a) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("articleId", a.getArticleId());
        map.put("title", a.getTitle());
        map.put("summary", a.getSummary());
        map.put("content", a.getContent());
        map.put("contentFormat", a.getContentFormat());
        map.put("contentType", a.getContentType());
        map.put("resourceMode", a.getResourceMode());
        map.put("sourceId", a.getSourceId());
        map.put("sourceUrl", a.getSourceUrl());
        map.put("sourceAuthor", a.getSourceAuthor());
        map.put("sourcePublishTime", a.getSourcePublishTime());
        map.put("authorId", a.getAuthorId());
        map.put("status", a.getStatus());
        map.put("visibility", a.getVisibility());
        map.put("categoryId", a.getCategoryId());
        map.put("difficulty", a.getDifficulty());
        map.put("isFeatured", a.getIsFeatured());
        map.put("viewCount", a.getViewCount());
        map.put("likeCount", a.getLikeCount());
        map.put("collectCount", a.getCollectCount());
        map.put("commentCount", a.getCommentCount());
        map.put("createTime", a.getCreateTime());
        return map;
    }

    private IPage<Map<String, Object>> convertPage(IPage<Article> page) {
        IPage<Map<String, Object>> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::convertOne).collect(Collectors.toList()));
        return result;
    }
}
