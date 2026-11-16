package com.techshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.techshare.common.BusinessException;
import com.techshare.common.UserContext;
import com.techshare.entity.Article;
import com.techshare.entity.ArticleComment;
import com.techshare.entity.ArticleLike;
import com.techshare.entity.User;
import com.techshare.entity.UserCollect;
import com.techshare.mapper.ArticleCommentMapper;
import com.techshare.mapper.ArticleLikeMapper;
import com.techshare.mapper.ArticleMapper;
import com.techshare.mapper.UserCollectMapper;
import com.techshare.mapper.UserMapper;
import com.techshare.service.UserService;
import com.techshare.utils.JwtUtil;
import com.techshare.utils.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private UserCollectMapper collectMapper;
    @Autowired
    private ArticleCommentMapper commentMapper;
    @Autowired
    private ArticleLikeMapper likeMapper;

    @Override
    public String login(String username, String password) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getAccountStatus() != null && user.getAccountStatus() == 1) {
            throw new BusinessException("账号已被禁用");
        }
        if (!Md5Util.matches(password, user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        return jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
    }

    @Override
    public void register(User user) {
        Long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }
        if (user.getPassword() == null || user.getPassword().length() < 6) {
            throw new BusinessException("密码至少6位");
        }
        user.setPassword(Md5Util.md5(user.getPassword()));
        user.setRole(0);
        user.setAccountStatus(0);
        if (user.getNickname() == null || user.getNickname().isEmpty()) {
            user.setNickname(user.getUsername());
        }
        this.save(user);
    }

    @Override
    public Map<String, Object> getCurrentUser() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        List<Article> articles = articleMapper.selectList(new LambdaQueryWrapper<Article>()
                .select(Article::getArticleId, Article::getStatus, Article::getViewCount)
                .eq(Article::getAuthorId, userId));
        List<Long> articleIds = articles.stream().map(Article::getArticleId).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("email", user.getEmail());
        result.put("avatar", user.getAvatar());
        result.put("role", user.getRole());
        result.put("accountStatus", user.getAccountStatus());
        result.put("createTime", user.getCreateTime());
        result.put("articleCount", articles.size());
        result.put("publishedArticleCount", articles.stream()
                .filter(article -> Integer.valueOf(1).equals(article.getStatus())).count());
        result.put("totalViewCount", articles.stream()
                .mapToLong(article -> article.getViewCount() == null ? 0 : article.getViewCount()).sum());
        result.put("receivedLikeCount", articleIds.isEmpty() ? 0L : likeMapper.selectCount(
                new LambdaQueryWrapper<ArticleLike>().in(ArticleLike::getArticleId, articleIds)));
        result.put("collectCount", collectMapper.selectCount(new LambdaQueryWrapper<UserCollect>()
                .eq(UserCollect::getUserId, userId)));
        result.put("commentCount", commentMapper.selectCount(new LambdaQueryWrapper<ArticleComment>()
                .eq(ArticleComment::getUserId, userId)));
        return result;
    }

    @Override
    public void changePassword(String oldPassword, String newPassword) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!Md5Util.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("新密码至少6位");
        }
        user.setPassword(Md5Util.md5(newPassword));
        this.updateById(user);
    }

    @Override
    public void updateProfile(Map<String, String> params) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (params.containsKey("nickname")) {
            user.setNickname(params.get("nickname"));
        }
        if (params.containsKey("email")) {
            user.setEmail(params.get("email"));
        }
        if (params.containsKey("avatar")) {
            user.setAvatar(params.get("avatar"));
        }
        this.updateById(user);
    }
}
