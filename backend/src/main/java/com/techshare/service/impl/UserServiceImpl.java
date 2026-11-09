package com.techshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.techshare.entity.User;
import com.techshare.mapper.UserMapper;
import com.techshare.service.UserService;
import com.techshare.utils.JwtUtil;
import com.techshare.utils.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public String login(String username, String password) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!Md5Util.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        return jwtUtil.generateToken(user.getId(), user.getUsername());
    }

    @Override
    public void register(User user) {
        Long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));
        if (count != null && count > 0) {
            throw new RuntimeException("用户名已存在");
        }
        // 密码 MD5 加密存储
        user.setPassword(Md5Util.md5(user.getPassword()));
        // 角色与账号状态由系统赋值，忽略客户端传入值，防止注册接口提权
        user.setRole(0);
        user.setAccountStatus(0);
        this.save(user);
    }
}
