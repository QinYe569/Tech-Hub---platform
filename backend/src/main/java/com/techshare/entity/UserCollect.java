package com.techshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户收藏表
 */
@Data
@TableName("user_collect")
public class UserCollect {

    @TableId(type = IdType.AUTO)
    private Long collectId;

    private Long userId;

    private Long articleId;

    private LocalDateTime collectTime;
}
