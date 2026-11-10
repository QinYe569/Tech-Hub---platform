package com.techshare.service;

import java.util.List;
import java.util.Map;

public interface InteractionService {

    /** 收藏/取消收藏（toggle） */
    Map<String, Object> toggleCollect(Long articleId);

    /** 点赞/取消点赞（toggle） */
    Map<String, Object> toggleLike(Long articleId);

    /** 发表评论 */
    Long addComment(Long articleId, String content);

    /** 删除评论 */
    void deleteComment(Long commentId);

    /** 获取文章评论列表 */
    List<Map<String, Object>> listComments(Long articleId);

    /** 获取我的收藏列表 */
    List<Map<String, Object>> listMyCollects();

    /** 检查是否已收藏/已点赞 */
    Map<String, Boolean> checkStatus(Long articleId);
}
