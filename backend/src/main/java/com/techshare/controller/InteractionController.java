package com.techshare.controller;

import com.techshare.common.Result;
import com.techshare.service.InteractionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 互动接口：收藏、点赞、评论
 */
@RestController
@RequestMapping("/api/interaction")
public class InteractionController {

    @Autowired
    private InteractionService interactionService;

    /** 收藏/取消收藏 */
    @PostMapping("/collect/{articleId}")
    public Result<Map<String, Object>> toggleCollect(@PathVariable Long articleId) {
        return Result.success(interactionService.toggleCollect(articleId));
    }

    /** 点赞/取消点赞 */
    @PostMapping("/like/{articleId}")
    public Result<Map<String, Object>> toggleLike(@PathVariable Long articleId) {
        return Result.success(interactionService.toggleLike(articleId));
    }

    /** 发表评论 */
    @PostMapping("/comment")
    public Result<Long> addComment(@RequestBody Map<String, Object> body) {
        Long articleId = Long.valueOf(body.get("articleId").toString());
        String content = (String) body.get("content");
        return Result.success(interactionService.addComment(articleId, content));
    }

    /** 删除评论 */
    @DeleteMapping("/comment/{commentId}")
    public Result<Void> deleteComment(@PathVariable Long commentId) {
        interactionService.deleteComment(commentId);
        return Result.success();
    }

    /** 获取评论列表 */
    @GetMapping("/comments/{articleId}")
    public Result<List<Map<String, Object>>> comments(@PathVariable Long articleId) {
        return Result.success(interactionService.listComments(articleId));
    }

    /** 我的收藏 */
    @GetMapping("/collects/mine")
    public Result<List<Map<String, Object>>> myCollects() {
        return Result.success(interactionService.listMyCollects());
    }

    /** 检查收藏/点赞状态 */
    @GetMapping("/status/{articleId}")
    public Result<Map<String, Boolean>> status(@PathVariable Long articleId) {
        return Result.success(interactionService.checkStatus(articleId));
    }
}
