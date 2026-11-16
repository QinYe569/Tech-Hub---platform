package com.techshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.techshare.entity.UserBehavior;

import java.util.List;
import java.util.Map;

public interface BehaviorService extends IService<UserBehavior> {

    /** 记录行为 */
    void recordBehavior(Integer behaviorType, Long articleId, Long sourceId, String keyword);

    /** 记录浏览停留时长（秒） */
    void recordDwell(Long articleId, Integer duration);

    /** 热门搜索关键词 */
    List<Map<String, Object>> listHotKeywords(int limit);

    /** 获取当前用户行为记录 */
    List<Map<String, Object>> listMyBehaviors();

    /** 按类型清空当前用户行为日志，返回删除数量 */
    int clearMyBehaviors(String type);
}
