package com.techshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户行为日志表
 */
@Data
@TableName("user_behavior")
public class UserBehavior {

    @TableId(type = IdType.AUTO)
    private Long behaviorId;

    /** 用户ID */
    private Long userId;

    /** 文章ID */
    private Long articleId;

    /** 来源ID */
    private Long sourceId;

    /** 行为类型：1 浏览，2 搜索，3 收藏，4 外链跳转 */
    private Integer behaviorType;

    /** 停留时长（秒），浏览行为使用 */
    private Integer duration;

    /** 搜索关键词 */
    private String searchKeyword;

    private LocalDateTime behaviorTime;
}
