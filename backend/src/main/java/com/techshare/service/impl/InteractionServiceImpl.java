package com.techshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.techshare.common.BusinessException;
import com.techshare.common.UserContext;
import com.techshare.entity.*;
import com.techshare.mapper.*;
import com.techshare.service.BehaviorService;
import com.techshare.service.InteractionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InteractionServiceImpl implements InteractionService {

    @Autowired
    private UserCollectMapper collectMapper;
    @Autowired
    private ArticleLikeMapper likeMapper;
    @Autowired
    private ArticleCommentMapper commentMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private BehaviorService behaviorService;

    @Override
    @Transactional
    public Map<String, Object> toggleCollect(Long articleId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        UserCollect existing = collectMapper.selectOne(new LambdaQueryWrapper<UserCollect>()
                .eq(UserCollect::getUserId, userId)
                .eq(UserCollect::getArticleId, articleId));

        Map<String, Object> result = new HashMap<>();
        if (existing != null) {
            collectMapper.deleteById(existing.getCollectId());
            articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                    .eq(Article::getArticleId, articleId)
                    .setSql("collect_count = GREATEST(collect_count - 1, 0)"));
            result.put("collected", false);
        } else {
            UserCollect c = new UserCollect();
            c.setUserId(userId);
            c.setArticleId(articleId);
            c.setCollectTime(LocalDateTime.now());
            collectMapper.insert(c);
            articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                    .eq(Article::getArticleId, articleId)
                    .setSql("collect_count = collect_count + 1"));
            behaviorService.recordBehavior(3, articleId, null, null);
            result.put("collected", true);
        }
        Article latest = articleMapper.selectById(articleId);
        result.put("collectCount", latest != null && latest.getCollectCount() != null ? latest.getCollectCount() : 0);
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> toggleLike(Long articleId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        ArticleLike existing = likeMapper.selectOne(new LambdaQueryWrapper<ArticleLike>()
                .eq(ArticleLike::getUserId, userId)
                .eq(ArticleLike::getArticleId, articleId));

        Map<String, Object> result = new HashMap<>();
        if (existing != null) {
            likeMapper.deleteById(existing.getLikeId());
            articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                    .eq(Article::getArticleId, articleId)
                    .setSql("like_count = GREATEST(like_count - 1, 0)"));
            result.put("liked", false);
        } else {
            ArticleLike l = new ArticleLike();
            l.setUserId(userId);
            l.setArticleId(articleId);
            l.setCreateTime(LocalDateTime.now());
            likeMapper.insert(l);
            articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                    .eq(Article::getArticleId, articleId)
                    .setSql("like_count = like_count + 1"));
            result.put("liked", true);
        }
        Article latest = articleMapper.selectById(articleId);
        result.put("likeCount", latest != null && latest.getLikeCount() != null ? latest.getLikeCount() : 0);
        return result;
    }

    @Override
    @Transactional
    public Long addComment(Long articleId, String content) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        if (!StringUtils.hasText(content)) {
            throw new BusinessException("评论内容不能为空");
        }
        if (content.length() > 500) {
            throw new BusinessException("评论内容最多500字");
        }
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        ArticleComment comment = new ArticleComment();
        comment.setArticleId(articleId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setStatus(1);
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);

        articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                .eq(Article::getArticleId, articleId)
                .setSql("comment_count = comment_count + 1"));
        return comment.getCommentId();
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        ArticleComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        if (!userId.equals(comment.getUserId()) && !UserContext.isAdmin()) {
            throw new BusinessException(403, "无权删除");
        }
        commentMapper.deleteById(commentId);
        articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                .eq(Article::getArticleId, comment.getArticleId())
                .setSql("comment_count = GREATEST(comment_count - 1, 0)"));
    }

    @Override
    public List<Map<String, Object>> listComments(Long articleId) {
        Article article = articleMapper.selectById(articleId);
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
        List<ArticleComment> comments = commentMapper.selectList(new LambdaQueryWrapper<ArticleComment>()
                .eq(ArticleComment::getArticleId, articleId)
                .eq(ArticleComment::getStatus, 1)
                .orderByDesc(ArticleComment::getCreateTime));

        if (comments.isEmpty()) return Collections.emptyList();

        Set<Long> userIds = comments.stream().map(ArticleComment::getUserId).collect(Collectors.toSet());
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getId, u -> u));

        return comments.stream().map(c -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("commentId", c.getCommentId());
            map.put("content", c.getContent());
            map.put("createTime", c.getCreateTime());
            User u = userMap.get(c.getUserId());
            if (u != null) {
                map.put("userId", u.getId());
                map.put("username", u.getUsername());
                map.put("nickname", u.getNickname());
                map.put("avatar", u.getAvatar());
            }
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> listMyCollects() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        List<UserCollect> collects = collectMapper.selectList(new LambdaQueryWrapper<UserCollect>()
                .eq(UserCollect::getUserId, userId)
                .orderByDesc(UserCollect::getCollectTime));
        if (collects.isEmpty()) return Collections.emptyList();

        List<Long> articleIds = collects.stream().map(UserCollect::getArticleId).collect(Collectors.toList());
        List<Article> articles = articleMapper.selectBatchIds(articleIds);
        return articles.stream().map(a -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("articleId", a.getArticleId());
            map.put("title", a.getTitle());
            map.put("summary", a.getSummary());
            map.put("categoryId", a.getCategoryId());
            map.put("difficulty", a.getDifficulty());
            map.put("sourceId", a.getSourceId());
            map.put("sourceUrl", a.getSourceUrl());
            map.put("contentType", a.getContentType());
            map.put("resourceMode", a.getResourceMode());
            map.put("createTime", a.getCreateTime());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Boolean> checkStatus(Long articleId) {
        Map<String, Boolean> result = new HashMap<>();
        result.put("collected", false);
        result.put("liked", false);
        Long userId = UserContext.getUserId();
        if (userId == null) return result;

        Long collectCount = collectMapper.selectCount(new LambdaQueryWrapper<UserCollect>()
                .eq(UserCollect::getUserId, userId).eq(UserCollect::getArticleId, articleId));
        Long likeCount = likeMapper.selectCount(new LambdaQueryWrapper<ArticleLike>()
                .eq(ArticleLike::getUserId, userId).eq(ArticleLike::getArticleId, articleId));
        result.put("collected", collectCount != null && collectCount > 0);
        result.put("liked", likeCount != null && likeCount > 0);
        return result;
    }
}
