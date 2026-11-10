package com.techshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.techshare.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {

    /** 登录，返回 token */
    String login(String username, String password);

    /** 注册 */
    void register(User user);

    /** 获取当前用户信息 */
    Map<String, Object> getCurrentUser();

    /** 修改密码 */
    void changePassword(String oldPassword, String newPassword);

    /** 更新个人资料 */
    void updateProfile(Map<String, String> params);
}
