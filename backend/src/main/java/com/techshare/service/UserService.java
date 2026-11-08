package com.techshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.techshare.entity.User;

/**
 * 用户服务
 */
public interface UserService extends IService<User> {

    /**
     * 登录，成功返回 token
     */
    String login(String username, String password);

    /**
     * 注册
     */
    void register(User user);
}
