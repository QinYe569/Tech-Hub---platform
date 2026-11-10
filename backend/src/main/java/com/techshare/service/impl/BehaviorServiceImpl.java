package com.techshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.techshare.common.BusinessException;
import com.techshare.common.UserContext;
import com.techshare.entity.UserBehavior;
import com.techshare.mapper.UserBehaviorMapper;
import com.techshare.service.BehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BehaviorServiceImpl extends ServiceImpl<UserBehaviorMapper, UserBehavior> implements BehaviorService {

    @Autowired
    private UserBehaviorMapper behaviorMapper;

    @Override
    public void recordBehavior(Integer behaviorType, Long articleId, Long sourceId, String keyword) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(UserContext.getUserId()); // 未登录为null
        behavior.setArticleId(articleId);
        behavior.setSourceId(sourceId);
        behavior.setBehaviorType(behaviorType);
        behavior.setSearchKeyword(keyword);
        behavior.setBehaviorTime(LocalDateTime.now());
        this.save(behavior);
    }

    @Override
    public List<Map<String, Object>> listMyBehaviors() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        List<UserBehavior> list = this.list(new LambdaQueryWrapper<UserBehavior>()
                .eq(UserBehavior::getUserId, userId)
                .orderByDesc(UserBehavior::getBehaviorTime)
                .last("LIMIT 200"));
        return list.stream().map(b -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("behaviorId", b.getBehaviorId());
            map.put("behaviorType", b.getBehaviorType());
            map.put("articleId", b.getArticleId());
            map.put("searchKeyword", b.getSearchKeyword());
            map.put("behaviorTime", b.getBehaviorTime());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public void clearMyBehaviors() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        behaviorMapper.clearByUserId(userId);
    }
}
