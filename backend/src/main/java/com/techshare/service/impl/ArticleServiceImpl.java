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
import com.techshare.mapper.CategoryMapper;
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
    private CategoryMapper categoryMapper;
    @Autowired
    private com.techshare.mapper.UserMapper userMapper;

    @Autowired
    private com.techshare.mapper.ContentSourceMapper contentSourceMapper;

    @Autowired
    private BehaviorService behaviorService;

    @Override
    public IPage<Map<String, Object>> pagePublicArticles(Page<Article> page, Long categoryId, Integer difficulty, String keyword, String sort) {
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
                    .or().like(Article::getSummary, keyword)
                    .or().like(Article::getContent, keyword));
        }
        if ("hot".equals(sort)) {
            wrapper.orderByDesc(Article::getViewCount)
                   .orderByDesc(Article::getLikeCount)
                   .orderByDesc(Article::getCreateTime)
                   .orderByDesc(Article::getArticleId);
        } else if ("latest".equals(sort)) {
            wrapper.orderByDesc(Article::getCreateTime)
                   .orderByDesc(Article::getArticleId);
        } else {
            wrapper.orderByDesc(Article::getIsFeatured)
                   .orderByDesc(Article::getCreateTime)
                   .orderByDesc(Article::getArticleId);
        }

        IPage<Article> articlePage = this.page(page, wrapper);
        return convertPage(articlePage);
    }

    @Override
    public Map<String, Object> getArticleDetail(Long articleId) {
        Article article = this.getById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        Long currentUserId = UserContext.getUserId();
        boolean isOwner = currentUserId != null && currentUserId.equals(article.getAuthorId());
        boolean isPublic = Integer.valueOf(1).equals(article.getStatus())
                && Integer.valueOf(1).equals(article.getVisibility());
        if (!isPublic && !isOwner && !UserContext.isAdmin()) {
            if (currentUserId == null) {
                throw new BusinessException(401, "未登录");
            }
            throw new BusinessException(403, "无权查看");
        }
        if (isPublic) {
            this.update(new LambdaUpdateWrapper<Article>()
                    .eq(Article::getArticleId, articleId)
                    .setSql("view_count = view_count + 1"));
            behaviorService.recordBehavior(1, articleId, null, null);
        }

        Map<String, Object> result = convertOne(article);
        result.put("isAuthor", isOwner);
        // 详情页需要展示来源站点名称（如“菜鸟教程”“官方文档”），列表接口不带，避免逐行查询
        if (article.getSourceId() != null) {
            com.techshare.entity.ContentSource source = contentSourceMapper.selectById(article.getSourceId());
            if (source != null) {
                result.put("sourceName", source.getSourceName());
            }
        }
        return result;
    }

    @Override
    public IPage<Map<String, Object>> search(Page<Article> page, String keyword, Long categoryId, Integer difficulty, String sort) {
        if (StringUtils.hasText(keyword)) {
            behaviorService.recordBehavior(2, null, null, keyword.trim());
        }
        return pagePublicArticles(page, categoryId, difficulty, keyword, sort);
    }

    @Override
    @Transactional
    public Article createOriginal(Article article) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        if (!StringUtils.hasText(article.getTitle())) {
            throw new BusinessException("文章标题不能为空");
        }
        if (!StringUtils.hasText(article.getContent())) {
            throw new BusinessException("文章正文不能为空");
        }
        checkCategoryAndDifficulty(article.getCategoryId(), article.getDifficulty());
        if (article.getVisibility() != null && article.getVisibility() != 0 && article.getVisibility() != 1) {
            throw new BusinessException("可见性参数不合法");
        }
        article.setContentType(1);
        article.setResourceMode(1);
        article.setAuthorId(userId);
        article.setSourceId(null);
        article.setSourceUrl(null);
        article.setDedupeHash(null);
        if (article.getStatus() == null) {
            article.setStatus(-1);
        }
        if (article.getStatus() != -1 && article.getStatus() != 0) {
            throw new BusinessException("原创文章只能保存为草稿或提交审核");
        }
        article.setRejectReason(null);
        article.setIsFeatured(0);
        if (article.getVisibility() == null) {
            article.setVisibility(1);
        }
        if (article.getViewCount() == null) article.setViewCount(0);
        if (article.getLikeCount() == null) article.setLikeCount(0);
        if (article.getCollectCount() == null) article.setCollectCount(0);
        if (article.getCommentCount() == null) article.setCommentCount(0);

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
        if (article.getTitle() != null && !StringUtils.hasText(article.getTitle())) {
            throw new BusinessException("文章标题不能为空");
        }
        if (article.getContent() != null && !StringUtils.hasText(article.getContent())) {
            throw new BusinessException("文章正文不能为空");
        }
        checkCategoryAndDifficulty(article.getCategoryId(), article.getDifficulty());
        if (article.getVisibility() != null && article.getVisibility() != 0 && article.getVisibility() != 1) {
            throw new BusinessException("可见性参数不合法");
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
        if (article.getStatus() == null || (article.getStatus() != -1 && article.getStatus() != 0)) {
            throw new BusinessException("文章只能保存为草稿或提交审核");
        }
        update.setStatus(article.getStatus());
        if (article.getStatus() == 0) {
            update.setRejectReason(null);
        }
        if (!StringUtils.hasText(update.getSummary()) && StringUtils.hasText(update.getContent())) {
            String plainText = update.getContent().replaceAll("<[^>]+>", "").trim();
            update.setSummary(plainText.length() > 200 ? plainText.substring(0, 200) + "…" : plainText);
        }
        this.updateById(update);
        if (article.getStatus() == 0) {
            this.update(new LambdaUpdateWrapper<Article>()
                    .eq(Article::getArticleId, existing.getArticleId())
                    .set(Article::getRejectReason, null));
        }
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
    @Transactional
    public Map<String, Object> setVisibility(Long articleId, Integer visibility) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        if (visibility == null || (visibility != 0 && visibility != 1)) {
            throw new BusinessException("可见性参数不合法");
        }
        Article existing = this.getById(articleId);
        if (existing == null) {
            throw new BusinessException("文章不存在");
        }
        if (!userId.equals(existing.getAuthorId()) && !UserContext.isAdmin()) {
            throw new BusinessException(403, "无权修改");
        }
        this.update(new LambdaUpdateWrapper<Article>()
                .eq(Article::getArticleId, articleId)
                .set(Article::getVisibility, visibility));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("visibility", visibility);
        return data;
    }

    @Override
    public IPage<Article> pageMyArticles(Page<Article> page, Integer status) {        Long userId = UserContext.getUserId();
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
        if (!Integer.valueOf(0).equals(article.getStatus())) {
            throw new BusinessException("仅待审核文章可执行审核");
        }
        if (status == null || (status != 1 && status != 2)) {
            throw new BusinessException("审核状态不合法");
        }
        if (status == 2 && !StringUtils.hasText(reason)) {
            throw new BusinessException("驳回文章必须填写理由");
        }
        this.update(new LambdaUpdateWrapper<Article>()
                .eq(Article::getArticleId, articleId)
                .set(Article::getStatus, status)
                .set(Article::getRejectReason, status == 2 ? reason.trim() : null));
    }

    @Override
    public IPage<Map<String, Object>> pageAllAdmin(Page<Article> page, Integer status, String keyword, Long categoryId) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "仅管理员可访问");
        }
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Article::getStatus, status);
        }
        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                    .or().like(Article::getSummary, keyword));
        }
        wrapper.orderByDesc(Article::getCreateTime);
        IPage<Article> articlePage = this.page(page, wrapper);
        IPage<Map<String, Object>> result = convertPage(articlePage);
        // 审核列表需要展示作者昵称：一次性批量查询，避免逐条查库
        List<Long> authorIds = articlePage.getRecords().stream()
                .map(Article::getAuthorId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (!authorIds.isEmpty()) {
            Map<Long, String> nameMap = new HashMap<>();
            for (User u : userMapper.selectBatchIds(authorIds)) {
                String name = StringUtils.hasText(u.getNickname()) ? u.getNickname() : u.getUsername();
                nameMap.put(u.getId(), name);
            }
            for (Map<String, Object> row : result.getRecords()) {
                Object aid = row.get("authorId");
                row.put("authorName", aid == null ? null : nameMap.get(((Number) aid).longValue()));
            }
        }
        return result;
    }

    @Override
    @Transactional
    public Article createAggregated(Article article) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "仅管理员可录入外部资源");
        }
        if (!StringUtils.hasText(article.getTitle())) {
            throw new BusinessException("资源标题不能为空");
        }
        if (!StringUtils.hasText(article.getSourceUrl())) {
            throw new BusinessException("原文链接不能为空");
        }
        // 只接受 http/https 绝对地址，避免录入相对路径或 javascript: 伪协议
        String url = article.getSourceUrl().trim();
        String lower = url.toLowerCase(java.util.Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            throw new BusinessException("原文链接必须以 http:// 或 https:// 开头");
        }
        article.setSourceUrl(url);
        // 内容速览限长，避免把整篇原文塞进速览字段
        if (StringUtils.hasText(article.getContentNote())) {
            String note = article.getContentNote().trim();
            if (note.length() > 1000) {
                throw new BusinessException("内容速览不能超过 1000 字");
            }
            article.setContentNote(note);
        } else {
            article.setContentNote(null);
        }
        // 链接型收录：正文允许为空，只保留标题、摘要与原文链接，阅读回到原站
        if (!StringUtils.hasText(article.getContent())) {
            article.setContent(null);
        }
        if (!StringUtils.hasText(article.getSummary())) {
            article.setSummary("该资源仅收录标题、摘要与原文链接，点击“阅读原文”前往原站阅读完整内容。");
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
        // 外部聚合资源：标记为链接型资源，详情页展示“阅读原文”入口
        article.setResourceMode(2);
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
        int size = Math.min(Math.max(limit, 1), 50);
        Long userId = UserContext.getUserId();
        List<UserBehavior> recentBehaviors = userId == null ? Collections.emptyList() : behaviorMapper.selectList(
                new LambdaQueryWrapper<UserBehavior>()
                        .eq(UserBehavior::getUserId, userId)
                        .in(UserBehavior::getBehaviorType, 1, 2, 3, 4)
                        .orderByDesc(UserBehavior::getBehaviorTime)
                        .last("LIMIT 50"));

        Set<Long> interactedArticleIds = new HashSet<>();
        Map<String, Double> keywordWeights = new HashMap<>();
        for (UserBehavior behavior : recentBehaviors) {
            if (behavior.getArticleId() != null) {
                interactedArticleIds.add(behavior.getArticleId());
            }
            if (Integer.valueOf(2).equals(behavior.getBehaviorType())
                    && StringUtils.hasText(behavior.getSearchKeyword())) {
                String keyword = behavior.getSearchKeyword().trim().toLowerCase(Locale.ROOT);
                keywordWeights.merge(keyword, behaviorWeight(behavior), Double::sum);
            }
        }

        Map<Long, Double> categoryWeights = new HashMap<>();
        if (!interactedArticleIds.isEmpty()) {
            Map<Long, Long> articleCategories = this.listByIds(interactedArticleIds).stream()
                    .filter(article -> article.getCategoryId() != null)
                    .collect(Collectors.toMap(Article::getArticleId, Article::getCategoryId, (left, right) -> left));
            for (UserBehavior behavior : recentBehaviors) {
                Long categoryId = articleCategories.get(behavior.getArticleId());
                if (categoryId != null) {
                    categoryWeights.merge(categoryId, behaviorWeight(behavior), Double::sum);
                }
            }
        }

        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1)
                .eq(Article::getVisibility, 1)
                .notIn(!interactedArticleIds.isEmpty(), Article::getArticleId, interactedArticleIds)
                .orderByDesc(Article::getIsFeatured)
                .orderByDesc(Article::getViewCount)
                .orderByDesc(Article::getCreateTime);
        List<Article> candidates = this.list(wrapper);
        Map<Long, Double> scores = new HashMap<>();
        for (Article candidate : candidates) {
            scores.put(candidate.getArticleId(), recommendationScore(candidate, categoryWeights, keywordWeights));
        }
        candidates.sort((left, right) -> {
            int scoreOrder = Double.compare(scores.get(right.getArticleId()), scores.get(left.getArticleId()));
            if (scoreOrder != 0) return scoreOrder;
            int viewOrder = Integer.compare(valueOrZero(right.getViewCount()), valueOrZero(left.getViewCount()));
            if (viewOrder != 0) return viewOrder;
            LocalDateTime leftTime = left.getCreateTime();
            LocalDateTime rightTime = right.getCreateTime();
            if (leftTime == null || rightTime == null) return 0;
            return rightTime.compareTo(leftTime);
        });
        return candidates.stream().limit(size).map(this::convertOne).collect(Collectors.toList());
    }

    private double behaviorWeight(UserBehavior behavior) {
        if (Integer.valueOf(2).equals(behavior.getBehaviorType())) return 2;
        if (Integer.valueOf(3).equals(behavior.getBehaviorType())) return 4;
        if (Integer.valueOf(4).equals(behavior.getBehaviorType())) return 3;
        int duration = Math.min(valueOrZero(behavior.getDuration()), 300);
        return 1 + duration / 300.0;
    }

    private double recommendationScore(Article article, Map<Long, Double> categoryWeights,
                                       Map<String, Double> keywordWeights) {
        double score = categoryWeights.getOrDefault(article.getCategoryId(), 0.0);
        String searchable = (Objects.toString(article.getTitle(), "") + " "
                + Objects.toString(article.getSummary(), "") + " "
                + Objects.toString(article.getContent(), "")).toLowerCase(Locale.ROOT);
        for (Map.Entry<String, Double> entry : keywordWeights.entrySet()) {
            if (searchable.contains(entry.getKey())) {
                score += entry.getValue();
            }
        }
        if (Integer.valueOf(1).equals(article.getIsFeatured())) score += 0.5;
        // 站内可读全文优先：首页推荐位不能全是“点进去还要跳走”的链接型资源
        if (Integer.valueOf(1).equals(article.getResourceMode())) score += 1.5;
        long popularity = valueOrZero(article.getViewCount())
                + 2L * valueOrZero(article.getLikeCount())
                + 3L * valueOrZero(article.getCollectCount());
        return score + Math.log1p(popularity) / 10.0;
    }

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }

    /** 校验分类存在性与难度取值，避免外键异常直接暴露为 500 */
    private void checkCategoryAndDifficulty(Long categoryId, Integer difficulty) {
        if (categoryId != null && categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException("文章分类不存在");
        }
        if (difficulty != null && (difficulty < 1 || difficulty > 3)) {
            throw new BusinessException("文章难度取值不合法");
        }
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
        map.put("contentNote", a.getContentNote());
        map.put("sourceAuthor", a.getSourceAuthor());
        map.put("sourcePublishTime", a.getSourcePublishTime());
        map.put("authorId", a.getAuthorId());
        map.put("status", a.getStatus());
        map.put("rejectReason", a.getRejectReason());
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
