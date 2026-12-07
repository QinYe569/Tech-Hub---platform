package com.techshare.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techshare.common.Result;
import com.techshare.common.UserContext;
import com.techshare.entity.Article;
import com.techshare.entity.Category;
import com.techshare.entity.ContentSource;
import com.techshare.service.ArticleService;
import com.techshare.service.BehaviorService;
import com.techshare.service.CategoryService;
import com.techshare.service.ContentSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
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
    @Autowired
    private BehaviorService behaviorService;

    /** 首页信息流：未筛选时首页按个性化推荐，其余情况正常分页 */
    @GetMapping("/feed")
    public Result<Map<String, Object>> feed(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer difficulty) {
        Map<String, Object> data = new LinkedHashMap<>();
        boolean personalized = UserContext.getUserId() != null;
        long total = articleService.count(new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, 1)
                .eq(Article::getVisibility, 1));

        if (page == 1 && categoryId == null && difficulty == null) {
            data.put("list", articleService.getRecommendations(size));
            data.put("total", total);
            data.put("personalized", personalized);
        } else {
            Page<Article> p = new Page<>(page, size);
            IPage<Map<String, Object>> result = articleService.pagePublicArticles(p, categoryId, difficulty, null, "latest");
            data.put("list", result.getRecords());
            data.put("total", result.getTotal());
            data.put("personalized", false);
        }
        return Result.success(data);
    }

    /** 热门搜索关键词 */
    @GetMapping("/hot-keywords")
    public Result<Map<String, Object>> hotKeywords(@RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", behaviorService.listHotKeywords(limit));
        return Result.success(data);
    }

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

    /**
     * 站外搜索兜底：按关键词生成各来源站点的检索链接。
     * 平台只做“带链接的索引”，正文与版权内容仍回到原站阅读。
     */
    @GetMapping("/source-search")
    public Result<Map<String, Object>> sourceSearch(@RequestParam(required = false) String keyword) {
        Map<String, Object> data = new LinkedHashMap<>();
        String kw = keyword == null ? "" : keyword.trim();
        data.put("keyword", kw);
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        if (!kw.isEmpty()) {
            String encoded;
            try {
                encoded = java.net.URLEncoder.encode(kw, "UTF-8");
            } catch (java.io.UnsupportedEncodingException e) {
                encoded = kw;
            }
            for (ContentSource source : contentSourceService.listEnabled()) {
                if (source.getSearchUrl() == null || source.getSearchUrl().trim().isEmpty()) {
                    continue;
                }
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("sourceId", source.getSourceId());
                item.put("sourceName", source.getSourceName());
                item.put("sourceDomain", source.getSourceDomain());
                item.put("sourceType", source.getSourceType());
                item.put("searchUrl", source.getSearchUrl().replace("{keyword}", encoded));
                list.add(item);
            }
        }
        data.put("list", list);
        data.put("total", list.size());
        return Result.success(data);
    }

    /** 首页文章列表（支持分类、难度筛选） */
    @GetMapping("/articles")
    public Result<IPage<Map<String, Object>>> articles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(defaultValue = "latest") String sort) {
        Page<Article> p = new Page<>(page, size);
        return Result.success(articleService.pagePublicArticles(p, categoryId, difficulty, null, sort));
    }

    /** 搜索 */
    @GetMapping("/search")
    public Result<IPage<Map<String, Object>>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Article> p = new Page<>(page, size);
        return Result.success(articleService.search(p, keyword, categoryId, difficulty, sort));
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
