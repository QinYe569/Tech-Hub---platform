package com.techshare.controller;

import com.techshare.common.Result;
import com.techshare.service.BehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    /** 一键清空我的行为日志 */
    @DeleteMapping("/mine")
    public Result<Void> clear() {
        behaviorService.clearMyBehaviors();
        return Result.success();
    }
}
