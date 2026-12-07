package com.techshare.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techshare.common.BusinessException;
import com.techshare.common.Result;
import com.techshare.common.UserContext;
import com.techshare.entity.*;
import com.techshare.mapper.*;
import com.techshare.service.ArticleService;
import com.techshare.service.BehaviorService;
import com.techshare.service.CategoryService;
import com.techshare.service.ContentSourceService;
import com.techshare.service.InteractionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理员后台接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ArticleService articleService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private ContentSourceService contentSourceService;
    @Autowired
    private UserBehaviorMapper behaviorMapper;
    @Autowired
    private ArticleCommentMapper commentMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private InteractionService interactionService;
    @Autowired
    private BehaviorService behaviorService;
    @Autowired
    private UserCollectMapper collectMapper;
    @Autowired
    private ArticleLikeMapper likeMapper;

    /** 统计数据 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        checkAdmin();
        LocalDateTime today = LocalDate.now().atStartOfDay();
        Map<String, Object> data = new HashMap<>();
        data.put("totalUserCount", userMapper.selectCount(null));
        data.put("totalArticleCount", articleService.count());
        data.put("publishedArticleCount", articleService.count(new LambdaQueryWrapper<Article>().eq(Article::getStatus, 1)));
        data.put("pendingAuditCount", articleService.count(new LambdaQueryWrapper<Article>().eq(Article::getStatus, 0)));
        data.put("totalVisitCount", articleMapper.selectList(new LambdaQueryWrapper<Article>()
                        .select(Article::getViewCount)).stream()
                .mapToLong(article -> article.getViewCount() == null ? 0 : article.getViewCount()).sum());
        data.put("totalLikeCount", likeMapper.selectCount(null));
        data.put("totalCollectCount", collectMapper.selectCount(null));
        data.put("totalCommentCount", commentMapper.selectCount(null));
        data.put("totalSearchCount", behaviorMapper.selectCount(new LambdaQueryWrapper<UserBehavior>()
                .eq(UserBehavior::getBehaviorType, 2)));
        data.put("todayNewUserCount", userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, today)));
        data.put("todayNewArticleCount", articleService.count(new LambdaQueryWrapper<Article>()
                .ge(Article::getCreateTime, today)));
        data.put("todayVisitCount", behaviorMapper.selectCount(new LambdaQueryWrapper<UserBehavior>()
                .eq(UserBehavior::getBehaviorType, 1).ge(UserBehavior::getBehaviorTime, today)));
        data.put("todaySearchCount", behaviorMapper.selectCount(new LambdaQueryWrapper<UserBehavior>()
                .eq(UserBehavior::getBehaviorType, 2).ge(UserBehavior::getBehaviorTime, today)));
        data.put("todayCollectCount", collectMapper.selectCount(new LambdaQueryWrapper<UserCollect>()
                .ge(UserCollect::getCollectTime, today)));
        data.put("todayCommentCount", commentMapper.selectCount(new LambdaQueryWrapper<ArticleComment>()
                .ge(ArticleComment::getCreateTime, today)));
        data.put("hotSearchList", behaviorService.listHotKeywords(10));
        return Result.success(data);
    }

    /** 用户管理列表 */
    @GetMapping("/users")
    public Result<IPage<Map<String, Object>>> users(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer accountStatus) {
        checkAdmin();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(role != null, User::getRole, role)
                .eq(accountStatus != null, User::getAccountStatus, accountStatus);
        if (keyword != null && !keyword.trim().isEmpty()) {
            String value = keyword.trim();
            wrapper.and(query -> query.like(User::getUsername, value)
                    .or().like(User::getNickname, value)
                    .or().like(User::getEmail, value));
        }
        wrapper.orderByAsc(User::getId);
        IPage<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        Page<Map<String, Object>> response = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<User> records = result.getRecords();
        if (records.isEmpty()) {
            response.setRecords(Collections.emptyList());
            return Result.success(response);
        }

        Set<Long> userIds = records.stream().map(User::getId).collect(Collectors.toSet());
        Map<Long, Long> articleCounts = new HashMap<>();
        List<Map<String, Object>> countRows = articleMapper.selectMaps(new QueryWrapper<Article>()
                .select("author_id AS authorId", "COUNT(*) AS articleCount")
                .in("author_id", userIds)
                .groupBy("author_id"));
        for (Map<String, Object> row : countRows) {
            articleCounts.put(((Number) row.get("authorId")).longValue(),
                    ((Number) row.get("articleCount")).longValue());
        }
        response.setRecords(records.stream().map(user -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("userId", user.getId());
            row.put("username", user.getUsername());
            row.put("nickname", user.getNickname());
            row.put("email", user.getEmail());
            row.put("avatar", user.getAvatar());
            row.put("role", user.getRole());
            row.put("accountStatus", user.getAccountStatus());
            row.put("createTime", user.getCreateTime());
            row.put("articleCount", articleCounts.getOrDefault(user.getId(), 0L));
            return row;
        }).collect(Collectors.toList()));
        return Result.success(response);
    }

    /** 修改用户状态（启用/禁用） */
    @PutMapping("/users/{id}/status")
    public Result<Map<String, Object>> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        checkAdmin();
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");
        user.setAccountStatus(body.get("status"));
        userMapper.updateById(user);
        Map<String, Object> data = new HashMap<>();
        data.put("accountStatus", user.getAccountStatus());
        return Result.success(data);
    }

    /** 删除用户 */
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        checkAdmin();
        if (id.equals(UserContext.getUserId())) {
            throw new BusinessException("不能删除自己");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Long articleCount = articleMapper.selectCount(new LambdaQueryWrapper<Article>()
                .eq(Article::getAuthorId, id));
        if (articleCount != null && articleCount > 0) {
            throw new BusinessException("该用户存在" + articleCount + "篇文章，无法删除");
        }
        try {
            userMapper.deleteById(id);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new BusinessException("该用户存在关联数据，无法删除");
        }
        return Result.success();
    }

    /** 文章列表（全部，含待审核） */
    @GetMapping("/articles")
    public Result<IPage<Map<String, Object>>> articles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        checkAdmin();
        Page<Article> p = new Page<>(page, size);
        return Result.success(articleService.pageAllAdmin(p, status, keyword, categoryId));
    }

    /** 审核文章 */
    @PutMapping("/articles/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        checkAdmin();
        Object statusValue = body.get("status");
        if (statusValue == null || statusValue.toString().trim().isEmpty()) {
            throw new BusinessException("审核状态不能为空");
        }
        Integer status;
        try {
            status = Integer.valueOf(statusValue.toString().trim());
        } catch (NumberFormatException e) {
            throw new BusinessException("审核状态不合法");
        }
        String reason = body.get("reason") != null ? body.get("reason").toString() : null;
        articleService.audit(id, status, reason);
        return Result.success();
    }

    /** 录入外部聚合资源 */
    @PostMapping("/articles/aggregate")
    public Result<Article> aggregate(@RequestBody Article article) {
        checkAdmin();
        return Result.success(articleService.createAggregated(article));
    }

    /** 评论管理列表 */
    @GetMapping("/comments")
    public Result<IPage<Map<String, Object>>> comments(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long articleId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        checkAdmin();
        LambdaQueryWrapper<ArticleComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(articleId != null, ArticleComment::getArticleId, articleId)
                .eq(status != null, ArticleComment::getStatus, status);

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            List<Long> matchedUserIds = userMapper.selectList(new LambdaQueryWrapper<User>()
                            .like(User::getUsername, kw).or().like(User::getNickname, kw))
                    .stream().map(User::getId).collect(Collectors.toList());
            wrapper.and(query -> {
                query.like(ArticleComment::getContent, kw);
                if (!matchedUserIds.isEmpty()) {
                    query.or().in(ArticleComment::getUserId, matchedUserIds);
                }
            });
        }
        wrapper.orderByDesc(ArticleComment::getCreateTime);

        IPage<ArticleComment> result = commentMapper.selectPage(new Page<>(page, size), wrapper);
        Page<Map<String, Object>> response = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<ArticleComment> records = result.getRecords();
        if (records.isEmpty()) {
            response.setRecords(Collections.emptyList());
            return Result.success(response);
        }

        Set<Long> userIds = records.stream().map(ArticleComment::getUserId).collect(Collectors.toSet());
        Set<Long> articleIds = records.stream().map(ArticleComment::getArticleId).collect(Collectors.toSet());
        Map<Long, User> users = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));
        Map<Long, Article> articles = articleMapper.selectBatchIds(articleIds).stream()
                .collect(Collectors.toMap(Article::getArticleId, article -> article));

        response.setRecords(records.stream().map(comment -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("commentId", comment.getCommentId());
            row.put("articleId", comment.getArticleId());
            row.put("userId", comment.getUserId());
            row.put("content", comment.getContent());
            row.put("status", comment.getStatus());
            row.put("createTime", comment.getCreateTime());
            User user = users.get(comment.getUserId());
            if (user != null) {
                row.put("username", user.getUsername());
                row.put("nickname", user.getNickname());
            }
            Article article = articles.get(comment.getArticleId());
            if (article != null) {
                row.put("articleTitle", article.getTitle());
            }
            return row;
        }).collect(Collectors.toList()));
        return Result.success(response);
    }

    /** 删除评论 */
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteAdminComment(@PathVariable Long id) {
        checkAdmin();
        interactionService.deleteComment(id);
        return Result.success();
    }

    /** 分类管理 */
    @GetMapping("/categories")
    public Result<Object> categories() {
        checkAdmin();
        return Result.success(categoryService.list(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSortNo).orderByAsc(Category::getCategoryId)));
    }

    @PostMapping("/categories")
    public Result<Category> createCategory(@RequestBody Category category) {
        checkAdmin();
        if (category.getCategoryName() == null || category.getCategoryName().trim().isEmpty()) {
            throw new BusinessException("分类名称不能为空");
        }
        String name = category.getCategoryName().trim();
        Long parentId = category.getParentId() == null ? 0L : category.getParentId();
        Long exists = categoryService.count(new LambdaQueryWrapper<Category>()
                .eq(Category::getCategoryName, name)
                .eq(Category::getParentId, parentId));
        if (exists != null && exists > 0) {
            throw new BusinessException("分类名称已存在");
        }
        category.setCategoryName(name);
        category.setParentId(parentId);
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        if (category.getSortNo() == null) {
            category.setSortNo(0);
        }
        categoryService.save(category);
        return Result.success(category);
    }

    @PutMapping("/categories")
    public Result<Object> updateCategory(@RequestBody Category category) {
        checkAdmin();
        categoryService.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/categories/{id}")
    public Result<Object> deleteCategory(@PathVariable Long id) {
        checkAdmin();
        Category category = categoryService.getById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        Long articleCount = articleMapper.selectCount(new LambdaQueryWrapper<Article>()
                .eq(Article::getCategoryId, id));
        if (articleCount != null && articleCount > 0) {
            throw new BusinessException("该分类下存在" + articleCount + "篇文章，无法删除");
        }
        Long childCount = categoryService.count(new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BusinessException("该分类下存在子分类，无法删除");
        }
        categoryService.removeById(id);
        return Result.success();
    }

    /** 来源管理 */
    @GetMapping("/sources")
    public Result<Object> sources() {
        checkAdmin();
        return Result.success(contentSourceService.list(new LambdaQueryWrapper<ContentSource>()
                .orderByAsc(ContentSource::getSortNo).orderByAsc(ContentSource::getSourceId)));
    }

    @PostMapping("/sources")
    public Result<ContentSource> createSource(@RequestBody ContentSource source) {
        checkAdmin();
        if (source.getSourceName() == null || source.getSourceName().trim().isEmpty()) {
            throw new BusinessException("来源名称不能为空");
        }
        if (source.getSourceDomain() == null || source.getSourceDomain().trim().isEmpty()) {
            throw new BusinessException("来源域名不能为空");
        }
        String domain = source.getSourceDomain().trim();
        Long exists = contentSourceService.count(new LambdaQueryWrapper<ContentSource>()
                .eq(ContentSource::getSourceDomain, domain));
        if (exists != null && exists > 0) {
            throw new BusinessException("该来源域名已存在");
        }
        source.setSourceName(source.getSourceName().trim());
        source.setSourceDomain(domain);
        if (source.getStatus() == null) {
            source.setStatus(1);
        }
        if (source.getAllowAutoFetch() == null) {
            source.setAllowAutoFetch(0);
        }
        if (source.getSortNo() == null) {
            source.setSortNo(0);
        }
        if (source.getSearchUrl() != null) {
            String searchUrl = source.getSearchUrl().trim();
            if (!searchUrl.isEmpty() && !searchUrl.contains("{keyword}")) {
                throw new BusinessException("检索链接模板需包含 {keyword} 占位符");
            }
            source.setSearchUrl(searchUrl.isEmpty() ? null : searchUrl);
        }
        contentSourceService.save(source);
        return Result.success(source);
    }

    @PutMapping("/sources")
    public Result<Object> updateSource(@RequestBody ContentSource source) {
        checkAdmin();
        contentSourceService.updateById(source);
        return Result.success();
    }

    @DeleteMapping("/sources/{id}")
    public Result<Object> deleteSource(@PathVariable Long id) {
        checkAdmin();
        ContentSource source = contentSourceService.getById(id);
        if (source == null) {
            throw new BusinessException("来源不存在");
        }
        Long articleCount = articleMapper.selectCount(new LambdaQueryWrapper<Article>()
                .eq(Article::getSourceId, id));
        if (articleCount != null && articleCount > 0) {
            throw new BusinessException("该来源下存在" + articleCount + "篇文章，无法删除");
        }
        contentSourceService.removeById(id);
        return Result.success();
    }

    private void checkAdmin() {
        if (UserContext.getUserId() == null) {
            throw new BusinessException(401, "未登录");
        }
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "仅管理员可访问");
        }
    }
}
