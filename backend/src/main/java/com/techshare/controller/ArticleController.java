package com.techshare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techshare.common.BusinessException;
import com.techshare.common.Result;
import com.techshare.common.UserContext;
import com.techshare.entity.Article;
import com.techshare.service.ArticleService;
import com.techshare.service.BehaviorService;
import com.techshare.service.PdfExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 用户文章接口（登录后）
 */
@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private PdfExportService pdfExportService;
    @Autowired
    private BehaviorService behaviorService;

    /** 创建原创文章 */
    @PostMapping
    public Result<Article> create(@RequestBody Article article) {
        return Result.success(articleService.createOriginal(article));
    }

    /** 更新原创文章 */
    @PutMapping
    public Result<Void> update(@RequestBody Article article) {
        articleService.updateOriginal(article);
        return Result.success();
    }

    /** 删除文章 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        articleService.deleteOriginal(id);
        return Result.success();
    }





    /** 记录外部资源「阅读原文」点击 */
    @PostMapping("/{id}/source-click")
    public Result<Map<String, Object>> sourceClick(@PathVariable Long id) {
        Article article = articleService.getById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        if (article.getResourceMode() == null || article.getResourceMode() != 2) {
            throw new BusinessException("该内容不是外部聚合资源");
        }
        behaviorService.recordBehavior(4, id, article.getSourceId(), null);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("sourceUrl", article.getSourceUrl());
        data.put("sourceId", article.getSourceId());
        return Result.success(data);
    }

    /** 设置文章可见性 */
    @PutMapping("/{id}/visibility")
    public Result<Map<String, Object>> setVisibility(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Object value = body.get("visibility");
        Integer visibility = value == null ? null : Integer.valueOf(value.toString());
        return Result.success(articleService.setVisibility(id, visibility));
    }

    /** 我的文章列表 */
    @GetMapping("/mine")
    public Result<IPage<Article>> myArticles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        Page<Article> p = new Page<>(page, size);
        return Result.success(articleService.pageMyArticles(p, status));
    }

    /** 导出 PDF */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long id) {
        Article article = articleService.getById(id);
        if (article == null) {
            return ResponseEntity.notFound().build();
        }
        Long userId = UserContext.getUserId();
        boolean isOwner = userId != null && userId.equals(article.getAuthorId());
        boolean restricted = (article.getVisibility() != null && article.getVisibility() == 0)
                || (article.getStatus() != null && article.getStatus() != 1);
        if (restricted && !isOwner && !UserContext.isAdmin()) {
            return ResponseEntity.status(userId == null ? 401 : 403).build();
        }
        ByteArrayOutputStream baos = pdfExportService.exportArticle(article);
        String fileName;
        try {
            fileName = URLEncoder.encode(article.getTitle(), "UTF-8").replace("+", "%20");
        } catch (java.io.UnsupportedEncodingException e) {
            fileName = article.getTitle();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(baos.toByteArray());
    }
}
