package com.techshare.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techshare.common.BusinessException;
import com.techshare.common.Result;
import com.techshare.common.UserContext;
import com.techshare.entity.*;
import com.techshare.mapper.*;
import com.techshare.service.ArticleService;
import com.techshare.service.CategoryService;
import com.techshare.service.ContentSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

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

    /** 统计数据 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        checkAdmin();
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userMapper.selectCount(null));
        data.put("articleCount", articleService.count());
        data.put("publishedCount", articleService.count(new LambdaQueryWrapper<Article>().eq(Article::getStatus, 1)));
        data.put("pendingCount", articleService.count(new LambdaQueryWrapper<Article>().eq(Article::getStatus, 0)));
        data.put("behaviorCount", behaviorMapper.selectCount(null));
        return Result.success(data);
    }

    /** 用户管理列表 */
    @GetMapping("/users")
    public Result<IPage<User>> users(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        checkAdmin();
        Page<User> p = new Page<>(page, size);
        return Result.success(userMapper.selectPage(p, null));
    }

    /** 修改用户状态（启用/禁用） */
    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        checkAdmin();
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");
        user.setAccountStatus(body.get("status"));
        userMapper.updateById(user);
        return Result.success();
    }

    /** 删除用户 */
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        checkAdmin();
        if (id.equals(UserContext.getUserId())) {
            throw new BusinessException("不能删除自己");
        }
        userMapper.deleteById(id);
        return Result.success();
    }

    /** 文章列表（全部，含待审核） */
    @GetMapping("/articles")
    public Result<IPage<Map<String, Object>>> articles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        checkAdmin();
        Page<Article> p = new Page<>(page, size);
        return Result.success(articleService.pageAllAdmin(p, status, keyword));
    }

    /** 审核文章 */
    @PutMapping("/articles/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        checkAdmin();
        Integer status = Integer.valueOf(body.get("status").toString());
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

    /** 分类管理 */
    @GetMapping("/categories")
    public Result<Object> categories() {
        checkAdmin();
        return Result.success(categoryService.list());
    }

    @PostMapping("/categories")
    public Result<Object> createCategory(@RequestBody Category category) {
        checkAdmin();
        categoryService.save(category);
        return Result.success();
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
        categoryService.removeById(id);
        return Result.success();
    }

    /** 来源管理 */
    @GetMapping("/sources")
    public Result<Object> sources() {
        checkAdmin();
        return Result.success(contentSourceService.list());
    }

    @PostMapping("/sources")
    public Result<Object> createSource(@RequestBody ContentSource source) {
        checkAdmin();
        contentSourceService.save(source);
        return Result.success();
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
        contentSourceService.removeById(id);
        return Result.success();
    }

    private void checkAdmin() {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "仅管理员可访问");
        }
    }
}
