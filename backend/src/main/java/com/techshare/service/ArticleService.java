package com.techshare.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.techshare.entity.Article;

import java.util.List;
import java.util.Map;

public interface ArticleService extends IService<Article> {

    /** 分页查询公开文章（首页/列表） */
    IPage<Map<String, Object>> pagePublicArticles(Page<Article> page, Long categoryId, Integer difficulty, String keyword, String sort);

    /** 获取文章详情（含浏览量+1） */
    Map<String, Object> getArticleDetail(Long articleId);

    /** 搜索 */
    IPage<Map<String, Object>> search(Page<Article> page, String keyword, Long categoryId, Integer difficulty, String sort);

    /** 站内原创：创建 */
    Article createOriginal(Article article);

    /** 站内原创：更新 */
    void updateOriginal(Article article);

    /** 站内原创：删除 */
    void deleteOriginal(Long articleId);

    /** 获取当前用户的文章列表 */
    IPage<Article> pageMyArticles(Page<Article> page, Integer status);

    /** 设置文章可见性（仅作者或管理员） */
    Map<String, Object> setVisibility(Long articleId, Integer visibility);

    /** 管理员：审核 */
    void audit(Long articleId, Integer status, String reason);

    /** 管理员：分页全部文章 */
    IPage<Map<String, Object>> pageAllAdmin(Page<Article> page, Integer status, String keyword, Long categoryId);

    /** 管理员：创建外部资源聚合 */
    Article createAggregated(Article article);

    /** 获取推荐文章 */
    List<Map<String, Object>> getRecommendations(int limit);

    /** 获取热门文章 */
    List<Map<String, Object>> getHotArticles(int limit);

    /** 记录浏览行为 */
    void recordView(Long articleId);
}
