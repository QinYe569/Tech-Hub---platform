package com.techshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.techshare.entity.UserBehavior;

import java.util.List;
import java.util.Map;

public interface BehaviorService extends IService<UserBehavior> {

    /** 记录行为 */
    void recordBehavior(Integer behaviorType, Long articleId, Long sourceId, String keyword);

    /** 获取当前用户行为记录 */
    List<Map<String, Object>> listMyBehaviors();

    /** 清空当前用户行为日志 */
    void clearMyBehaviors();
}
