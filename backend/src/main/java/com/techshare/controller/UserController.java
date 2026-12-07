package com.techshare.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.techshare.common.BusinessException;
import com.techshare.common.Result;
import com.techshare.common.UserContext;
import com.techshare.entity.User;
import com.techshare.entity.UserBehavior;
import com.techshare.entity.UserCollect;
import com.techshare.mapper.UserBehaviorMapper;
import com.techshare.mapper.UserCollectMapper;
import com.techshare.service.UserService;
import com.techshare.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户接口
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserBehaviorMapper behaviorMapper;
    @Autowired
    private UserCollectMapper collectMapper;

    /** 个人隐私统计（仅统计本人数据） */
    @GetMapping("/privacy")
    public Result<Map<String, Object>> privacy() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("browseHistoryCount", behaviorMapper.selectCount(new LambdaQueryWrapper<UserBehavior>()
                .eq(UserBehavior::getUserId, userId)
                .eq(UserBehavior::getBehaviorType, 1)));
        data.put("searchHistoryCount", behaviorMapper.selectCount(new LambdaQueryWrapper<UserBehavior>()
                .eq(UserBehavior::getUserId, userId)
                .eq(UserBehavior::getBehaviorType, 2)));
        data.put("collectCount", collectMapper.selectCount(new LambdaQueryWrapper<UserCollect>()
                .eq(UserCollect::getUserId, userId)));
        return Result.success(data);
    }

    /** 登录 */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null
                || username.trim().isEmpty() || password.trim().isEmpty()) {
            return Result.error("用户名和密码不能为空");
        }
        String token = userService.login(username, password);
        User user = userService.getOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", user.getRole());
        return Result.success(data);
    }

    /** 注册 */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        userService.register(user);
        return Result.success();
    }

    /** 获取当前用户信息 */
    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        return Result.success(userService.getCurrentUser());
    }

    /** 更新个人资料 */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, String> params) {
        userService.updateProfile(params);
        return Result.success();
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, String> body) {
        userService.changePassword(body.get("oldPassword"), body.get("newPassword"));
        return Result.success();
    }

    /** 检查登录状态 */
    @GetMapping("/check")
    public Result<Map<String, Object>> check() {
        Long userId = UserContext.getUserId();
        Map<String, Object> data = new HashMap<>();
        data.put("loggedIn", userId != null);
        data.put("userId", userId);
        data.put("username", UserContext.getUsername());
        data.put("role", UserContext.getRole());
        return Result.success(data);
    }
}
