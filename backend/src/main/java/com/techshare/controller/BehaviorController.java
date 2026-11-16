package com.techshare.controller;

import com.techshare.common.Result;
import com.techshare.service.BehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 用户行为日志接口
 */
@RestController
@RequestMapping("/api/behavior")
public class BehaviorController {

    @Autowired
    private BehaviorService behaviorService;

    /** 获取我的行为记录 */
    @GetMapping("/mine")
    public Result<List<Map<String, Object>>> mine() {
        return Result.success(behaviorService.listMyBehaviors());
    }

    /** 上报浏览停留时长（秒） */
    @PostMapping("/dwell")
    public Result<Void> dwell(@RequestBody Map<String, Object> body) {
        Long articleId = body.get("articleId") == null ? null : Long.valueOf(body.get("articleId").toString());
        Integer duration = body.get("duration") == null ? null : Integer.valueOf(body.get("duration").toString());
        behaviorService.recordDwell(articleId, duration);
        return Result.success();
    }

    /** 按 browse/search/all 清空我的行为日志 */
    @DeleteMapping("/mine")
    public Result<Map<String, Integer>> clear(@RequestParam(defaultValue = "all") String type) {
        int deletedCount = behaviorService.clearMyBehaviors(type);
        return Result.success(Collections.singletonMap("deletedCount", deletedCount));
    }
}
