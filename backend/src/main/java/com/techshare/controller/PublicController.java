package com.techshare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techshare.common.Result;
import com.techshare.entity.Article;
import com.techshare.entity.Category;
import com.techshare.entity.ContentSource;
import com.techshare.service.ArticleService;
import com.techshare.service.CategoryService;
import com.techshare.service.ContentSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 公开接口（无需登录即可访问）
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private ContentSourceService contentSourceService;

    /** 获取分类列表 */
    @GetMapping("/categories")
    public Result<List<Category>> listCategories() {
        return Result.success(categoryService.listEnabled());
    }

    /** 获取内容来源列表 */
    @GetMapping("/sources")
    public Result<List<ContentSource>> listSources() {
        return Result.success(contentSourceService.listEnabled());
    }

    /** 首页文章列表（支持分类、难度筛选） */
    @GetMapping("/articles")
    public Result<IPage<Map<String, Object>>> articles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer difficulty) {
        Page<Article> p = new Page<>(page, size);
        return Result.success(articleService.pagePublicArticles(p, categoryId, difficulty, null));
    }

    /** 搜索 */
    @GetMapping("/search")
    public Result<IPage<Map<String, Object>>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Article> p = new Page<>(page, size);
        return Result.success(articleService.search(p, keyword, categoryId, difficulty));
    }

    /** 文章详情 */
    @GetMapping("/articles/{id}")
    public Result<Map<String, Object>> articleDetail(@PathVariable Long id) {
        return Result.success(articleService.getArticleDetail(id));
    }

    /** 推荐文章 */
    @GetMapping("/recommendations")
    public Result<List<Map<String, Object>>> recommendations(
            @RequestParam(defaultValue = "5") int limit) {
        return Result.success(articleService.getRecommendations(limit));
    }

    /** 热门文章 */
    @GetMapping("/hot")
    public Result<List<Map<String, Object>>> hot(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(articleService.getHotArticles(limit));
    }
}
